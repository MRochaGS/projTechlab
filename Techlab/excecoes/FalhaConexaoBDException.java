package Techlab.excecoes;

public class FalhaConexaoBDException extends PersistenciaException {
    public FalhaConexaoBDException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
