// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Classe responsável pelo gerenciamento do acervo de mídias do CineTrinta (CRUD e buscas).
 */
public class RepositorioCatalogo {

    private final List<Midia> acervo = new ArrayList<>();

    public synchronized void cadastrarMidia(Midia midia) {
        if (midia == null || midia.getId() == null || midia.getId().isBlank()) {
            return;
        }
        if (buscarPorId(midia.getId()) == null) {
            acervo.add(midia);
        }
    }

    public synchronized boolean atualizarMidia(String id, Midia novosDados) {
        if (id == null || novosDados == null) {
            return false;
        }
        for (int i = 0; i < acervo.size(); i++) {
            Midia atual = acervo.get(i);
            if (atual.getId().equalsIgnoreCase(id.trim())) {
                novosDados.setId(atual.getId());
                if (novosDados.getTotalVisualizacoes() == 0 && atual.getTotalVisualizacoes() > 0) {
                    novosDados.setTotalVisualizacoes(atual.getTotalVisualizacoes());
                }
                if (novosDados.getMediaAvaliacoes() == 0.0 && atual.getMediaAvaliacoes() > 0.0) {
                    novosDados.setMediaAvaliacoes(atual.getMediaAvaliacoes());
                }
                acervo.set(i, novosDados);
                return true;
            }
        }
        return false;
    }

    public synchronized boolean removerMidia(String id) {
        if (id == null) {
            return false;
        }
        return acervo.removeIf(m -> m.getId().equalsIgnoreCase(id.trim()));
    }

    public synchronized Midia buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        String alvo = id.trim();
        for (Midia m : acervo) {
            if (m.getId().equalsIgnoreCase(alvo)) {
                return m;
            }
        }
        return null;
    }

    public synchronized List<Midia> buscarPorTitulo(String termoBusca) {
        if (termoBusca == null || termoBusca.isBlank()) {
            return listarTodas();
        }
        String termoNormalizado = termoBusca.trim().toLowerCase(Locale.ROOT);
        List<Midia> resultados = new ArrayList<>();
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
        return new ArrayList<>(acervo);
    }
}
