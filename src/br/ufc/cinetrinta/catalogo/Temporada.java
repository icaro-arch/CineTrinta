// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma Temporada pertencente a uma Série, contendo uma lista de Episódios.
 */
public class Temporada {

    private int numeroTemporada;
    private final List<Episodio> episodios;

    public Temporada(int numeroTemporada) {
        this.numeroTemporada = Math.max(1, numeroTemporada);
        this.episodios = new ArrayList<>();
    }

    public void adicionarEpisodio(Episodio ep) {
        if (ep != null) {
            this.episodios.add(ep);
        }
    }

    public List<Episodio> getEpisodios() {
        return episodios;
    }

    public int getNumeroTemporada() {
        return numeroTemporada;
    }

    public void setNumeroTemporada(int numeroTemporada) {
        this.numeroTemporada = Math.max(1, numeroTemporada);
    }

    public int getDuracaoTotalTemporada() {
        int soma = 0;
        for (Episodio ep : episodios) {
            soma += ep.getDuracaoMinutos();
        }
        return soma;
    }
}
