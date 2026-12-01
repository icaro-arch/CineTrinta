// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RF02 / RN01 / RN02)
package br.ufc.cinetrinta.usuarios;

import java.util.Collections;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;

/*  List: interface de uma lista ordenada que aceita repetidos e permite acessar por posição. Diferente do Set.
 *  Iterator: objeto que percorre uma coleção e permite remover itens com segurança durante o percurso 
 */

/**
 * Representa a Conta de um cliente assinante do CineTrinta.
 * Gerencia o plano contratado e a lista de perfis vinculados (aplicando a
 * RN01).
 */
public class ContaAssinante {

    private String email;
    private String senha;
    private String nomeTitular;
    private TipoPlano plano;
    private final List<Perfil> perfis;

    public ContaAssinante(String email, String senha, String nomeTitular, TipoPlano plano) {
        this.email = validarTexto(email, "O e-mail").toLowerCase(Locale.ROOT);
        this.senha = validarSenha(senha);
        this.nomeTitular = validarTexto(nomeTitular, "O nome do titular");
        this.plano = validarPlano(plano);
        this.perfis = new ArrayList<>();
    }

    // Validações reutilizáveis
    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio.");
        }
        return valor.trim();
    }

    private static String validarSenha(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("A senha não pode ser vazia.");
        }
        return senha; // sem trim: espaços podem fazer parte da senha
    }

    private static TipoPlano validarPlano(TipoPlano plano) {
        if (plano == null) {
            throw new IllegalArgumentException("O plano não pode ser nulo.");
        }
        return plano;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
            this.senha = validarSenha(senha);
    }

    public String getNomeTitular() {
        return nomeTitular;
    }

    public void setNomeTitular(String nomeTitular) {
            this.nomeTitular =validarTexto(nomeTitular, "O nome do titular");
    }

    public TipoPlano getPlano() {
        return plano;
    }

    // Só permite trocar de plano se os perfis atuais couberem no novo limite
    public void setPlano(TipoPlano plano) {
        validarPlano(plano);
        if (perfis.size() > plano.getLimiteMaximoPerfis()) {
            throw new IllegalStateException(
                    "Não é possível mudar para o " + plano.getNome()
                            + ": a conta tem " + perfis.size() + " perfis e o limite é "
                            + plano.getLimiteMaximoPerfis() + ". Remova perfis antes.");
        }
        this.plano = plano;
    }

    // Somente leitura: alterações passam por adicionarPerfil/removerPerfil
    public List<Perfil> getPerfis() {
        return Collections.unmodifiableList(perfis);
    }

    public void adicionarPerfil(Perfil novoPerfil) throws LimitePerfisExcedidoException {
        if (novoPerfil == null) {
            throw new IllegalArgumentException("O perfil não pode ser nulo.");
        }

        if (novoPerfil.getConta() != null) {
            throw new IllegalArgumentException("Este perfil já pertence a uma conta.");
        }

        if (perfis.size() >= plano.getLimiteMaximoPerfis()) {
            throw new LimitePerfisExcedidoException(
                    "Limite de perfis atingido para o " + plano.getNome()
                            + " (máximo de " + plano.getLimiteMaximoPerfis()
                            + (plano.getLimiteMaximoPerfis() == 1 ? " perfil)." : " perfis)."));
        }
        if (buscarPerfil(novoPerfil.getNome()) != null) {
            throw new IllegalArgumentException(
                    "Já existe um perfil chamado \"" + novoPerfil.getNome() + "\" nesta conta.");
        }
        perfis.add(novoPerfil);
        novoPerfil.setConta(this);
    }

    public boolean removerPerfil(String nomePerfil) {
        if (nomePerfil == null || nomePerfil.isBlank()) {
            return false;
        }
        String alvo = nomePerfil.trim();
        Iterator<Perfil> it = perfis.iterator();
        while (it.hasNext()) {
            Perfil p = it.next();
            if (p.getNome().equalsIgnoreCase(alvo)) {
                it.remove();
                p.setConta(null);
                return true;
            }
        }
        return false;
    }

    public Perfil buscarPerfil(String nomePerfil) {
        if (nomePerfil == null || nomePerfil.isBlank()) {
            return null;
        }
        String alvo = nomePerfil.trim();
        for (Perfil p : perfis) {
            if (p.getNome().equalsIgnoreCase(alvo)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "ContaAssinante[email=" + email + ", titular=" + nomeTitular
                + ", plano=" + plano.getNome() + ", perfis=" + perfis.size() + "]";
    }
}
