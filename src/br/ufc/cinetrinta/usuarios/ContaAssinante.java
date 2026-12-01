// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RF02 / RN01 / RN02)
package br.ufc.cinetrinta.usuarios;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;

/**
 * Representa a Conta de um cliente assinante do CineTrinta.
 * Gerencia o plano contratado e a lista de perfis vinculados (aplicando a RN01).
 */
public class ContaAssinante {

    private String email;
    private String senha;
    private String nomeTitular;
    private TipoPlano plano;
    private List<Perfil> perfis;

    public ContaAssinante(String email, String senha, String nomeTitular, TipoPlano plano) {
        this.email = email != null ? email.trim() : "";
        this.senha = senha != null ? senha : "";
        this.nomeTitular = nomeTitular != null ? nomeTitular.trim() : "";
        this.plano = plano != null ? plano : TipoPlano.BASICO;
        this.perfis = new ArrayList<>();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email != null) {
            this.email = email.trim();
        }
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        if (senha != null) {
            this.senha = senha;
        }
    }

    public String getNomeTitular() {
        return nomeTitular;
    }

    public void setNomeTitular(String nomeTitular) {
        if (nomeTitular != null) {
            this.nomeTitular = nomeTitular.trim();
        }
    }

    public TipoPlano getPlano() {
        return plano;
    }

    public void setPlano(TipoPlano plano) {
        if (plano != null) {
            this.plano = plano;
        }
    }

    public void alterarPlano(TipoPlano novoPlano) throws LimitePerfisExcedidoException {
        if (novoPlano == null) {
            throw new IllegalArgumentException("O plano não pode ser nulo.");
        }
        if (perfis.size() > novoPlano.getLimiteMaximoPerfis()) {
            throw new LimitePerfisExcedidoException(
                "Não é possível mudar para o " + novoPlano.getNome()
                    + " com " + perfis.size() + " perfis ativos (limite máximo de "
                    + novoPlano.getLimiteMaximoPerfis()
                    + (novoPlano.getLimiteMaximoPerfis() == 1 ? " perfil). " : " perfis). ")
                    + "Remova os perfis excedentes antes de reduzir o plano."
            );
        }
        this.plano = novoPlano;
    }

    public void validarLimitePerfis() throws LimitePerfisExcedidoException {
        if (perfis.size() >= plano.getLimiteMaximoPerfis()) {
            throw new LimitePerfisExcedidoException(
                "Limite de perfis atingido para o " + plano.getNome()
                    + " (máximo de " + plano.getLimiteMaximoPerfis()
                    + (plano.getLimiteMaximoPerfis() == 1 ? " perfil)." : " perfis).")
            );
        }
    }

    public List<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(List<Perfil> perfis) {
        this.perfis = perfis != null ? new ArrayList<>(perfis) : new ArrayList<>();
    }

    public void adicionarPerfil(Perfil novoPerfil) throws LimitePerfisExcedidoException {
        if (novoPerfil == null) {
            throw new IllegalArgumentException("O perfil não pode ser nulo.");
        }
        validarLimitePerfis();
        if (buscarPerfil(novoPerfil.getNome()) != null) {
            throw new IllegalArgumentException("Já existe um perfil chamado \"" + novoPerfil.getNome() + "\" nesta conta.");
        }
        perfis.add(novoPerfil);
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
}
