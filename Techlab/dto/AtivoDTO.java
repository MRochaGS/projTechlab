package Techlab.dto;

import Techlab.negocio.AtivoTI;
import java.time.LocalDateTime;

public record AtivoDTO(int id, String codigoPatrimonio, String modelo, String tipo,
                       String status, LocalDateTime dataAquisicao, double custoManutencaoMensal) {

    public static AtivoDTO de(AtivoTI a) {
        return new AtivoDTO(a.getId(), a.getCodigoPatrimonio(), a.getModelo(), a.getTipo(),
                a.getStatus().name(), a.getDataAquisicao(), a.calcularCustoManutencaoMensal());
    }
}
