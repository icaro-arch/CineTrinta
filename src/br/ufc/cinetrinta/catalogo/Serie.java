// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma série composta por temporadas e episódios.
 */
public class Serie extends Midia {

    // Composição: uma série contém várias temporadas.
    private List<Temporada> temporadas = new ArrayList<>();
    private String criador;

    public Serie(String id, String titulo, String sinopse,
            Genero genero, ClassificacaoIndicativa classificacao,
            int anoLancamento, String caminhoPoster,
            String caminhoMidia, String criador) {

        super(id, titulo, sinopse, genero, classificacao,
                anoLancamento, caminhoPoster, caminhoMidia);

        setCriador(criador);
    }

    public void adicionarTemporada(Temporada t) {
        if (t == null) {
            throw new IllegalArgumentException("Temporada inválida.");
        } else {
            this.temporadas.add(t);
        }
    }

    public String getCriador() {
        return criador;
    }

    public void setCriador(String criador) {
        if (criador == null || criador.isBlank()) {
            throw new IllegalArgumentException("Nome do criador inválido.");
        } else {
            this.criador = criador.trim();
        }
    }

    public List<Temporada> getTemporadas() {
        return this.temporadas;
    }

    // Substitui a lista de temporadas, ignorando elementos nulos.
    // Utilizado na edição de séries e na integração com o Stremio.
    public void setTemporadas(List<Temporada> temporadas) {
        List<Temporada> novaLista = new ArrayList<>();

        if (temporadas != null) {
            for (Temporada t : temporadas) {
                if (t != null) {
                    novaLista.add(t);
                }
            }
        }

        this.temporadas = novaLista;
    }

    // Soma a quantidade de episódios de todas as temporadas.
    public int getQuantidadeTotalEpisodios() {
        int totalEpisodios = 0;

        for (Temporada t : this.temporadas) {
            if (t != null && t.getEpisodios() != null) {
                totalEpisodios += t.getEpisodios().size();
            }
        }

        return totalEpisodios;
    }

    // Reaproveita o cálculo de duração implementado em Temporada.
    @Override
    public int getDuracaoTotalMinutos() {
        int totalDuracao = 0;

        for (Temporada t : this.temporadas) {
            if (t != null) {
                totalDuracao += t.getDuracaoTotalTemporada();
            }
        }

        return totalDuracao;
    }

    @Override
    public String getTipoMidia() {
        return "Série";
    }
}
