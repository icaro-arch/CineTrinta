// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Responsável pelo cadastro, atualização, remoção
 * e busca de mídias no catálogo.
 */
public class RepositorioCatalogo {

    private final List<Midia> acervo = new ArrayList<>();

    public synchronized void cadastrarMidia(Midia midia) {

        if (midia == null || midia.getId() == null || midia.getId().isBlank()) {
            return;
        }

        // Cadastra apenas mídias que ainda não existem no acervo.
        if (buscarPorId(midia.getId()) == null) {
            acervo.add(midia);
        }
    }

    public synchronized Midia buscarPorId(String id) {
        if (id == null) {
            return null;
        }

        String alvo = id.trim();

        // Busca a mídia pelo ID, ignorando maiúsculas e minúsculas.
        for (Midia m : acervo) {
            if (m.getId().equalsIgnoreCase(alvo)) {
                return m;
            }
        }

        return null;
    }

    public synchronized boolean atualizarMidia(String id, Midia novosDados) {
        if (id == null || novosDados == null) {
            return false;
        }

        for (int i = 0; i < acervo.size(); i++) {
            Midia atual = acervo.get(i);

            if (atual.getId().equalsIgnoreCase(id.trim())) {

                // Preserva a identidade e as métricas da mídia original.
                novosDados.setId(atual.getId());
                novosDados.setTotalVisualizacoes(atual.getTotalVisualizacoes());
                novosDados.setMediaAvaliacoes(atual.getMediaAvaliacoes());

                acervo.set(i, novosDados);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean removerMidia(String id) {

        Midia midia = buscarPorId(id);

        if (midia == null) {
            return false;
        } else {
            return acervo.remove(midia);
        }
    }

    public synchronized List<Midia> buscarPorTitulo(String termoBusca) {
        if (termoBusca == null || termoBusca.isBlank()) {
            return listarTodas();
        }

        String termoNormalizado = termoBusca.trim().toLowerCase(Locale.ROOT);
        List<Midia> resultados = new ArrayList<>();

        // Busca por trechos do título, ignorando maiúsculas e minúsculas.
        for (Midia m : acervo) {
            if (m.getTitulo().toLowerCase(Locale.ROOT).contains(termoNormalizado)) {
                resultados.add(m);
            }
        }

        return resultados;
    }

    public synchronized List<Midia> filtrarPorGenero(Genero genero) {

        List<Midia> resultados = new ArrayList<>();

        if (genero == null) {
            return resultados;
        }

        // Adiciona apenas as mídias do gênero informado.
        for (Midia m : acervo) {
            if (m.getGenero() == genero) {
                resultados.add(m);
            }
        }

        return resultados;
    }

    public synchronized List<Midia> filtrarPorAno(int ano) {

        List<Midia> resultados = new ArrayList<>();

        for (Midia m : acervo) {
            if (m.getAnoLancamento() == ano) {
                resultados.add(m);
            }
        }

        return resultados;
    }

    public synchronized List<Midia> listarTodas() {

        // Retorna uma cópia da lista para proteger o acervo original.
        return new ArrayList<>(acervo);
    }

}