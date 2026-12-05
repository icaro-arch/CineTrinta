// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma temporada de uma série, contendo uma lista de episódios.
 */
public class Temporada {

    private int numeroTemporada;

    // composição: uma temporada contém vários episódios.
    private List<Episodio> episodios = new ArrayList<>();

    public Temporada(int numeroTemporada) {
        if (numeroTemporada <= 0) {
            throw new IllegalArgumentException("Número da temporada inválido.");
        } else {
            this.numeroTemporada = numeroTemporada;
        }
    }

    public void adicionarEpisodio(Episodio ep) {
        if (ep == null) {
            throw new IllegalArgumentException("Episódio inválido.");
        } else {
            episodios.add(ep);
        }
    }

    public List<Episodio> getEpisodios() {
        return this.episodios;
    }

    public int getNumeroTemporada() {
        return numeroTemporada;
    }

    // Percorre os episódios e soma suas durações.
    public int getDuracaoTotalTemporada() {
        int total = 0;

        for (Episodio ep : this.episodios) {
            if (ep != null) {
                total += ep.getDuracaoMinutos();
            }
        }

        return total;
    }
}
