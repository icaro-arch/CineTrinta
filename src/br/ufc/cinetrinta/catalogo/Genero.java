package br.ufc.cinetrinta.catalogo;

/**
 * Enumeração dos gêneros audiovisuais disponíveis no catálogo do CineTrinta.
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

    Genero(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
