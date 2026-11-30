package Techlab.negocio;

import java.time.LocalDateTime;
import java.util.List;

public abstract class AtivoTI {
    private int id;                     
    private String codigoPatrimonio;
    private String modelo;
    private StatusAtivo status;
    private LocalDateTime dataAquisicao;

    protected AtivoTI(String codigoPatrimonio, String modelo, StatusAtivo status,
                      LocalDateTime dataAquisicao) {
        setCodigoPatrimonio(codigoPatrimonio);
        setModelo(modelo);
        setStatus(status);
        setDataAquisicao(dataAquisicao);
    }

    public int getId() { return id; }
    public String getCodigoPatrimonio() { return codigoPatrimonio; }
    public String getModelo() { return modelo; }
    public StatusAtivo getStatus() { return status; }
    public LocalDateTime getDataAquisicao() { return dataAquisicao; }

    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("O id deve ser maior que zero.");
        if (this.id != 0 && this.id != id) {
            throw new IllegalStateException("O id do ativo já foi definido e não pode mudar.");
        }
        this.id = id;
    }

    public void setCodigoPatrimonio(String codigoPatrimonio) {
        this.codigoPatrimonio = exigirTexto(codigoPatrimonio, "O código de patrimônio");
    }

    public void setModelo(String modelo) {
        this.modelo = exigirTexto(modelo, "O modelo");
    }

    public void setStatus(StatusAtivo status) {
        if (status == null) throw new IllegalArgumentException("O status é obrigatório.");
        this.status = status;
    }

    public void setDataAquisicao(LocalDateTime dataAquisicao) {
        if (dataAquisicao == null) {
            throw new IllegalArgumentException("A data de aquisição é obrigatória.");
        }
        if (dataAquisicao.isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new IllegalArgumentException("A data de aquisição não pode estar no futuro.");
        }
        this.dataAquisicao = dataAquisicao;
    }

    public final String getTipo() { return getClass().getSimpleName(); }

    public abstract double calcularCustoManutencaoMensal();

    public abstract List<String> getAtributosEspecificos();

    protected static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return getTipo() + "[id=" + id + ", patrimonio=" + codigoPatrimonio
                + ", modelo=" + modelo + ", status=" + status + "]";
    }
}
