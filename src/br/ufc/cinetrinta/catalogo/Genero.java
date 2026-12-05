// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Representa os gêneros audiovisuais disponíveis no catálogo.
 */
public enum Genero {

    ACAO("Ação"),
    COMEDIA("Comédia"),
    DRAMA("Drama"),
    FICCAO_CIENTIFICA("Ficção Científica"),
    TERROR("Terror"),
    DOCUMENTARIO("Documentário"),
    ANIMACAO("Animação");

    private final String descricao;

    private Genero(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    // Retorna o nome do gênero para exibição.
    @Override
    public String toString() {
        return descricao;
    }
}
