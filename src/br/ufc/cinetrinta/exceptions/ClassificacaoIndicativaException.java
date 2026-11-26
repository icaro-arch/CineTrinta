// Responsável pelo código e apresentação: João Cauã Barbosa Silva / Paulo Ícaro Matias Franco (RN02)
package br.ufc.cinetrinta.exceptions;

/**
 * Exceção lançada quando um Perfil Infantil (Kids) tenta acessar ou reproduzir
 * uma mídia com classificação indicativa superior a 12 anos (RN02).
 */
public class ClassificacaoIndicativaException extends Exception {

    public ClassificacaoIndicativaException(String mensagem) {
        super(mensagem);
    }
}
