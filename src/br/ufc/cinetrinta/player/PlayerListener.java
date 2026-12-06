// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.player;

import br.ufc.cinetrinta.catalogo.Midia;

// ouvinte de eventos do player
public interface PlayerListener {
    void onEstadoAlterado(EstadoPlayer novoEstado, Midia midiaAtual);

    default void onProgressoAtualizado(int minutoAtual, int duracaoTotal) {
    }

    void onEpisodioAvancado(String nomeProximoEpisodio);
}
