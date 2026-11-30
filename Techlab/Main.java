package Techlab;

import Techlab.dao.AtivoCsvDAO;
import Techlab.dao.AtivoDAO;
import Techlab.dao.ChamadoDAO;
import Techlab.db.ConexaoBanco;
import Techlab.excecoes.EquipamentoNaoEncontradoException;
import Techlab.excecoes.PersistenciaException;
import Techlab.interfaces.INotificavel;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.*;
import Techlab.servico.AtivoService;
import Techlab.servico.ChamadoService;
import Techlab.servico.NotificadorConsole;

import java.time.LocalDateTime;

/**
 * Uso:  java Techlab.Main          -> persiste em SQLite (techlab.db)
 *       java Techlab.Main csv      -> persiste ativos em ativos.csv
 */
public class Main {

    public static void main(String[] args) {
        boolean usarCsv = args.length > 0 && args[0].equalsIgnoreCase("csv");
        INotificavel notificador = new NotificadorConsole();

        try {
            IPersistencia<AtivoTI> repositorioAtivos;
            ChamadoService chamados = null;

            if (usarCsv) {
                System.out.println("### Persistência em arquivo: ativos.csv ###");
                repositorioAtivos = new AtivoCsvDAO("ativos.csv");
            } else {
                System.out.println("### Persistência em SQLite: techlab.db ###");
                ConexaoBanco banco = new ConexaoBanco();
                banco.inicializarBanco();
                AtivoDAO ativoDAO = new AtivoDAO(banco);
                repositorioAtivos = ativoDAO;
                chamados = new ChamadoService(new ChamadoDAO(banco, ativoDAO), notificador);
            }

            AtivoService ativos = new AtivoService(repositorioAtivos, notificador);
            demonstrarAtivos(ativos);
            if (chamados != null) demonstrarChamados(ativos, chamados);

        } catch (PersistenciaException e) {
            System.err.println("Falha de persistência: " + e.getMessage());
        }
    }

    private static void demonstrarAtivos(AtivoService ativos) throws PersistenciaException {
        // Evita erro de patrimônio duplicado ao rodar a demonstração mais de uma vez.
        for (String cod : new String[]{"DEMO-001", "DEMO-002", "DEMO-003"}) {
            var existente = ativos.buscarPorCodigo(cod);
            if (existente.isPresent()) ativos.remover(existente.get().getId());
        }

        System.out.println("\n=== CREATE ===");
        ativos.cadastrar(new Servidor("DEMO-001", "Dell PowerEdge R750", StatusAtivo.ATIVO,
                LocalDateTime.now().minusYears(2), "10.0.0.10", "Ubuntu Server 24.04", 128));
        ativos.cadastrar(new EstacaoTrabalho("DEMO-002", "Dell Optiplex 7010", StatusAtivo.ATIVO,
                LocalDateTime.now().minusMonths(8), "Laboratório", "Intel Core i5", "Windows 11"));
        ativos.cadastrar(new DispositivoRede("DEMO-003", "Cisco Catalyst 2960", StatusAtivo.INATIVO,
                LocalDateTime.now().minusYears(5), 24));

        System.out.println("\n=== READ (DTOs) ===");
        ativos.listarDTOs().forEach(System.out::println);

        System.out.println("\n=== FILTROS / BUSCAS / ORDENAÇÃO ===");
        System.out.println("Status ATIVO:       " + ativos.filtrarPorStatus(StatusAtivo.ATIVO));
        System.out.println("Tipo Servidor:      " + ativos.filtrarPorTipo("Servidor"));
        System.out.println("Modelo contém dell: " + ativos.buscarPorModelo("dell"));
        System.out.println("Mais novos 1º:      " + ativos.ordenarPorDataAquisicao(false));
        System.out.println("Agrupado por tipo:  " + ativos.agruparPorTipo().keySet());
        System.out.printf("Custo mensal total: R$ %.2f%n", ativos.custoTotalManutencaoMensal());

        System.out.println("\n=== UPDATE ===");
        int idServidor = ativos.buscarPorCodigo("DEMO-001").orElseThrow().getId();
        ativos.alterarStatus(idServidor, StatusAtivo.EM_MANUTENCAO);
        System.out.println("Depois: " + ativos.buscarPorId(idServidor));

        System.out.println("\n=== EXCEÇÕES ===");
        try {
            ativos.buscarPorId(99999);
        } catch (EquipamentoNaoEncontradoException e) {
            System.out.println("Capturada: " + e.getMessage());
        }
        try {
            new Servidor("DEMO-X", "Teste", StatusAtivo.ATIVO, LocalDateTime.now(), "10.0.0.1", "Linux", -4);
        } catch (IllegalArgumentException e) {
            System.out.println("Validação: " + e.getMessage());
        }
        try {
            ativos.cadastrar(new DispositivoRede("DEMO-003", "Duplicado", StatusAtivo.ATIVO, LocalDateTime.now(), 8));
        } catch (PersistenciaException e) {
            System.out.println("Capturada: " + e.getMessage());
        }
    }

    private static void demonstrarChamados(AtivoService ativos, ChamadoService chamados)
            throws PersistenciaException {
        AtivoTI servidor = ativos.buscarPorCodigo("DEMO-001").orElseThrow();
        AtivoTI estacao = ativos.buscarPorCodigo("DEMO-002").orElseThrow();

        System.out.println("\n=== CHAMADOS ===");
        chamados.abrir("Troca de fonte", "Fonte redundante com falha", Prioridade.CRITICA, servidor);
        chamados.abrir("Teclado com defeito", "Teclas travando", Prioridade.BAIXA, estacao);
        chamados.abrir("Disco lento", "Latência alta no RAID", Prioridade.ALTA, servidor);
        chamados.listarDTOs().forEach(System.out::println);

        System.out.println("\nChamados do servidor: " + chamados.doAtivo(servidor.getId()));

        System.out.println("\n=== Remover servidor (ON DELETE CASCADE remove seus chamados) ===");
        ativos.remover(servidor.getId());
        System.out.println("Chamados restantes: " + chamados.listar());
    }
}
