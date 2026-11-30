package Techlab.negocio;

import java.time.LocalDateTime;
import java.util.List;

public class Servidor extends AtivoTI {

    private String ipEstatico;
    private String sistemaOperacional;
    private int memoriaRAM;

    public Servidor(String codigoPatrimonio, String modelo, StatusAtivo status,
                    LocalDateTime dataAquisicao, String ipEstatico,
                    String sistemaOperacional, int memoriaRAM) {
        super(codigoPatrimonio, modelo, status, dataAquisicao);
        setIpEstatico(ipEstatico);
        setSistemaOperacional(sistemaOperacional);
        setMemoriaRAM(memoriaRAM);
    }

    public String getIpEstatico() { return ipEstatico; }
    public String getSistemaOperacional() { return sistemaOperacional; }
    public int getMemoriaRAM() { return memoriaRAM; }

    public void setIpEstatico(String ipEstatico) {
        String ip = exigirTexto(ipEstatico, "O IP estático");
        if (!ip.matches("(\\d{1,3}\\.){3}\\d{1,3}")) {
            throw new IllegalArgumentException("IP inválido: " + ip);
        }
        for (String parte : ip.split("\\.")) {
            if (Integer.parseInt(parte) > 255) throw new IllegalArgumentException("IP inválido: " + ip);
        }
        this.ipEstatico = ip;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = exigirTexto(sistemaOperacional, "O sistema operacional");
    }

    public void setMemoriaRAM(int memoriaRAM) {
        if (memoriaRAM <= 0) throw new IllegalArgumentException("A RAM deve ser maior que zero.");
        this.memoriaRAM = memoriaRAM;
    }

    @Override
    public double calcularCustoManutencaoMensal() { return memoriaRAM * 15.0; }

    @Override
    public List<String> getAtributosEspecificos() {
        return List.of(ipEstatico, sistemaOperacional, String.valueOf(memoriaRAM));
    }
}
