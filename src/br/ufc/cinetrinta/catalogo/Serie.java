// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Subclasse concreta que representa uma Série, estruturada em uma coleção
 * de Temporadas e Episódios sequenciais.
 */
public class Serie extends Midia {

    private List<Temporada> temporadas = new ArrayList<>();
    private String criador;

    public Serie(String id,
            String titulo,
            String sinopse,
            Genero genero,
            ClassificacaoIndicativa classificacao,
            int anoLancamento,
            String caminhoPoster,
            String caminhoMidia,
            String criador) {

        super(id, titulo, sinopse, genero, classificacao, anoLancamento, caminhoPoster, caminhoMidia);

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

    public int getQuantidadeTotalEpisodios() {
        int totalEpisodios = 0;
        for (Temporada t : this.temporadas) {
            if (t != null && t.getEpisodios() != null) {
                totalEpisodios += t.getEpisodios().size();
            }
        }
        return totalEpisodios;
    }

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
