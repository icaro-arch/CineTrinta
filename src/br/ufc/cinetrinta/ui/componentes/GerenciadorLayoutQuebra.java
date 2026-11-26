// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/**
 * FlowLayout com quebra automática de linha compatível com BoxLayout e JScrollPane.
 */
public class GerenciadorLayoutQuebra extends FlowLayout {

    public GerenciadorLayoutQuebra(int alinhamento, int espacoHorizontal, int espacoVertical) {
        super(alinhamento, espacoHorizontal, espacoVertical);
    }

    @Override
    public Dimension preferredLayoutSize(Container alvo) {
        return calcularDimensao(alvo, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container alvo) {
        Dimension minima = calcularDimensao(alvo, false);
        minima.width -= (getHgap() + 1);
        return minima;
    }

    private Dimension calcularDimensao(Container alvo, boolean preferida) {
        synchronized (alvo.getTreeLock()) {
            int larguraAlvo = alvo.getSize().width;
            if (larguraAlvo == 0) {
                larguraAlvo = Integer.MAX_VALUE;
            }

            int espacoH = getHgap();
            int espacoV = getVgap();
            Insets margens = alvo.getInsets();
            int larguraMaxima = larguraAlvo - (margens.left + margens.right + espacoH * 2);

            Dimension dimensao = new Dimension(0, 0);
            int larguraLinha = 0;
            int alturaLinha = 0;

            int quantidade = alvo.getComponentCount();
            for (int i = 0; i < quantidade; i++) {
                Component componente = alvo.getComponent(i);
                if (componente.isVisible()) {
                    Dimension tam = preferida ? componente.getPreferredSize() : componente.getMinimumSize();
                    if (larguraLinha + tam.width > larguraMaxima && larguraLinha > 0) {
                        dimensao.width = Math.max(dimensao.width, larguraLinha);
                        dimensao.height += alturaLinha + espacoV;
                        larguraLinha = 0;
                        alturaLinha = 0;
                    }
                    if (larguraLinha != 0) {
                        larguraLinha += espacoH;
                    }
                    larguraLinha += tam.width;
                    alturaLinha = Math.max(alturaLinha, tam.height);
                }
            }
            dimensao.width = Math.max(dimensao.width, larguraLinha);
            dimensao.height += alturaLinha;
            dimensao.width += margens.left + margens.right + espacoH * 2;
            dimensao.height += margens.top + margens.bottom + espacoV * 2;
            return dimensao;
        }
    }
}
