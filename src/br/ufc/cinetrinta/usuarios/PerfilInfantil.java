// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RF02 / RN01 / RN02)
package br.ufc.cinetrinta.usuarios;

import br.ufc.cinetrinta.catalogo.Midia;

/**
 * Subclasse concreta que representa um Perfil Infantil (Kids).
 * Aplica a Regra de Negócio RN02: impede acesso a conteúdos com classificação > 12 anos.
 */
public class PerfilInfantil extends Perfil {

    public PerfilInfantil(String nome) {
        super(nome);
    }

    @Override
    public boolean podeAcessarMidia(Midia midia) {
        if (midia == null) {
            throw new IllegalArgumentException("A mídia não pode ser nula.");
        }
        
        if (midia.getClassificacao() == null) {
            return false;
        }
        return midia.getClassificacao().getIdadeMinima() <= GerenciadorUsuarios.LIMITE_IDADE_KIDS;
    }

    @Override
    public boolean isInfantil() {
        return true;
    }
}
