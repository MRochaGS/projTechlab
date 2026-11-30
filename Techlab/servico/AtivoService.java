package Techlab.servico;

import Techlab.dto.AtivoDTO;
import Techlab.excecoes.PersistenciaException;
import Techlab.interfaces.INotificavel;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.AtivoTI;
import Techlab.negocio.StatusAtivo;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Regras de negócio e consultas em memória (filtro, busca, ordenação, agrupamento) sobre qualquer IPersistencia. */
public class AtivoService {

    private final IPersistencia<AtivoTI> repositorio;
    private final INotificavel notificador;

    public AtivoService(IPersistencia<AtivoTI> repositorio, INotificavel notificador) {
        this.repositorio = repositorio;
        this.notificador = notificador;
    }

    public void cadastrar(AtivoTI ativo) throws PersistenciaException {
        repositorio.salvar(ativo);
        notificador.notificar("Equipe de TI", "Ativo cadastrado: " + ativo);
    }

    public AtivoTI buscarPorId(int id) throws PersistenciaException { return repositorio.buscarPorId(id); }

    public List<AtivoTI> listar() throws PersistenciaException { return repositorio.listarTodos(); }

    public Optional<AtivoTI> buscarPorCodigo(String codigo) throws PersistenciaException {
        return listar().stream().filter(a -> a.getCodigoPatrimonio().equalsIgnoreCase(codigo)).findFirst();
    }

    public List<AtivoTI> buscarPorModelo(String termo) throws PersistenciaException {
        String t = termo.toLowerCase();
        return listar().stream().filter(a -> a.getModelo().toLowerCase().contains(t)).toList();
    }

    public List<AtivoTI> filtrarPorStatus(StatusAtivo status) throws PersistenciaException {
        return listar().stream().filter(a -> a.getStatus() == status).toList();
    }

    public List<AtivoTI> filtrarPorTipo(String tipo) throws PersistenciaException {
        return listar().stream().filter(a -> a.getTipo().equalsIgnoreCase(tipo)).toList();
    }

    public List<AtivoTI> ordenarPorDataAquisicao(boolean crescente) throws PersistenciaException {
        Comparator<AtivoTI> c = Comparator.comparing(AtivoTI::getDataAquisicao);
        return listar().stream().sorted(crescente ? c : c.reversed()).toList();
    }

    public List<AtivoTI> ordenarPorModelo() throws PersistenciaException {
        return listar().stream().sorted(Comparator.comparing(a -> a.getModelo().toLowerCase())).toList();
    }

    public Map<String, List<AtivoTI>> agruparPorTipo() throws PersistenciaException {
        return listar().stream().collect(Collectors.groupingBy(AtivoTI::getTipo, TreeMap::new, Collectors.toList()));
    }

    public double custoTotalManutencaoMensal() throws PersistenciaException {
        return listar().stream().mapToDouble(AtivoTI::calcularCustoManutencaoMensal).sum();
    }

    public void alterarStatus(int id, StatusAtivo novo) throws PersistenciaException {
        AtivoTI ativo = repositorio.buscarPorId(id);
        StatusAtivo anterior = ativo.getStatus();
        ativo.setStatus(novo);
        repositorio.atualizar(ativo);
        notificador.notificar("Equipe de TI", ativo.getCodigoPatrimonio() + ": " + anterior + " -> " + novo);
    }

    public void remover(int id) throws PersistenciaException { repositorio.deletar(id); }

    public List<AtivoDTO> listarDTOs() throws PersistenciaException {
        return listar().stream().map(AtivoDTO::de).toList();
    }
}
