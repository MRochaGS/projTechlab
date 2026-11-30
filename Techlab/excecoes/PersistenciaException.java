package Techlab.excecoes;

/** Falha genérica de persistência (arquivo ou banco). Base das exceções de negócio. */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensagem) { super(mensagem); }
    public PersistenciaException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
