package Techlab.servico;

import Techlab.interfaces.INotificavel;

public class NotificadorConsole implements INotificavel {
    @Override
    public void notificar(String destinatario, String mensagem) {
        System.out.println("[NOTIFICAÇÃO -> " + destinatario + "] " + mensagem);
    }
}
