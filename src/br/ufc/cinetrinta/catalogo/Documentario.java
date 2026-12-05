// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;


public class Documentario extends Midia {

    private String temaAbordado;
    private int duracaoMinutos;

    public Documentario(String id, String titulo, String sinopse,
            Genero genero, ClassificacaoIndicativa classificacao,
            int anoLancamento, String caminhoPoster, String caminhoMidia,
            String temaAbordado, int duracaoMinutos) {

        // Inicializa os atributos comuns através do construtor de Midia.
        super(id, titulo, sinopse, genero, classificacao,
                anoLancamento, caminhoPoster, caminhoMidia);

        // Reaproveita as validações dos setters.
        this.setTemaAbordado(temaAbordado);
        this.setDuracaoMinutos(duracaoMinutos);
    }

    public String getTemaAbordado() {
        return temaAbordado;
    }

    public void setTemaAbordado(String temaAbordado) {
        if (temaAbordado == null || temaAbordado.isBlank()) {
            throw new IllegalArgumentException("Tema inválido.");
        } else {
            this.temaAbordado = temaAbordado.trim();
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

    // Implementação dos métodos abstratos de Midia.
    @Override
    public int getDuracaoTotalMinutos() {
        return duracaoMinutos;
    }

    @Override
    public String getTipoMidia() {
        return "Documentário";
    }
}
