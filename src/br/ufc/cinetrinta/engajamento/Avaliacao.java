// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RF03 / RN03)
package br.ufc.cinetrinta.engajamento;

/**
 * Avaliação = nota de 1 a 5 estrelas + cometario feito
 * por um perfil sobre um título do catálogo (RF03).
 */
public class Avaliacao {

    private String idMidia;
    private String nomePerfilAutor;
    private int estrelas;
    private String comentario;

    public Avaliacao(String idMidia, String nomePerfilAutor, int estrelas, String comentario) {
        setEstrelas(estrelas);
        setIdMidia(idMidia);
        setNomePerfilAutor(nomePerfilAutor);
        setComentario(comentario);
    }

    //Para os sets utiliza-se o .trim pra limpar possiveis espaços no começo e no final das Strings
    public String getIdMidia() {
        return idMidia;
    }

    //Como o idMidia é uma expressão fechada ele tambem não deve ser vazio

    public void setIdMidia(String idMidia) {

        String idLimpo = (idMidia != null) ? idMidia.trim() : "";
        if (idLimpo.isEmpty()) {
            throw new IllegalArgumentException("O ID da mídia não pode ser nulo ou vazio.");
        }

        this.idMidia = idLimpo;
    }

    public String getNomePerfilAutor() {
        return nomePerfilAutor;
    }

    public void setNomePerfilAutor(String nomePerfilAutor) {
        String nomeLimpo = (nomePerfilAutor != null) ? nomePerfilAutor.trim() : "";
        if (nomeLimpo.isEmpty()) {
            throw new IllegalArgumentException("O nome do perfil autor não pode ser nulo ou vazio.");
        }
        this.nomePerfilAutor = nomeLimpo;
    }

    public int getEstrelas() {
        return estrelas;
    }

    public void setEstrelas(int estrelas) {
        if (estrelas < 1 || estrelas > 5) {
            throw new IllegalArgumentException("A nota da avaliação deve estar entre 1 e 5 estrelas.");
        }
        this.estrelas = estrelas;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario != null ? comentario.trim() : "";
    }

    @Override
    public String toString() {
        return nomePerfilAutor + " (" + estrelas + "/5): " + comentario;
    }
}
