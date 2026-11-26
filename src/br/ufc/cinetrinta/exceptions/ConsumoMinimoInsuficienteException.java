// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RN03)
package br.ufc.cinetrinta.exceptions;

/**
 * Exceção lançada quando um perfil tenta avaliar um título sem ter assistido
 * a pelo menos 20% da duração total da obra (RN03).
 */
public class ConsumoMinimoInsuficienteException extends Exception {

    public ConsumoMinimoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
