// Responsável pelo código e apresentação: Samuel Lucas Oliveira Santos (RF04)
package br.ufc.cinetrinta.persistencia;

import java.util.ArrayList;
import java.util.List;

import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.engajamento.Avaliacao;
import br.ufc.cinetrinta.usuarios.ContaAssinante;

/**
 * Objeto de Transferência de Dados (DTO) que agrupa todas as coleções do sistema
 * (Catálogo, Contas/Perfis e Avaliações) para facilitar o salvamento e leitura em arquivo.
 */
public class DadosSistemaDTO {

    private List<Midia> catalogo;
    private List<ContaAssinante> contas;
    private List<Avaliacao> avaliacoes;

    public DadosSistemaDTO() {
        this.catalogo = new ArrayList<>();
        this.contas = new ArrayList<>();
        this.avaliacoes = new ArrayList<>();
    }

    public DadosSistemaDTO(List<Midia> catalogo, List<ContaAssinante> contas,
            List<Avaliacao> avaliacoes) {
        this.catalogo = catalogo != null ? new ArrayList<>(catalogo) : new ArrayList<>();
        this.contas = contas != null ? new ArrayList<>(contas) : new ArrayList<>();
        this.avaliacoes = avaliacoes != null ? new ArrayList<>(avaliacoes) : new ArrayList<>();
    }

    public List<Midia> getCatalogo() {
        return catalogo;
    }

    public void setCatalogo(List<Midia> catalogo) {
        this.catalogo = catalogo != null ? new ArrayList<>(catalogo) : new ArrayList<>();
    }

    public List<ContaAssinante> getContas() {
        return contas;
    }

    public void setContas(List<ContaAssinante> contas) {
        this.contas = contas != null ? new ArrayList<>(contas) : new ArrayList<>();
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public void setAvaliacoes(List<Avaliacao> avaliacoes) {
        this.avaliacoes = avaliacoes != null ? new ArrayList<>(avaliacoes) : new ArrayList<>();
    }
}
