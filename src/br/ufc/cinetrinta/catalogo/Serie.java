// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Subclasse concreta que representa uma Série, estruturada em uma coleção
 * de Temporadas e Episódios sequenciais.
 */
public class Serie extends Midia {

    private List<Temporada> temporadas;
    private String criador;

    public Serie(
        String id,
        String titulo,
        String sinopse,
        Genero genero,
        ClassificacaoIndicativa classificacao,
        int anoLancamento,
        String caminhoPoster,
        String caminhoMidia,
        String criador
    ) {
        super(id, titulo, sinopse, genero, classificacao, anoLancamento, caminhoPoster, caminhoMidia);
        this.temporadas = new ArrayList<>();
        this.criador = criador != null ? criador.trim() : "";
    }

    public void adicionarTemporada(Temporada t) {
        if (t != null) {
            this.temporadas.add(t);
        }
    }

    public List<Temporada> getTemporadas() {
        return temporadas;
    }

    public void setTemporadas(List<Temporada> temporadas) {
        this.temporadas = temporadas != null ? new ArrayList<>(temporadas) : new ArrayList<>();
    }

    public String getCriador() {
        return criador;
    }

    public void setCriador(String criador) {
        this.criador = criador != null ? criador.trim() : "";
    }

    public int getQuantidadeTotalEpisodios() {
        int total = 0;
        for (Temporada t : temporadas) {
            total += t.getEpisodios().size();
        }
        return total;
    }

    @Override
    public int getDuracaoTotalMinutos() {
        int total = 0;
        for (Temporada t : temporadas) {
            total += t.getDuracaoTotalTemporada();
        }
        return total;
    }

    @Override
    public String getTipoMidia() {
        return "Série";
    }
}
