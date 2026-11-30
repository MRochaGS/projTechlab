package Techlab.dto;

import Techlab.negocio.ChamadoSuporte;
import java.time.LocalDateTime;

public record ChamadoDTO(int id, String titulo, String prioridade, LocalDateTime dataAbertura,
                         String codigoAtivo) {

    public static ChamadoDTO de(ChamadoSuporte c) {
        return new ChamadoDTO(c.getId(), c.getTitulo(), c.getPrioridade().name(),
                c.getDataAbertura(), c.getAtivoRelacionado().getCodigoPatrimonio());
    }
}
