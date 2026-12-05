// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

import java.util.Objects;

/**
 * Classe abstrata que reúne os atributos e métodos comuns
 * a filmes, séries e documentários.
 */
public abstract class Midia {

    // Atributos privados para garantir o encapsulamento.
    private String id;
    private String titulo;
    private String sinopse;
    private Genero genero;
    private ClassificacaoIndicativa classificacao;
    private int anoLancamento;
    private String caminhoPoster;
    private String caminhoMidia;
    private double mediaAvaliacoes = 0;
    private int totalVisualizacoes = 0;

    public Midia(String id, String titulo, String sinopse,
            Genero genero, ClassificacaoIndicativa classificacao,
            int ano, String poster, String midia) {

        // Utilizamos os setters para reaproveitar as validações e nao ser redundante.

        setId(id);
        setTitulo(titulo);
        setSinopse(sinopse);
        setGenero(genero);
        setClassificacao(classificacao);
        setAnoLancamento(ano);
        setCaminhoPoster(poster);
        setCaminhoMidia(midia);
    }

    public String getId() {
        return id;
    }

    // O ID não deve ser alterado após botar a mídia em um HashSet,
    // pois equals() e hashCode() dependem dele.
    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID inválido.");
        } else {
            this.id = id.trim();
        }
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título inválido.");
        } else {
            this.titulo = titulo.trim();
        }
    }

    public String getSinopse() {
        return sinopse;
    }

    public void setSinopse(String sinopse) {
        // Se o parâmetro for nulo, armazena uma String vazia.
        this.sinopse = sinopse != null ? sinopse.trim() : "";
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        if (genero == null) {
            throw new IllegalArgumentException("Gênero inválido.");
        } else {
            this.genero = genero;
        }
    }

    public ClassificacaoIndicativa getClassificacao() {
        return classificacao;
    }

    public void setClassificacao(ClassificacaoIndicativa classificacao) {
        if (classificacao == null) {
            throw new IllegalArgumentException("Classificação inválida.");
        } else {
            this.classificacao = classificacao;
        }
    }

    public int getAnoLancamento() {
        return anoLancamento;
    }

    public void setAnoLancamento(int anoLancamento) {
        if (anoLancamento <= 0) {
            throw new IllegalArgumentException("Ano inválido.");
        } else {
            this.anoLancamento = anoLancamento;
        }
    }

    public String getCaminhoMidia() {
        return caminhoMidia;
    }

    public void setCaminhoMidia(String caminhoMidia) {
        // Pode ser vazio, pois séries possuem caminhos nos próprios episódios.
        this.caminhoMidia = caminhoMidia != null ? caminhoMidia.trim() : "";
    }

    public String getCaminhoPoster() {
        return caminhoPoster;
    }

    public void setCaminhoPoster(String caminhoPoster) {
        this.caminhoPoster = caminhoPoster != null ? caminhoPoster.trim() : "";
    }

    public double getMediaAvaliacoes() {
        return mediaAvaliacoes;
    }

    public void setMediaAvaliacoes(double mediaAvaliacoes) {
        // isFinite() impede valores infinitos e NaN.
        if (!Double.isFinite(mediaAvaliacoes) ||
                mediaAvaliacoes < 0 || mediaAvaliacoes > 5) {
            throw new IllegalArgumentException("Média inválida.");
        } else {
            this.mediaAvaliacoes = mediaAvaliacoes;
        }
    }

    public int getTotalVisualizacoes() {
        return totalVisualizacoes;
    }

    public void setTotalVisualizacoes(int totalVisualizacoes) {
        if (totalVisualizacoes < 0) {
            throw new IllegalArgumentException("Total de visualizações inválido.");
        } else {
            this.totalVisualizacoes = totalVisualizacoes;
        }
    }

    public void incrementarVisualizacoes() {
        this.totalVisualizacoes++;
    }

    public abstract int getDuracaoTotalMinutos();

    public abstract String getTipoMidia();

    // Compara mídias pelo ID, ignorando maiúsculas e minúsculas.
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto)
            return true;
        if (!(objeto instanceof Midia outra))
            return false;
        return this.id.equalsIgnoreCase(outra.id);
    }

    // Gera o hash a partir do ID em minúsculas.
    // Objetos iguais pelo equals() devem possuir o mesmo hashCode().
    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }

    // Representação textual da mídia.
    // getTipoMidia() utiliza polimorfismo para retornar o tipo da subclasse.
    @Override
    public String toString() {
        return titulo + " (" + anoLancamento + ") - " + getTipoMidia();
    }

}
