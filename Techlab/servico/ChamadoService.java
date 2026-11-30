package Techlab.servico;

import Techlab.dto.ChamadoDTO;
import Techlab.excecoes.PersistenciaException;
import Techlab.interfaces.INotificavel;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.AtivoTI;
import Techlab.negocio.ChamadoSuporte;
import Techlab.negocio.Prioridade;

import java.util.Comparator;
import java.util.List;

public class ChamadoService {

    private final IPersistencia<ChamadoSuporte> repositorio;
    private final INotificavel notificador;

    public ChamadoService(IPersistencia<ChamadoSuporte> repositorio, INotificavel notificador) {
        this.repositorio = repositorio;
        this.notificador = notificador;
    }

    public ChamadoSuporte abrir(String titulo, String descricao, Prioridade prioridade, AtivoTI ativo)
            throws PersistenciaException {
        ChamadoSuporte chamado = new ChamadoSuporte(titulo, descricao, prioridade, ativo);
        repositorio.salvar(chamado);
        if (prioridade.compareTo(Prioridade.ALTA) >= 0) {
            notificador.notificar("Plantão", "Chamado " + prioridade + " aberto: " + chamado);
        }
        return chamado;
    }

    public List<ChamadoSuporte> listar() throws PersistenciaException { return repositorio.listarTodos(); }

    /** Mais urgentes primeiro; em empate, o mais antigo primeiro. */
    public List<ChamadoSuporte> ordenarPorPrioridade() throws PersistenciaException {
        return listar().stream()
                .sorted(Comparator.comparing(ChamadoSuporte::getPrioridade).reversed()
                        .thenComparing(ChamadoSuporte::getDataAbertura))
                .toList();
    }

    public List<ChamadoSuporte> filtrarPorPrioridade(Prioridade p) throws PersistenciaException {
        return listar().stream().filter(c -> c.getPrioridade() == p).toList();
    }

    public List<ChamadoSuporte> doAtivo(int ativoId) throws PersistenciaException {
        return listar().stream().filter(c -> c.getAtivoRelacionado().getId() == ativoId).toList();
    }

    public void remover(int id) throws PersistenciaException { repositorio.deletar(id); }

    public List<ChamadoDTO> listarDTOs() throws PersistenciaException {
        return ordenarPorPrioridade().stream().map(ChamadoDTO::de).toList();
    }
}
