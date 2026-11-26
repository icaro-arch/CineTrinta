// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RF02 / RN01 / RN02)
package br.ufc.cinetrinta.usuarios;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import br.ufc.cinetrinta.catalogo.Midia;

/**
 * Classe Abstrata que representa um Perfil de Visualização dentro da conta de um assinante.
 */
public abstract class Perfil {

    private String nome;
    private final Set<Midia> minhaListaFavoritos;
    private final Map<String, Integer> historicoTempoAssistido;

    public Perfil(String nome) {
        this.nome = nome != null ? nome.trim() : "Perfil";
        this.minhaListaFavoritos = new LinkedHashSet<>();
        this.historicoTempoAssistido = new LinkedHashMap<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome != null && !nome.isBlank()) {
            this.nome = nome.trim();
        }
    }

    public Set<Midia> getMinhaListaFavoritos() {
        return minhaListaFavoritos;
    }

    public Map<String, Integer> getHistoricoTempoAssistido() {
        return historicoTempoAssistido;
    }

    public void registrarProgresso(String idMidia, int minutosAssistidos) {
        if (idMidia == null || idMidia.isBlank()) {
            return;
        }
        historicoTempoAssistido.put(idMidia.trim(), Math.max(0, minutosAssistidos));
    }

    public int getMinutosAssistidos(String idMidia) {
        if (idMidia == null) {
            return 0;
        }
        return historicoTempoAssistido.getOrDefault(idMidia.trim(), 0);
    }

    /**
     * Verifica polimorficamente se este perfil tem permissão etária para acessar a mídia.
     */
    public abstract boolean podeAcessarMidia(Midia midia);

    /**
     * Retorna se o perfil é da modalidade Infantil ("Kids") ou "Adulto".
     */
    public abstract boolean isInfantil();
}
