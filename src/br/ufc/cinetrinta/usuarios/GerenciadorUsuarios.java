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

    private final Map<String, ContaAssinante> contasPorEmail = new LinkedHashMap<>();

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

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

    public ContaAssinante autenticar(String email, String senha) {
        if (email == null || senha == null) {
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

    public boolean removerConta(String email) {
        String chaveEmail = normalizarEmail(email);
        if (chaveEmail.isEmpty()) {
            return false;
        }
        return contasPorEmail.remove(chaveEmail) != null;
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
            int idadeExigida = midia.getClassificacao() != null ? midia.getClassificacao().getIdadeMinima() : 18;
            throw new ClassificacaoIndicativaException(
                "Acesso bloqueado para o perfil infantil \"" + perfil.getNome() + "\": "
                    + "\"" + midia.getTitulo() + "\" exige classificação de " + idadeExigida + " anos (limite Kids: até 12 anos)."
            );
        }
    }
}
