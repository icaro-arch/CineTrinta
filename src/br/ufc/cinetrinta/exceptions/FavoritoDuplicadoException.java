// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RN03)
package br.ufc.cinetrinta.exceptions;

/**
 * Exceção lançada caso o usuário tente adicionar em duplicidade um mesmo
 * título na lista de favoritos ("Minha Lista") do perfil (RN03).
 */
public class FavoritoDuplicadoException extends Exception {

    public FavoritoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
