package Techlab.excecoes;

public class ChamadoNaoEncontradoException extends PersistenciaException {
    public ChamadoNaoEncontradoException(int id) {
        super("Chamado de suporte não encontrado: id " + id);
    }
}
