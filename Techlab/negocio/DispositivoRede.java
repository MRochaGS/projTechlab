package Techlab.negocio;

import java.time.LocalDateTime;
import java.util.List;

public class DispositivoRede extends AtivoTI {

    private int numeroPortas;

    public DispositivoRede(String codigoPatrimonio, String modelo, StatusAtivo status,
                           LocalDateTime dataAquisicao, int numeroPortas) {
        super(codigoPatrimonio, modelo, status, dataAquisicao);
        setNumeroPortas(numeroPortas);
    }

    public int getNumeroPortas() { return numeroPortas; }

    public void setNumeroPortas(int numeroPortas) {
        if (numeroPortas <= 0) {
            throw new IllegalArgumentException("O número de portas deve ser maior que zero.");
        }
        this.numeroPortas = numeroPortas;
    }

    @Override
    public double calcularCustoManutencaoMensal() { return numeroPortas * 20.0; }

    @Override
    public List<String> getAtributosEspecificos() {
        return List.of(String.valueOf(numeroPortas));
    }
}
