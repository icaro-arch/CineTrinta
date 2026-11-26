// Responsável pelo código e apresentação: João Cauã Barbosa Silva (RN01)
package br.ufc.cinetrinta.exceptions;

/**
 * Exceção lançada quando uma Conta tenta criar mais perfis do que o limite
 * permitido pelo seu Plano de Assinatura (RN01).
 */
public class LimitePerfisExcedidoException extends Exception {

    public LimitePerfisExcedidoException(String mensagem) {
        super(mensagem);
    }
}
