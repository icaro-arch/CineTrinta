// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;

/**
 * Botão customizado com cantos arredondados e ícone vetorial Java2D.
 */
public class BotaoEstilizado extends JButton {

    public enum TipoIcone {
        NENHUM, REPRODUZIR, ADICIONAR, CONFIRMADO, INFORMACAO
    }

    private Color corFundoBase;
    private final Color corTexto;
    private TipoIcone tipoIcone;

    public BotaoEstilizado(String texto, Color corFundo, Color corTexto, TipoIcone tipoIcone) {
        super(texto);
        this.corFundoBase = corFundo;
        this.corTexto = corTexto;
        this.tipoIcone = tipoIcone != null ? tipoIcone : TipoIcone.NENHUM;
        setForeground(corTexto);
        setFont(TemaCineTrinta.FONTE_NAVEGACAO_NEGRITO);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        atualizarEspacamento();
    }

    public void definirCorFundoBase(Color corFundoBase) {
        this.corFundoBase = corFundoBase;
        repaint();
    }

    public void definirTipoIcone(TipoIcone tipoIcone) {
        this.tipoIcone = tipoIcone != null ? tipoIcone : TipoIcone.NENHUM;
        atualizarEspacamento();
        repaint();
    }

    private void atualizarEspacamento() {
        int esquerda = (tipoIcone == TipoIcone.NENHUM) ? 20 : 34;
        setBorder(new EmptyBorder(10, esquerda, 10, 20));
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g2 = (Graphics2D) graficos.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color preenchimento = corFundoBase;
        if (getModel().isRollover() && isEnabled()) {
            preenchimento = corFundoBase.equals(Color.WHITE) ? new Color(228, 228, 234) : corFundoBase.brighter();
        }
        g2.setColor(preenchimento);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

        if (tipoIcone != TipoIcone.NENHUM) {
            g2.setColor(corTexto);
            int ix = 14;
            int cy = getHeight() / 2;
            g2.setStroke(TemaCineTrinta.TRACO_2_ARREDONDADO);
            switch (tipoIcone) {
                case REPRODUZIR: {
                    int[] px = {ix, ix, ix + 10};
                    int[] py = {cy - 6, cy + 6, cy};
                    g2.fillPolygon(px, py, 3);
                    break;
                }
                case ADICIONAR:
                    g2.drawLine(ix, cy, ix + 10, cy);
                    g2.drawLine(ix + 5, cy - 5, ix + 5, cy + 5);
                    break;
                case CONFIRMADO:
                    g2.drawLine(ix, cy, ix + 4, cy + 4);
                    g2.drawLine(ix + 4, cy + 4, ix + 11, cy - 4);
                    break;
                case INFORMACAO:
                    g2.setStroke(TemaCineTrinta.TRACO_1_5);
                    g2.drawOval(ix - 1, cy - 7, 14, 14);
                    g2.fillOval(ix + 5, cy - 4, 2, 2);
                    g2.fillRect(ix + 5, cy - 1, 2, 5);
                    break;
                default:
                    break;
            }
        }

        g2.dispose();
        super.paintComponent(graficos);
    }
}
