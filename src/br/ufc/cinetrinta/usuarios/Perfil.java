// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RF02 / RN01 / RN02)
package br.ufc.cinetrinta.usuarios;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import br.ufc.cinetrinta.catalogo.Midia;

// Classe Abstrata que representa um Perfil de Visualização dentro da conta de um assinante
public abstract class Perfil {

    private String nome;
    private final Set<Midia> minhaListaFavoritos;
    private final Map<String, Integer> historicoTempoAssistido;
    private ContaAssinante conta; // conta dona do perfil (null = perfil ainda sem conta)

    public Perfil(String nome) {
        this.nome = validarNome(nome);
        this.minhaListaFavoritos = new LinkedHashSet<>();
        this.historicoTempoAssistido = new LinkedHashMap<>();
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do perfil não pode ser vazio.");
        }
        return nome.trim();
    }

    public String getNome() {
        return nome;
    }

    ContaAssinante getConta() {
        return conta;
    }

    void setConta(ContaAssinante conta) {
        this.conta = conta;
    }

    // Somente leitura das coleções
    public Set<Midia> getMinhaListaFavoritos() {
        return Collections.unmodifiableSet(minhaListaFavoritos);
    }

    public Map<String, Integer> getHistoricoTempoAssistido() {
        return Collections.unmodifiableMap(historicoTempoAssistido);
    }

    // Métodos para alterar os favoritos de forma controlada
    public boolean adicionarFavorito(Midia midia) {
        if (midia == null) {
            throw new IllegalArgumentException("A mídia não pode ser nula.");
        }
        return minhaListaFavoritos.add(midia); // false se já existia (RN03)
    }

    public boolean removerFavorito(Midia midia) {
        return minhaListaFavoritos.remove(midia);
    }

    // E se idMidia não existir?
    public void registrarProgresso(String idMidia, int minutosAssistidos) {
        if (idMidia == null || idMidia.isBlank()) {
            throw new IllegalArgumentException("O ID da mídia não pode ser vazio.");
        }
        if (minutosAssistidos < 0) {
            throw new IllegalArgumentException("Os minutos assistidos não podem ser negativos.");
        }
        historicoTempoAssistido.put(idMidia.trim(), minutosAssistidos);
    }

    public void removerProgresso(String idMidia) {
        if (idMidia != null && !idMidia.isBlank()) {
            historicoTempoAssistido.remove(idMidia.trim());
        }
    }

    public int getMinutosAssistidos(String idMidia) {
        if (idMidia == null || idMidia.isBlank()) {
            return 0;
        }
        return historicoTempoAssistido.getOrDefault(idMidia.trim(), 0);
    }

    // Verifica polimorficamente se este perfil tem permissão etária para acessar a mídia.
    public abstract boolean podeAcessarMidia(Midia midia);

    // Retorna se o perfil é da modalidade Infantil ("Kids") ou "Adulto".
    public abstract boolean isInfantil();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[nome=" + nome + ", favoritos=" + minhaListaFavoritos.size() + "]";
    }
}
