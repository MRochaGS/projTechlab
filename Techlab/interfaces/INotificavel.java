package Techlab.interfaces;

/** Contrato para qualquer canal de aviso (console, e-mail, log...). */
public interface INotificavel {
    void notificar(String destinatario, String mensagem);
}
