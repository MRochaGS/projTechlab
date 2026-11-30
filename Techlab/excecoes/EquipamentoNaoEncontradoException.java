package Techlab.excecoes;

public class EquipamentoNaoEncontradoException extends PersistenciaException {
    public EquipamentoNaoEncontradoException(String criterio) {
        super("Equipamento não encontrado: " + criterio);
    }
}
