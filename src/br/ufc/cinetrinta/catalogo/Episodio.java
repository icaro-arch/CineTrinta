// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Representa um Episódio individual dentro de uma Temporada de uma Série.
 */
public class Episodio {

    private int numeroEpisodio;
    private String titulo;
    private String resumo;
    private int duracaoMinutos;
    private String caminhoMidia;

    public Episodio(int numeroEpisodio, String titulo, String resumo, int duracaoMinutos, String caminhoMidia) {
        this.numeroEpisodio = Math.max(1, numeroEpisodio);
        this.titulo = titulo != null ? titulo.trim() : "";
        this.resumo = resumo != null ? resumo.trim() : "";
        this.duracaoMinutos = Math.max(1, duracaoMinutos);
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia : "";
    }

    public int getNumeroEpisodio() {
        return numeroEpisodio;
    }

    public void setNumeroEpisodio(int numeroEpisodio) {
        this.numeroEpisodio = Math.max(1, numeroEpisodio);
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo != null ? titulo.trim() : "";
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo != null ? resumo.trim() : "";
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = Math.max(1, duracaoMinutos);
    }

    public String getCaminhoMidia() {
        return caminhoMidia;
    }

    public void setCaminhoMidia(String caminhoMidia) {
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia : "";
    }

    @Override
    public String toString() {
        return "E" + numeroEpisodio + " - " + titulo + " (" + duracaoMinutos + " min)";
    }
}
