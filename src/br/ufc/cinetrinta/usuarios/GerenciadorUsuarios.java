// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RF02 / RN01 / RN02)
package br.ufc.cinetrinta.usuarios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.exceptions.ClassificacaoIndicativaException;

/**
 * Controlador responsável pelo cadastro, consulta e autenticação de contas de assinantes,
 * além da verificação das permissões de acesso de perfis (RF02).
 */
public class GerenciadorUsuarios {
    static final int LIMITE_IDADE_KIDS = 12;
    static final int IDADE_PADRAO_BLOQUEIO = 18;
    private final Map<String, ContaAssinante> contasPorEmail = new LinkedHashMap<>();

    private static String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            return ""; // Retorna string vazia para indicar e-mail inválido
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    //return false é conta nula, o e-mail vazio ou o e-mail já está em uso.
    public boolean cadastrarConta(ContaAssinante novaConta) {
        if (novaConta == null) {
            return false;
        }
        String chaveEmail = normalizarEmail(novaConta.getEmail());
        if (chaveEmail.isEmpty() || contasPorEmail.containsKey(chaveEmail)) {
            return false;
        }
        contasPorEmail.put(chaveEmail, novaConta);
        return true;
    }

    public boolean removerConta(String email) {
    String chave = normalizarEmail(email);
    if (chave.isEmpty()) {
        return false;
    }
    return contasPorEmail.remove(chave) != null;
    }

    public ContaAssinante autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            return null;
        }
        ContaAssinante conta = contasPorEmail.get(normalizarEmail(email));
        if (conta != null && conta.getSenha().equals(senha)) {
            return conta;
        }
        return null;
    }

    public ContaAssinante buscarPorEmail(String email) {
        return contasPorEmail.get(normalizarEmail(email));
    }

    public List<ContaAssinante> listarTodasContas() {
        return new ArrayList<>(contasPorEmail.values());
    }

    /**
     * Valida a Regra de Negócio RN02 antes de abrir ou reproduzir uma mídia.
     */
    public void validarAcessoEtario(Perfil perfil, Midia midia) throws ClassificacaoIndicativaException {
        if (perfil == null || midia == null) {
            throw new ClassificacaoIndicativaException("Perfil ou mídia inválida para verificação etária.");
        }
        if (!perfil.podeAcessarMidia(midia)) {
            int idadeExigida = midia.getClassificacao() != null ? midia.getClassificacao().getIdadeMinima() : IDADE_PADRAO_BLOQUEIO;
            throw new ClassificacaoIndicativaException(
                "Acesso bloqueado para o perfil infantil \"" + perfil.getNome() + "\": "
                    + "\"" + midia.getTitulo() + "\" exige classificação de " + idadeExigida + " anos (limite Kids: até " + LIMITE_IDADE_KIDS + " anos)."
            );
        }
    }
}
