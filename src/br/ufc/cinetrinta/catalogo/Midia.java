// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.Objects;

/**
 * Classe Abstrata base que representa qualquer conteúdo audiovisual do catálogo
 * (Filmes, Séries, Documentários/Curtas).
 */
public abstract class Midia {

    private String id;
    private String titulo;
    private String sinopse;
    private Genero genero;
    private ClassificacaoIndicativa classificacao;
    private int anoLancamento;
    private String caminhoPoster;
    private String caminhoMidia;
    private double mediaAvaliacoes;
    private int totalVisualizacoes;

    public Midia(
        String id,
        String titulo,
        String sinopse,
        Genero genero,
        ClassificacaoIndicativa classificacao,
        int anoLancamento,
        String caminhoPoster,
        String caminhoMidia
    ) {
        this.id = Objects.requireNonNull(id, "id não pode ser nulo").trim();
        this.titulo = titulo != null ? titulo.trim() : "";
        this.sinopse = sinopse != null ? sinopse.trim() : "";
        this.genero = genero != null ? genero : Genero.DRAMA;
        this.classificacao = classificacao != null ? classificacao : ClassificacaoIndicativa.LIVRE;
        this.anoLancamento = anoLancamento;
        this.caminhoPoster = caminhoPoster != null ? caminhoPoster : "";
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia : "";
        this.mediaAvaliacoes = 0.0;
        this.totalVisualizacoes = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id != null && !id.isBlank()) {
            this.id = id.trim();
        }
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo != null ? titulo.trim() : "";
    }

    public String getSinopse() {
        return sinopse;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse != null ? sinopse.trim() : "";
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        if (genero != null) {
            this.genero = genero;
        }
    }

    public ClassificacaoIndicativa getClassificacao() {
        return classificacao;
    }

    public void setClassificacao(ClassificacaoIndicativa classificacao) {
        if (classificacao != null) {
            this.classificacao = classificacao;
        }
    }

    public int getAnoLancamento() {
        return anoLancamento;
    }

    public void setAnoLancamento(int anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

    public String getCaminhoPoster() {
        return caminhoPoster;
    }

    public void setCaminhoPoster(String caminhoPoster) {
        this.caminhoPoster = caminhoPoster != null ? caminhoPoster : "";
    }

    public String getCaminhoMidia() {
        return caminhoMidia;
    }

    public void setCaminhoMidia(String caminhoMidia) {
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia : "";
    }

    public double getMediaAvaliacoes() {
        return mediaAvaliacoes;
    }

    public void setMediaAvaliacoes(double mediaAvaliacoes) {
        this.mediaAvaliacoes = Math.max(0.0, Math.min(5.0, mediaAvaliacoes));
    }

    public int getTotalVisualizacoes() {
        return totalVisualizacoes;
    }

    public void setTotalVisualizacoes(int totalVisualizacoes) {
        this.totalVisualizacoes = Math.max(0, totalVisualizacoes);
    }

    public void incrementarVisualizacoes() {
        this.totalVisualizacoes++;
    }

    public abstract int getDuracaoTotalMinutos();

    public abstract String getTipoMidia();

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Midia outra)) return false;
        return Objects.equals(this.id, outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return titulo + " (" + anoLancamento + ") [" + getTipoMidia() + "]";
    }
}
