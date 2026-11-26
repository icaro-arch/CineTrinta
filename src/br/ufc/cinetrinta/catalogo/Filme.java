// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Subclasse concreta que representa um Filme (obra de duração única).
 */
public class Filme extends Midia {

    private String diretor;
    private int duracaoMinutos;

    public Filme(
        String id,
        String titulo,
        String sinopse,
        Genero genero,
        ClassificacaoIndicativa classificacao,
        int anoLancamento,
        String caminhoPoster,
        String caminhoMidia,
        String diretor,
        int duracaoMinutos
    ) {
        super(id, titulo, sinopse, genero, classificacao, anoLancamento, caminhoPoster, caminhoMidia);
        this.diretor = diretor != null ? diretor.trim() : "";
        this.duracaoMinutos = Math.max(1, duracaoMinutos);
    }

    public String getDiretor() {
        return diretor;
    }

    public void setDiretor(String diretor) {
        this.diretor = diretor != null ? diretor.trim() : "";
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = Math.max(1, duracaoMinutos);
    }

    @Override
    public int getDuracaoTotalMinutos() {
        return this.duracaoMinutos;
    }

    @Override
    public String getTipoMidia() {
        return "Filme";
    }
}
