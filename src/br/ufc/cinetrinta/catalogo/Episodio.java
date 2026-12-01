// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Representa um Episódio individual dentro de uma Temporada de uma Série.
 */
public class Episodio {

    private int numeroEpisodio;
    private int duracaoMinutos;
    private String resumo;
    private String titulo;
    private String caminhoMidia;

    public Episodio(int numeroEpisodio, String titulo, String resumo, int duracaoMinutos, String caminhoMidia) {

        if (numeroEpisodio <= 0) {
            throw new IllegalArgumentException("Número do episódio inválido.");
        } else {
            this.numeroEpisodio = numeroEpisodio;
        }

        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título inválido.");
        } else {
            this.titulo = titulo.trim();
        }

        this.resumo = resumo != null ? resumo.trim() : "";

        if (duracaoMinutos <= 0) {
            throw new IllegalArgumentException("Duração inválida.");
        } else {
            this.duracaoMinutos = duracaoMinutos;
        }

        // adaptado: caminhoMidia é opcional (vazio usa o vídeo da série ou modo simulado)
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia.trim() : "";

    }

    public int getNumeroEpisodio() {
        return numeroEpisodio;
    }

    public void setNumeroEpisodio(int numeroEpisodio) {
        if (numeroEpisodio <= 0) {
            throw new IllegalArgumentException("Número do episódio inválido.");
        } else {
            this.numeroEpisodio = numeroEpisodio;
        }
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título inválido.");
        } else {
            this.titulo = titulo.trim();
        }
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
        if (duracaoMinutos <= 0) {
            throw new IllegalArgumentException("Duração inválida.");
        } else {
            this.duracaoMinutos = duracaoMinutos;
        }
    }

    public String getCaminhoMidia() {
        return caminhoMidia;
    }

    public void setCaminhoMidia(String caminhoMidia) {
        // adaptado: caminhoMidia é opcional (vazio usa o vídeo da série ou modo simulado)
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia.trim() : "";
    }

    @Override
    public String toString() {
        return "Ep:" + numeroEpisodio + " - " + titulo + " (" + duracaoMinutos + " min)";
    }
}
