// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/**
 * Grade responsiva que alterna automaticamente o número de colunas conforme a largura disponível.
 */
public class GerenciadorGradeResponsiva implements LayoutManager {
    private final int colunasLargas;
    private final int colunasEstreitas;
    private final int larguraQuebra;
    private final int espacoHorizontal;
    private final int espacoVertical;
    private final double proporcaoPrimeiraColuna;

    public GerenciadorGradeResponsiva(
        int colunasLargas,
        int colunasEstreitas,
        int larguraQuebra,
        int espacoHorizontal,
        int espacoVertical,
        double proporcaoPrimeiraColuna
    ) {
        this.colunasLargas = Math.max(1, colunasLargas);
        this.colunasEstreitas = Math.max(1, colunasEstreitas);
        this.larguraQuebra = larguraQuebra;
        this.espacoHorizontal = espacoHorizontal;
        this.espacoVertical = espacoVertical;
        this.proporcaoPrimeiraColuna = proporcaoPrimeiraColuna;
    }

    private int resolverColunas(Container conteiner) {
        int largura = conteiner.getWidth();
        if (largura <= 0 || SwingUtilities.getAncestorOfClass(JViewport.class, conteiner) != null) {
            Container areaVisivel = SwingUtilities.getAncestorOfClass(JViewport.class, conteiner);
            if (areaVisivel != null && areaVisivel.getWidth() > 0) {
                largura = areaVisivel.getWidth();
            }
        }
        return (largura > 0 && largura < larguraQuebra) ? colunasEstreitas : colunasLargas;
    }

    @Override
    public void addLayoutComponent(String nome, Component componente) {
    }

    @Override
    public void removeLayoutComponent(Component componente) {
    }

    @Override
    public Dimension preferredLayoutSize(Container conteiner) {
        return calcularTamanho(conteiner, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container conteiner) {
        return calcularTamanho(conteiner, false);
    }

    private Dimension calcularTamanho(Container conteiner, boolean preferido) {
        synchronized (conteiner.getTreeLock()) {
            Insets margens = conteiner.getInsets();
            int quantidade = conteiner.getComponentCount();
            if (quantidade == 0) {
                return new Dimension(margens.left + margens.right, margens.top + margens.bottom);
            }
            int colunas = resolverColunas(conteiner);
            int linhas = (quantidade + colunas - 1) / colunas;
            int larguraMaxColuna = 0;
            int alturaTotal = 0;
            for (int linha = 0; linha < linhas; linha++) {
                int alturaLinha = 0;
                for (int coluna = 0; coluna < colunas; coluna++) {
                    int indice = linha * colunas + coluna;
                    if (indice >= quantidade) {
                        break;
                    }
                    Component componente = conteiner.getComponent(indice);
                    Dimension dim = preferido ? componente.getPreferredSize() : componente.getMinimumSize();
                    larguraMaxColuna = Math.max(larguraMaxColuna, dim.width);
                    alturaLinha = Math.max(alturaLinha, dim.height);
                }
                alturaTotal += alturaLinha;
            }
            int largura = margens.left + margens.right + colunas * larguraMaxColuna + Math.max(0, colunas - 1) * espacoHorizontal;
            int altura = margens.top + margens.bottom + alturaTotal + Math.max(0, linhas - 1) * espacoVertical;
            return new Dimension(largura, altura);
        }
    }

    @Override
    public void layoutContainer(Container conteiner) {
        synchronized (conteiner.getTreeLock()) {
            Insets margens = conteiner.getInsets();
            int quantidade = conteiner.getComponentCount();
            if (quantidade == 0) {
                return;
            }
            int colunas = resolverColunas(conteiner);
            int linhas = (quantidade + colunas - 1) / colunas;
            int larguraDisponivel = Math.max(0, conteiner.getWidth() - margens.left - margens.right - Math.max(0, colunas - 1) * espacoHorizontal);
            int alturaDisponivel = Math.max(0, conteiner.getHeight() - margens.top - margens.bottom - Math.max(0, linhas - 1) * espacoVertical);

            int[] largurasColunas = new int[colunas];
            if (colunas == 2 && proporcaoPrimeiraColuna > 0 && proporcaoPrimeiraColuna < 1) {
                largurasColunas[0] = (int) Math.round(larguraDisponivel * proporcaoPrimeiraColuna);
                largurasColunas[1] = Math.max(0, larguraDisponivel - largurasColunas[0]);
            } else {
                int larguraBase = larguraDisponivel / colunas;
                int resto = larguraDisponivel % colunas;
                for (int c = 0; c < colunas; c++) {
                    largurasColunas[c] = larguraBase + (c < resto ? 1 : 0);
                }
            }

            int[] alturasLinhas = new int[linhas];
            int somaAlturasPreferidas = 0;
            for (int linha = 0; linha < linhas; linha++) {
                int alturaLinha = 0;
                for (int coluna = 0; coluna < colunas; coluna++) {
                    int indice = linha * colunas + coluna;
                    if (indice >= quantidade) {
                        break;
                    }
                    alturaLinha = Math.max(alturaLinha, conteiner.getComponent(indice).getPreferredSize().height);
                }
                alturasLinhas[linha] = alturaLinha;
                somaAlturasPreferidas += alturaLinha;
            }
            if (linhas == 1 && alturaDisponivel > 0) {
                alturasLinhas[0] = alturaDisponivel;
            } else if (alturaDisponivel > somaAlturasPreferidas && linhas > 0) {
                alturasLinhas[linhas - 1] += (alturaDisponivel - somaAlturasPreferidas);
            }

            int y = margens.top;
            for (int linha = 0; linha < linhas; linha++) {
                int x = margens.left;
                int alturaLinha = alturasLinhas[linha];
                for (int coluna = 0; coluna < colunas; coluna++) {
                    int indice = linha * colunas + coluna;
                    if (indice < quantidade) {
                        conteiner.getComponent(indice).setBounds(x, y, largurasColunas[coluna], alturaLinha);
                    }
                    x += largurasColunas[coluna] + espacoHorizontal;
                }
                y += alturaLinha + espacoVertical;
            }
        }
    }
}
