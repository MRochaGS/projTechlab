package Techlab.negocio;

import java.time.LocalDateTime;
import java.util.List;

/** Reconstrói o ativo concreto a partir de texto (usado pelo repositório CSV). */
public final class AtivoFactory {
    private AtivoFactory() {}

    public static AtivoTI criar(String tipo, String codigo, String modelo, StatusAtivo status,
                                LocalDateTime data, List<String> extras) {
        switch (tipo) {
            case "Servidor":
                return new Servidor(codigo, modelo, status, data, extras.get(0), extras.get(1),
                        Integer.parseInt(extras.get(2)));
            case "EstacaoTrabalho":
                return new EstacaoTrabalho(codigo, modelo, status, data, extras.get(0),
                        extras.get(1), extras.get(2));
            case "DispositivoRede":
                return new DispositivoRede(codigo, modelo, status, data,
                        Integer.parseInt(extras.get(0)));
            default:
                throw new IllegalArgumentException("Tipo de ativo desconhecido: " + tipo);
        }
    }
}
