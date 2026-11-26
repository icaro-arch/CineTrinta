// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Subclasse concreta que representa um Documentário ou Curta-Metragem Temático.
 */
public class Documentario extends Midia {

    private String temaAbordado;
    private int duracaoMinutos;

    public Documentario(
        String id,
        String titulo,
        String sinopse,
        Genero genero,
        ClassificacaoIndicativa classificacao,
        int anoLancamento,
        String caminhoPoster,
        String caminhoMidia,
        String temaAbordado,
        int duracaoMinutos
    ) {
        super(id, titulo, sinopse, genero, classificacao, anoLancamento, caminhoPoster, caminhoMidia);
        this.temaAbordado = temaAbordado != null ? temaAbordado.trim() : "";
        this.duracaoMinutos = Math.max(1, duracaoMinutos);
    }

    public String getTemaAbordado() {
        return temaAbordado;
    }

    public void setTemaAbordado(String temaAbordado) {
        this.temaAbordado = temaAbordado != null ? temaAbordado.trim() : "";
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
        return "Documentário";
    }
}
