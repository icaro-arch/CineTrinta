// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RF03 / RN03)
package br.ufc.cinetrinta.engajamento;

/**
 * Representa uma avaliação (nota de 1 a 5 estrelas e resenha textual) feita
 * por um perfil sobre um título do catálogo (RF03).
 */
public class Avaliacao {

    private String idMidia;
    private String nomePerfilAutor;
    private int estrelas;
    private String comentario;

    public Avaliacao(String idMidia, String nomePerfilAutor, int estrelas, String comentario) {
        if (estrelas < 1 || estrelas > 5) {
            throw new IllegalArgumentException("A nota da avaliação deve estar entre 1 e 5 estrelas.");
        }
        this.idMidia = idMidia != null ? idMidia.trim() : "";
        this.nomePerfilAutor = nomePerfilAutor != null ? nomePerfilAutor.trim() : "Anônimo";
        this.estrelas = estrelas;
        this.comentario = comentario != null ? comentario.trim() : "";
    }

    public String getIdMidia() {
        return idMidia;
    }

    public void setIdMidia(String idMidia) {
        if (idMidia != null) {
            this.idMidia = idMidia.trim();
        }
    }

    public String getNomePerfilAutor() {
        return nomePerfilAutor;
    }

    public void setNomePerfilAutor(String nomePerfilAutor) {
        if (nomePerfilAutor != null) {
            this.nomePerfilAutor = nomePerfilAutor.trim();
        }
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
