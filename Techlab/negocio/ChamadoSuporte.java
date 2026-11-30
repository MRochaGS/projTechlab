package Techlab.negocio;

import java.time.LocalDateTime;

public class ChamadoSuporte {
    private int id;                     
    private String titulo;
    private String descricao;
    private Prioridade prioridade;
    private LocalDateTime dataAbertura;
    private AtivoTI ativoRelacionado;

    public ChamadoSuporte(String titulo, String descricao, Prioridade prioridade,
                          AtivoTI ativoRelacionado) {
        this(titulo, descricao, prioridade, LocalDateTime.now(), ativoRelacionado);
    }

    public ChamadoSuporte(String titulo, String descricao, Prioridade prioridade,
                          LocalDateTime dataAbertura, AtivoTI ativoRelacionado) {
        setTitulo(titulo);
        setDescricao(descricao);
        setPrioridade(prioridade);
        setDataAbertura(dataAbertura);
        setAtivoRelacionado(ativoRelacionado);
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Prioridade getPrioridade() { return prioridade; }
    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public AtivoTI getAtivoRelacionado() { return ativoRelacionado; }

    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("O id deve ser maior que zero.");
        if (this.id != 0 && this.id != id) {
            throw new IllegalStateException("O id do chamado já foi definido e não pode mudar.");
        }
        this.id = id;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("O título é obrigatório.");
        this.titulo = titulo.trim();
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) throw new IllegalArgumentException("A descrição é obrigatória.");
        this.descricao = descricao.trim();
    }

    public void setPrioridade(Prioridade prioridade) {
        if (prioridade == null) throw new IllegalArgumentException("A prioridade é obrigatória.");
        this.prioridade = prioridade;
    }

    public void setDataAbertura(LocalDateTime dataAbertura) {
        if (dataAbertura == null) throw new IllegalArgumentException("A data de abertura é obrigatória.");
        this.dataAbertura = dataAbertura;
    }

    public void setAtivoRelacionado(AtivoTI ativoRelacionado) {
        if (ativoRelacionado == null) throw new IllegalArgumentException("O ativo relacionado é obrigatório.");
        this.ativoRelacionado = ativoRelacionado;
    }

    @Override
    public String toString() {
        return "Chamado[id=" + id + ", titulo=" + titulo + ", prioridade=" + prioridade
                + ", ativo=" + ativoRelacionado.getCodigoPatrimonio() + "]";
    }
}
