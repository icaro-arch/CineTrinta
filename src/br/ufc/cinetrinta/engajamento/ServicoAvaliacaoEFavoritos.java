// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RF03 / RN03)
package br.ufc.cinetrinta.engajamento;

import java.util.ArrayList;
import java.util.List;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.exceptions.ConsumoMinimoInsuficienteException;
import br.ufc.cinetrinta.exceptions.FavoritoDuplicadoException;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Serviço responsável por gerenciar as avaliações dos títulos, recalcular médias
 * e manipular a lista de favoritos ("Minha Lista") aplicando a RN03.
 */
public class ServicoAvaliacaoEFavoritos {

    private final List<Avaliacao> todasAvaliacoes = new ArrayList<>();

    public synchronized void registrarAvaliacao(Perfil perfil, Midia midia, int estrelas, String comentario)
            throws ConsumoMinimoInsuficienteException {
        if (perfil == null || midia == null) {
            throw new IllegalArgumentException("Perfil e mídia são obrigatórios para avaliar.");
        }

        int minutosAssistidos = perfil.getMinutosAssistidos(midia.getId());
        int duracaoTotal = midia.getDuracaoTotalMinutos();
        int minimoNecessario = duracaoTotal > 0 ? (int) Math.ceil(duracaoTotal * 0.20) : 1;

        if (duracaoTotal <= 0 || minutosAssistidos * 5 < duracaoTotal) {
            double pct = duracaoTotal > 0 ? (minutosAssistidos * 100.0 / duracaoTotal) : 0.0;
            throw new ConsumoMinimoInsuficienteException(
                String.format(
                    "Consumo mínimo insuficiente (RN03): \"%s\" teve %.0f%% assistido (%d/%d min). "
                        + "É necessário assistir pelo menos 20%% (%d min) para avaliar.",
                    midia.getTitulo(), pct, minutosAssistidos, duracaoTotal, minimoNecessario
                )
            );
        }

        Avaliacao nova = new Avaliacao(midia.getId(), perfil.getNome(), estrelas, comentario);
        todasAvaliacoes.add(nova);
        midia.setMediaAvaliacoes(calcularMediaAvaliacoes(midia.getId()));
    }

    public synchronized double calcularMediaAvaliacoes(String idMidia) {
        if (idMidia == null || idMidia.isBlank()) {
            return 0.0;
        }
        int soma = 0;
        int quantidade = 0;
        for (Avaliacao av : todasAvaliacoes) {
            if (av.getIdMidia().equalsIgnoreCase(idMidia.trim())) {
                soma += av.getEstrelas();
                quantidade++;
            }
        }
        return quantidade == 0 ? 0.0 : (double) soma / quantidade;
    }

    public synchronized List<Avaliacao> listarAvaliacoesDaMidia(String idMidia) {
        List<Avaliacao> resultado = new ArrayList<>();
        if (idMidia == null || idMidia.isBlank()) {
            return resultado;
        }
        for (Avaliacao av : todasAvaliacoes) {
            if (av.getIdMidia().equalsIgnoreCase(idMidia.trim())) {
                resultado.add(av);
            }
        }
        return resultado;
    }

    public synchronized List<Avaliacao> listarTodasAvaliacoes() {
        return new ArrayList<>(todasAvaliacoes);
    }

    public synchronized void carregarAvaliacoes(List<Avaliacao> avaliacoes) {
        todasAvaliacoes.clear();
        if (avaliacoes != null) {
            todasAvaliacoes.addAll(avaliacoes);
        }
    }

    /**
     * Adiciona uma mídia à lista de favoritos do perfil garantindo unicidade (RN03).
     */
    public void adicionarAosFavoritos(Perfil perfil, Midia midia) throws FavoritoDuplicadoException {
        if (perfil == null || midia == null) {
            throw new IllegalArgumentException("Perfil e mídia são obrigatórios.");
        }
        if (perfil.getMinhaListaFavoritos().contains(midia)) {
            throw new FavoritoDuplicadoException(
                "A obra \"" + midia.getTitulo() + "\" já está na Minha Lista do perfil \"" + perfil.getNome() + "\"."
            );
        }
        perfil.getMinhaListaFavoritos().add(midia);
    }

    public void removerDosFavoritos(Perfil perfil, Midia midia) {
        if (perfil == null || midia == null) {
            return;
        }
        perfil.getMinhaListaFavoritos().remove(midia);
    }
}
