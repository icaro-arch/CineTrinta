// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;

/**
 * Tela de abertura animada com a marca CINETRINTA que transita automaticamente para o acesso.
 */
public class PainelAbertura extends JPanel {

    private final Runnable aoConcluir;
    private final Timer temporizadorAbertura;
    private float progresso = 0.0f;
    private boolean finalizado = false;

    public PainelAbertura(Runnable aoConcluir) {
        this.aoConcluir = aoConcluir;
        setLayout(new BorderLayout());
        setBackground(new Color(8, 8, 10));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        this.temporizadorAbertura = new Timer(16, evento -> {
            progresso += 0.0072f;
            if (progresso >= 1.0f) {
                progresso = 1.0f;
                concluirAbertura();
            } else {
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                concluirAbertura();
            }
        });

        registerKeyboardAction(
            evento -> {
                if (isShowing()) {
                    concluirAbertura();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        registerKeyboardAction(
            evento -> {
                if (isShowing()) {
                    concluirAbertura();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        temporizadorAbertura.start();
    }

    public void pararAnimacao() {
        temporizadorAbertura.stop();
    }

    private void concluirAbertura() {
        if (finalizado) {
            return;
        }
        finalizado = true;
        temporizadorAbertura.stop();
        if (aoConcluir != null) {
            aoConcluir.run();
        }
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g2 = (Graphics2D) graficos.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int largura = getWidth();
        int altura = getHeight();
        int cx = largura / 2;
        int cy = altura / 2;

        g2.setColor(new Color(8, 8, 11));
        g2.fillRect(0, 0, largura, altura);

        float opacidadeMestra = 1.0f;
        if (progresso < 0.12f) {
            opacidadeMestra = progresso / 0.12f;
        } else if (progresso > 0.86f) {
            opacidadeMestra = Math.max(0.0f, (1.0f - progresso) / 0.14f);
        }

        float raioBrilho = Math.max(120, largura * (0.25f + progresso * 0.45f));
        RadialGradientPaint gradienteRadial = new RadialGradientPaint(
            cx,
            cy,
            raioBrilho,
            new float[]{0.0f, 0.45f, 1.0f},
            new Color[]{
                new Color(229, 9, 20, Math.round(115 * opacidadeMestra)),
                new Color(140, 12, 24, Math.round(45 * opacidadeMestra)),
                new Color(8, 8, 11, 0)
            }
        );
        g2.setPaint(gradienteRadial);
        g2.fillRect(0, 0, largura, altura);

        float deslocamentoFeixe = -0.35f + progresso * 1.7f;
        int feixeX = Math.round(largura * deslocamentoFeixe);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f * opacidadeMestra));
        Path2D feixe = new Path2D.Float();
        feixe.moveTo(feixeX - 120, 0);
        feixe.lineTo(feixeX + 60, 0);
        feixe.lineTo(feixeX - 140, altura);
        feixe.lineTo(feixeX - 320, altura);
        feixe.closePath();
        g2.setPaint(new GradientPaint(0, 0, TemaCineTrinta.VERMELHO_BRILHO, 0, altura, new Color(255, 255, 255, 90)));
        g2.fill(feixe);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidadeMestra));
        float suavizacao = 1.0f - (float) Math.pow(1.0f - Math.min(1.0f, progresso / 0.72f), 3);
        double escala = 0.84 + 0.18 * suavizacao;

        g2.translate(cx, cy - 10);
        g2.scale(escala, escala);

        g2.setFont(TemaCineTrinta.FONTE_ABERTURA_66);
        FontMetrics metrica = g2.getFontMetrics();
        String marca = "CINETRINTA";
        int larguraTexto = metrica.stringWidth(marca);

        g2.setColor(new Color(229, 9, 20, 70));
        g2.drawString(marca, -larguraTexto / 2 + 2, 16);

        LinearGradientPaint gradienteMarca = new LinearGradientPaint(
            -larguraTexto / 2f,
            -35,
            larguraTexto / 2f,
            25,
            new float[]{0.0f, 0.55f, 1.0f},
            new Color[]{TemaCineTrinta.VERMELHO_BRILHO, TemaCineTrinta.VERMELHO_MARCA, new Color(255, 195, 200)}
        );
        g2.setPaint(gradienteMarca);
        g2.drawString(marca, -larguraTexto / 2, 14);

        int larguraBarra = Math.round(larguraTexto * suavizacao);
        g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
        g2.fillRoundRect(-larguraBarra / 2, 32, larguraBarra, 4, 4, 4);

        g2.dispose();
    }
}
