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

    public void registrarAvaliacao(Perfil perfil, Midia midia, int estrelas, String comentario)
            throws ConsumoMinimoInsuficienteException,IllegalArgumentException {
        if (perfil == null || midia == null || perfil.getNome() == null || perfil.getNome().isBlank()) {
            throw new IllegalArgumentException("Perfil e mídia são obrigatórios para avaliar.");
        }

        int minutosAssistidos = perfil.getMinutosAssistidos(midia.getId());
        int duracaoTotal = midia.getDuracaoTotalMinutos();

        int minimoNecessario = (duracaoTotal+4)/5;

        if(duracaoTotal <= 0){
            throw new IllegalArgumentException("Mídia com duração total inválida");
        }
        else if (minutosAssistidos < minimoNecessario) {
            int porcentagem = (minutosAssistidos * 100 / duracaoTotal);
            throw new ConsumoMinimoInsuficienteException(
                String.format(
                    "Consumo mínimo insuficiente: \"%s\" teve %d%% assistido (%d/%d min). É necessário assistir pelo menos 20%% (%d min) para avaliar.",
                    midia.getTitulo(), porcentagem, minutosAssistidos, duracaoTotal, minimoNecessario
                )
            );
        }

        // pra evitar reviewbombing analisamos se ja há um comentario do perfil naquela midia que ele esta tentando comentar
        // adaptado: comparação case-insensitive consistente com os demais métodos do serviço
        for (Avaliacao existente : todasAvaliacoes) {
            if (existente.getIdMidia().equalsIgnoreCase(midia.getId().trim())
                    && existente.getNomePerfilAutor().equalsIgnoreCase(perfil.getNome().trim())) {

                existente.setEstrelas(estrelas);
                existente.setComentario(comentario);
                midia.setMediaAvaliacoes(calcularMediaAvaliacoes(midia.getId()));
                return;
            }
        }

        Avaliacao nova = new Avaliacao(midia.getId(), perfil.getNome(), estrelas, comentario);
        todasAvaliacoes.add(nova);
        midia.setMediaAvaliacoes(calcularMediaAvaliacoes(midia.getId()));
    }

    public double calcularMediaAvaliacoes(String idMidia) {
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

    public List<Avaliacao> listarAvaliacoesDaMidia(String idMidia) {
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

    // novo: busca a avaliação já registrada por um perfil específico para uma mídia
    public Avaliacao buscarAvaliacaoDoPerfil(String idMidia, String nomePerfil) {
        if (idMidia == null || idMidia.isBlank() || nomePerfil == null || nomePerfil.isBlank()) {
            return null;
        }
        String idLimpo = idMidia.trim();
        String perfilLimpo = nomePerfil.trim();
        for (Avaliacao av : todasAvaliacoes) {
            if (av.getIdMidia().equalsIgnoreCase(idLimpo)
                    && av.getNomePerfilAutor().equalsIgnoreCase(perfilLimpo)) {
                return av;
            }
        }
        return null;
    }

    public List<Avaliacao> listarTodasAvaliacoes() {
        return new ArrayList<>(todasAvaliacoes);
    }

    public void carregarAvaliacoes(List<Avaliacao> avaliacoes) {
        // adaptado: limpa a lista antes de recarregar para evitar duplicatas
        todasAvaliacoes.clear();
        if (avaliacoes != null) {
            for (Avaliacao av : avaliacoes) {
                if (av != null) {
                    todasAvaliacoes.add(av);
                }
            }
        }
    }

    /**
     * Adiciona uma midia a lista de favoritos (Minha Lista) do perfil garantindo unicidade.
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
        // adaptado: Perfil agora encapsula favoritos com Set imutável
        perfil.adicionarFavorito(midia);
    }

    public void removerDosFavoritos(Perfil perfil, Midia midia) {
        //return (nada) serve pra não dar uma excessão de ponteiro vazio no .remove(midia)
        if (perfil == null || midia == null) {
            return;
        }
        // adaptado: Perfil agora encapsula favoritos com Set imutável
        perfil.removerFavorito(midia);
    }
}
