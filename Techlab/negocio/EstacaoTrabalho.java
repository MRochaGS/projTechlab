package Techlab.negocio;

import java.time.LocalDateTime;
import java.util.List;

public class EstacaoTrabalho extends AtivoTI {

    private String departamento;
    private String processador;
    private String sistemaOperacional;

    public EstacaoTrabalho(String codigoPatrimonio, String modelo, StatusAtivo status,
                           LocalDateTime dataAquisicao, String departamento,
                           String processador, String sistemaOperacional) {
        super(codigoPatrimonio, modelo, status, dataAquisicao);
        setDepartamento(departamento);
        setProcessador(processador);
        setSistemaOperacional(sistemaOperacional);
    }

    public String getDepartamento() { return departamento; }
    public String getProcessador() { return processador; }
    public String getSistemaOperacional() { return sistemaOperacional; }

    public void setDepartamento(String departamento) {
        this.departamento = exigirTexto(departamento, "O departamento");
    }
    public void setProcessador(String processador) {
        this.processador = exigirTexto(processador, "O processador");
    }
    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = exigirTexto(sistemaOperacional, "O sistema operacional");
    }

    @Override
    public double calcularCustoManutencaoMensal() { return 150.0; }

    @Override
    public List<String> getAtributosEspecificos() {
        return List.of(departamento, processador, sistemaOperacional);
    }
}
