// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Subclasse concreta que representa um filme.
 */
public class Filme extends Midia {

    private String diretor;
    private int duracaoMinutos;

    public Filme(String id, String titulo, String sinopse, Genero genero,
            ClassificacaoIndicativa classificacao, int ano, String poster,
            String midia, String diretor, int duracaoMinutos) {

        // Inicializa os atributos comuns através do construtor de Midia.
        super(id, titulo, sinopse, genero, classificacao, ano, poster, midia);

        // Reaproveita as validações dos setters.
        this.setDiretor(diretor);
        this.setDuracaoMinutos(duracaoMinutos);
    }

    public String getDiretor() {
        return diretor;
    }

    public void setDiretor(String diretor) {
        if (diretor == null || diretor.isBlank()) {
            throw new IllegalArgumentException("Diretor inválido.");
        } else {
            this.diretor = diretor.trim();
        }
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        if (duracaoMinutos <= 0) {
            throw new IllegalArgumentException("Duração inválida.");
        } else {
            this.duracaoMinutos = duracaoMinutos;
        }
    }

    // Implementação dos métodos abstratos definidos em Midia.
    @Override
    public int getDuracaoTotalMinutos() {
        return duracaoMinutos;
    }

    @Override
    public String getTipoMidia() {
        return "Filme";
    }
}
