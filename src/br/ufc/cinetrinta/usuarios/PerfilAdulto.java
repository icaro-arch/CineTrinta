package br.ufc.cinetrinta.usuarios;

import br.ufc.cinetrinta.catalogo.Midia;

/**
 * Subclasse concreta que representa um Perfil Comum/Adulto (sem restrição de faixa etária).
 */
public class PerfilAdulto extends Perfil {

    public PerfilAdulto(String nome) {
        super(nome);
    }

    @Override
    public boolean podeAcessarMidia(Midia midia) {
        return true;
    }

    @Override
    public boolean isInfantil() {
        return false;
    }
}
