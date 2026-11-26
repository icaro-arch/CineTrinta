// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.reprodutor;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.function.DoubleConsumer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.ui.componentes.RenderizadorArteProcedural;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;

/**
 * Componentes visuais Java2D do reprodutor: tela de vídeo/ambiente, linha do tempo, botões vetoriais e controle de volume.
 */
final class ComponentesHudReprodutor {

    enum TipoIconeHud {
        VOLTAR, REPRODUZIR, PAUSAR, REINICIAR, RETROCEDER_10, AVANCAR_10, VOLUME, MUDO, EPISODIOS, TELA_CHEIA
    }

    private ComponentesHudReprodutor() {
    }

    static final class TelaCinemaAmbiente extends JPanel {
        private final RenderizadorArteProcedural.Particula[] particulas = RenderizadorArteProcedural.criarParticulas(26);
        private Midia midia;
        private String subtitulo = "";
        private String dicaLocal = "";
        private double fase = 0.0;
        private boolean reproduzindo = true;
        private boolean sombraHudVisivel = true;
        private BufferedImage quadroVideo;

        private String textoAviso = "";
        private float opacidadeAviso = 0.0f;
        private TipoIconeHud iconePulso = null;
        private String textoPulso = "";
        private float opacidadePulso = 0.0f;

        TelaCinemaAmbiente() {
            setLayout(new BorderLayout());
            setBackground(Color.BLACK);
            setOpaque(true);
        }

        void definirContexto(Midia midia, String subtitulo, String dicaLocal, boolean reproduzindo) {
            this.midia = midia;
            this.subtitulo = subtitulo != null ? subtitulo : "";
            this.dicaLocal = dicaLocal != null ? dicaLocal : "";
            this.reproduzindo = reproduzindo;
        }

        void definirSombraHudVisivel(boolean visivel) {
            this.sombraHudVisivel = visivel;
            repaint();
        }

        void definirQuadroVideo(BufferedImage quadro) {
            this.quadroVideo = quadro;
        }

        void exibirAviso(String texto) {
            this.textoAviso = texto != null ? texto : "";
            this.opacidadeAviso = 1.0f;
        }

        void dispararPulso(TipoIconeHud icone, String rotulo) {
            this.iconePulso = icone;
            this.textoPulso = rotulo != null ? rotulo : "";
            this.opacidadePulso = 1.0f;
        }

        void atualizarQuadro(double dtSeg) {
            if (reproduzindo) {
                fase += dtSeg;
                for (RenderizadorArteProcedural.Particula p : particulas) {
                    p.x += p.velocidadeX * (float) dtSeg;
                    p.y += p.velocidadeY * (float) dtSeg;
                    if (p.x < -0.05f) p.x = 1.05f;
                    if (p.x > 1.05f) p.x = -0.05f;
                    if (p.y < -0.05f) p.y = 1.05f;
                    if (p.y > 1.05f) p.y = -0.05f;
                }
            }
            if (opacidadeAviso > 0f) {
                opacidadeAviso = Math.max(0f, opacidadeAviso - (float) (dtSeg * 0.55));
            }
            if (opacidadePulso > 0f) {
                opacidadePulso = Math.max(0f, opacidadePulso - (float) (dtSeg * 1.9));
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            super.paintComponent(graficos);
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int largura = getWidth();
            int altura = getHeight();
            BufferedImage quadro = this.quadroVideo;
            if (quadro != null && quadro.getWidth() > 0 && quadro.getHeight() > 0) {
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, largura, altura);
                double escala = Math.min(largura / (double) quadro.getWidth(), altura / (double) quadro.getHeight());
                int dw = Math.max(1, (int) Math.round(quadro.getWidth() * escala));
                int dh = Math.max(1, (int) Math.round(quadro.getHeight() * escala));
                int dx = (largura - dw) / 2;
                int dy = (altura - dh) / 2;
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(quadro, dx, dy, dw, dh, null);
            } else {
                Color primaria = TemaCineTrinta.obterCorPrimaria(midia);
                Color secundaria = TemaCineTrinta.obterCorSecundaria(midia);

                g2.setPaint(new GradientPaint(0, 0, secundaria.darker(), largura, altura, new Color(8, 8, 12)));
                g2.fillRect(0, 0, largura, altura);

                float cx = largura * (0.5f + 0.14f * (float) Math.cos(fase * 0.45));
                float cy = altura * (0.46f + 0.08f * (float) Math.sin(fase * 0.35));
                g2.setPaint(new RadialGradientPaint(
                    cx, cy, Math.max(260, largura * 0.48f),
                    new float[]{0.0f, 0.55f, 1.0f},
                    new Color[]{
                        new Color(primaria.getRed(), primaria.getGreen(), primaria.getBlue(), 115),
                        new Color(TemaCineTrinta.VERMELHO_MARCA.getRed(), TemaCineTrinta.VERMELHO_MARCA.getGreen(), TemaCineTrinta.VERMELHO_MARCA.getBlue(), 28),
                        new Color(6, 6, 10, 0)
                    }
                ));
                g2.fillRect(0, 0, largura, altura);

                for (int idxOnda = 0; idxOnda < 3; idxOnda++) {
                    Path2D onda = new Path2D.Float();
                    double baseY = altura * (0.52 + idxOnda * 0.11);
                    onda.moveTo(0, altura);
                    for (int px = 0; px <= largura + 28; px += 28) {
                        double py = baseY + Math.sin(px * 0.0045 + fase * (0.75 + idxOnda * 0.25)) * (18 + idxOnda * 7);
                        onda.lineTo(px, py);
                    }
                    onda.lineTo(largura, altura);
                    onda.closePath();
                    g2.setColor(new Color(255, 255, 255, 11 - idxOnda * 3));
                    g2.fill(onda);
                }

                for (RenderizadorArteProcedural.Particula p : particulas) {
                    int pr = Math.round(p.tamanho);
                    g2.setColor(new Color(255, 255, 255, p.opacidade));
                    g2.fillOval(Math.round(p.x * largura) - pr, Math.round(p.y * altura) - pr, pr * 2, pr * 2);
                }

                if (midia != null) {
                    g2.setColor(new Color(255, 255, 255, 28));
                    g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(22, Math.min(46, largura / 22))));
                    FontMetrics fm = g2.getFontMetrics();
                    String titulo = TemaCineTrinta.truncarTexto(midia.getTitulo().toUpperCase(), fm, Math.max(200, largura - 160));
                    g2.drawString(titulo, (largura - fm.stringWidth(titulo)) / 2, altura / 2 - 10);
                    if (!subtitulo.isBlank()) {
                        g2.setColor(new Color(255, 255, 255, 58));
                        g2.setFont(TemaCineTrinta.FONTE_NAVEGACAO_NORMAL);
                        FontMetrics sfm = g2.getFontMetrics();
                        String sub = TemaCineTrinta.truncarTexto(subtitulo, sfm, Math.max(180, largura - 160));
                        g2.drawString(sub, (largura - sfm.stringWidth(sub)) / 2, altura / 2 + 22);
                    }
                    if (!dicaLocal.isBlank()) {
                        g2.setColor(new Color(255, 255, 255, 90));
                        g2.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
                        FontMetrics hfm = g2.getFontMetrics();
                        String dica = TemaCineTrinta.truncarTexto(dicaLocal, hfm, Math.max(200, largura - 120));
                        g2.drawString(dica, (largura - hfm.stringWidth(dica)) / 2, altura / 2 + (subtitulo.isBlank() ? 24 : 48));
                    }
                }
            }

            if (sombraHudVisivel) {
                g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 195), 0, 96, new Color(0, 0, 0, 0)));
                g2.fillRect(0, 0, largura, 96);
                int alturaBase = 142;
                g2.setPaint(new GradientPaint(0, altura - alturaBase, new Color(0, 0, 0, 0), 0, altura, new Color(0, 0, 0, 225)));
                g2.fillRect(0, altura - alturaBase, largura, alturaBase);
            }

            if (opacidadePulso > 0.02f && iconePulso != null) {
                int raio = Math.round(38 + (1.0f - opacidadePulso) * 20);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidadePulso * 0.9f));
                g2.setColor(new Color(14, 14, 20, 210));
                g2.fillOval(largura / 2 - raio, altura / 2 - raio, raio * 2, raio * 2);
                g2.setColor(Color.WHITE);
                desenharGlifoIcone(g2, iconePulso, largura / 2, altura / 2, 20);
                if (!textoPulso.isEmpty()) {
                    g2.setFont(TemaCineTrinta.FONTE_NAVEGACAO_NEGRITO);
                    FontMetrics pfm = g2.getFontMetrics();
                    g2.drawString(textoPulso, (largura - pfm.stringWidth(textoPulso)) / 2, altura / 2 + raio + 22);
                }
                g2.setComposite(AlphaComposite.SrcOver);
            }

            if (opacidadeAviso > 0.02f && !textoAviso.isEmpty()) {
                g2.setFont(TemaCineTrinta.FONTE_AVISO_13);
                FontMetrics tfm = g2.getFontMetrics();
                int larguraAviso = tfm.stringWidth(textoAviso) + 28;
                int avisoX = (largura - larguraAviso) / 2;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, opacidadeAviso)));
                g2.setColor(new Color(22, 22, 30, 225));
                g2.fillRoundRect(avisoX, 74, larguraAviso, 30, 16, 16);
                g2.setColor(TemaCineTrinta.TEXTO_BRANCO);
                g2.drawString(textoAviso, avisoX + 14, 94);
                g2.setComposite(AlphaComposite.SrcOver);
            }
            g2.dispose();
        }
    }

    static final class ControleBarraVolume extends JPanel {
        private final BotaoControleReprodutor botaoSom;
        private final JComponent areaControleDeslizante;
        private float volume = 0.8f;
        private boolean mudo = false;
        private boolean sobrepostoGrupo = false;
        private boolean arrastando = false;
        private float progressoExpansao = 0.0f;

        ControleBarraVolume(Runnable aoAlterarVolume, Runnable aoDespertarHud) {
            setLayout(new BorderLayout(6, 0));
            setOpaque(false);
            setPreferredSize(new Dimension(134, 38));

            botaoSom = new BotaoControleReprodutor(TipoIconeHud.VOLUME, 38, "Silenciar / Ativar Som (M)");
            botaoSom.addActionListener(evento -> {
                alternarMudo();
                if (aoAlterarVolume != null) aoAlterarVolume.run();
                if (aoDespertarHud != null) aoDespertarHud.run();
            });

            areaControleDeslizante = new JComponent() {
                @Override
                protected void paintComponent(Graphics graficos) {
                    if (progressoExpansao <= 0.02f) {
                        return;
                    }
                    Graphics2D g2 = (Graphics2D) graficos.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, progressoExpansao));

                    int trilhaX = 4;
                    int larguraMaxTrilha = Math.max(1, getWidth() - 14);
                    int larguraTrilha = Math.round(larguraMaxTrilha * progressoExpansao);
                    int cy = getHeight() / 2;

                    g2.setColor(new Color(255, 255, 255, 75));
                    g2.fillRoundRect(trilhaX, cy - 2, larguraTrilha, 4, 4, 4);

                    float volumeEfetivo = obterVolumeEfetivo();
                    int larguraPreenchida = Math.round(larguraTrilha * volumeEfetivo);
                    g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                    g2.fillRoundRect(trilhaX, cy - 2, larguraPreenchida, 4, 4, 4);

                    int pinoX = trilhaX + larguraPreenchida;
                    g2.setColor(Color.WHITE);
                    g2.fillOval(pinoX - 6, cy - 6, 12, 12);
                    g2.dispose();
                }
            };
            areaControleDeslizante.setPreferredSize(new Dimension(88, 38));
            areaControleDeslizante.setCursor(new Cursor(Cursor.HAND_CURSOR));

            MouseAdapter observadorGrupo = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    sobrepostoGrupo = true;
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    Point ponto = SwingUtilities.convertPoint(evento.getComponent(), evento.getPoint(), ControleBarraVolume.this);
                    if (!ControleBarraVolume.this.contains(ponto) && !arrastando) {
                        sobrepostoGrupo = false;
                    }
                }
            };
            addMouseListener(observadorGrupo);
            botaoSom.addMouseListener(observadorGrupo);
            areaControleDeslizante.addMouseListener(observadorGrupo);

            MouseAdapter mouseTrilha = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent evento) {
                    if (SwingUtilities.isLeftMouseButton(evento)) {
                        arrastando = true;
                        atualizarPorPosicaoX(evento.getX(), aoAlterarVolume);
                        if (aoDespertarHud != null) aoDespertarHud.run();
                    }
                }

                @Override
                public void mouseDragged(MouseEvent evento) {
                    if (arrastando) {
                        atualizarPorPosicaoX(evento.getX(), aoAlterarVolume);
                        if (aoDespertarHud != null) aoDespertarHud.run();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent evento) {
                    arrastando = false;
                    Point ponto = SwingUtilities.convertPoint(areaControleDeslizante, evento.getPoint(), ControleBarraVolume.this);
                    if (!ControleBarraVolume.this.contains(ponto)) {
                        sobrepostoGrupo = false;
                    }
                }
            };
            areaControleDeslizante.addMouseListener(mouseTrilha);
            areaControleDeslizante.addMouseMotionListener(mouseTrilha);

            add(botaoSom, BorderLayout.WEST);
            add(areaControleDeslizante, BorderLayout.CENTER);
        }

        private void atualizarPorPosicaoX(int posX, Runnable aoAlterarVolume) {
            int trilhaX = 4;
            int larguraMaxTrilha = Math.max(1, areaControleDeslizante.getWidth() - 14);
            volume = Math.max(0.0f, Math.min(1.0f, (posX - trilhaX) / (float) larguraMaxTrilha));
            mudo = volume <= 0.01f;
            botaoSom.definirTipoIcone(mudo ? TipoIconeHud.MUDO : TipoIconeHud.VOLUME);
            areaControleDeslizante.repaint();
            if (aoAlterarVolume != null) {
                aoAlterarVolume.run();
            }
        }

        void alternarMudo() {
            mudo = !mudo;
            botaoSom.definirTipoIcone(mudo ? TipoIconeHud.MUDO : TipoIconeHud.VOLUME);
            areaControleDeslizante.repaint();
        }

        boolean estaMudo() {
            return mudo;
        }

        float obterVolumeEfetivo() {
            return mudo ? 0.0f : volume;
        }

        void atualizarAnimacao() {
            float alvo = (sobrepostoGrupo || arrastando) ? 1.0f : 0.0f;
            float diferenca = alvo - progressoExpansao;
            if (Math.abs(diferenca) > 0.01f) {
                progressoExpansao += diferenca * 0.24f;
                areaControleDeslizante.repaint();
            } else {
                progressoExpansao = alvo;
            }
        }
    }

    static final class BarraLinhaTempo extends JComponent {
        private double progresso = 0.0;
        private double fracaoHover = -1.0;
        private boolean arrastando = false;
        private int duracaoTotalSeg = 60;
        private final DoubleConsumer aoBuscarFracao;

        BarraLinhaTempo(DoubleConsumer aoBuscarFracao) {
            this.aoBuscarFracao = aoBuscarFracao;
            setPreferredSize(new Dimension(200, 26));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setOpaque(false);

            MouseAdapter adaptador = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent evento) {
                    fracaoHover = fracaoEmX(evento.getX());
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    if (!arrastando) {
                        fracaoHover = -1.0;
                        repaint();
                    }
                }

                @Override
                public void mousePressed(MouseEvent evento) {
                    arrastando = true;
                    buscarEmX(evento.getX());
                }

                @Override
                public void mouseDragged(MouseEvent evento) {
                    if (arrastando) {
                        buscarEmX(evento.getX());
                    }
                }

                @Override
                public void mouseReleased(MouseEvent evento) {
                    if (arrastando) {
                        arrastando = false;
                        buscarEmX(evento.getX());
                        if (!contains(evento.getPoint())) {
                            fracaoHover = -1.0;
                        }
                        repaint();
                    }
                }
            };
            addMouseListener(adaptador);
            addMouseMotionListener(adaptador);
        }

        void definirEstado(double fracaoProgresso, int totalSegundos) {
            if (!arrastando) {
                this.progresso = Math.max(0.0, Math.min(1.0, fracaoProgresso));
            }
            this.duracaoTotalSeg = Math.max(1, totalSegundos);
            repaint();
        }

        private double fracaoEmX(int posX) {
            int espacamento = 10;
            int larguraTrilha = Math.max(1, getWidth() - espacamento * 2);
            return Math.max(0.0, Math.min(1.0, (posX - espacamento) / (double) larguraTrilha));
        }

        private void buscarEmX(int posX) {
            double fracao = fracaoEmX(posX);
            this.progresso = fracao;
            this.fracaoHover = fracao;
            if (aoBuscarFracao != null) {
                aoBuscarFracao.accept(fracao);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int espacamento = 10;
            int larguraTrilha = Math.max(1, getWidth() - espacamento * 2);
            boolean ativa = fracaoHover >= 0.0 || arrastando;
            int alturaTrilha = ativa ? 7 : 4;
            int trilhaY = (getHeight() - alturaTrilha) / 2;

            g2.setColor(new Color(255, 255, 255, 58));
            g2.fillRoundRect(espacamento, trilhaY, larguraTrilha, alturaTrilha, alturaTrilha, alturaTrilha);

            if (fracaoHover >= 0.0) {
                int larguraPrevia = (int) Math.round(larguraTrilha * fracaoHover);
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fillRoundRect(espacamento, trilhaY, larguraPrevia, alturaTrilha, alturaTrilha, alturaTrilha);
            }

            int larguraPreenchida = (int) Math.round(larguraTrilha * progresso);
            g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
            g2.fillRoundRect(espacamento, trilhaY, larguraPreenchida, alturaTrilha, alturaTrilha, alturaTrilha);

            if (ativa || progresso > 0.0) {
                int pinoX = espacamento + larguraPreenchida;
                int pinoY = getHeight() / 2;
                int raioPino = ativa ? 8 : 5;
                if (ativa) {
                    g2.setColor(new Color(229, 9, 20, 90));
                    g2.fillOval(pinoX - raioPino - 4, pinoY - raioPino - 4, (raioPino + 4) * 2, (raioPino + 4) * 2);
                }
                g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                g2.fillOval(pinoX - raioPino, pinoY - raioPino, raioPino * 2, raioPino * 2);
            }

            if (fracaoHover >= 0.0) {
                int seg = (int) Math.round(fracaoHover * duracaoTotalSeg);
                String rotulo = TemaCineTrinta.formatarRelogio(seg);
                g2.setFont(TemaCineTrinta.FONTE_PREVIA_TEMPO);
                FontMetrics fm = g2.getFontMetrics();
                int larguraBalao = fm.stringWidth(rotulo) + 12;
                int balaoX = Math.max(espacamento, Math.min(getWidth() - espacamento - larguraBalao, espacamento + (int) Math.round(larguraTrilha * fracaoHover) - larguraBalao / 2));
                g2.setColor(new Color(14, 14, 18, 220));
                g2.fillRoundRect(balaoX, 0, larguraBalao, 16, 6, 6);
                g2.setColor(Color.WHITE);
                g2.drawString(rotulo, balaoX + 6, 12);
            }
            g2.dispose();
        }
    }

    static final class BotaoControleReprodutor extends JButton {
        private TipoIconeHud tipo;
        private final int tamanho;

        BotaoControleReprodutor(TipoIconeHud tipo, int tamanho, String dica) {
            this.tipo = tipo;
            this.tamanho = tamanho;
            setToolTipText(dica);
            Dimension dim = new Dimension(tamanho, tamanho);
            setPreferredSize(dim);
            setMinimumSize(dim);
            setMaximumSize(dim);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        void definirTipoIcone(TipoIconeHud tipo) {
            this.tipo = tipo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean sobreposto = getModel().isRollover();
            g2.setColor(sobreposto ? new Color(255, 255, 255, 36) : new Color(20, 20, 28, 120));
            g2.fillOval(2, 2, tamanho - 4, tamanho - 4);
            if (sobreposto) {
                g2.setColor(new Color(255, 255, 255, 90));
                g2.setStroke(TemaCineTrinta.TRACO_1);
                g2.drawOval(2, 2, tamanho - 4, tamanho - 4);
            }
            g2.setColor(Color.WHITE);
            desenharGlifoIcone(g2, tipo, tamanho / 2, tamanho / 2, Math.round(tamanho * 0.30f));
            g2.dispose();
        }
    }

    static void desenharGlifoIcone(Graphics2D g2, TipoIconeHud tipo, int cx, int cy, int raio) {
        g2.setStroke(TemaCineTrinta.TRACO_2_2_ARREDONDADO);
        switch (tipo) {
            case VOLTAR -> {
                g2.drawLine(cx + raio / 2, cy, cx - raio / 2, cy);
                g2.drawLine(cx - raio / 2, cy, cx, cy - raio / 2);
                g2.drawLine(cx - raio / 2, cy, cx, cy + raio / 2);
            }
            case REPRODUZIR -> {
                int[] px = {cx - raio / 2 + 1, cx - raio / 2 + 1, cx + raio / 2 + 2};
                int[] py = {cy - raio + 2, cy + raio - 2, cy};
                g2.fillPolygon(px, py, 3);
            }
            case PAUSAR -> {
                int larguraBarra = Math.max(3, raio / 3);
                g2.fillRoundRect(cx - larguraBarra - 2, cy - raio + 2, larguraBarra, raio * 2 - 4, 2, 2);
                g2.fillRoundRect(cx + 2, cy - raio + 2, larguraBarra, raio * 2 - 4, 2, 2);
            }
            case REINICIAR -> {
                g2.draw(new Arc2D.Double(cx - raio + 1, cy - raio + 1, (raio - 1) * 2, (raio - 1) * 2, 35, 275, Arc2D.OPEN));
                int[] ax = {cx + raio - 2, cx + raio + 3, cx + raio - 5};
                int[] ay = {cy - raio + 4, cy - 2, cy - 1};
                g2.fillPolygon(ax, ay, 3);
            }
            case RETROCEDER_10, AVANCAR_10 -> {
                boolean avancar = tipo == TipoIconeHud.AVANCAR_10;
                int inicio = avancar ? 150 : 30;
                int arco = avancar ? -270 : 270;
                g2.draw(new Arc2D.Double(cx - raio + 1, cy - raio + 1, (raio - 1) * 2, (raio - 1) * 2, inicio, arco, Arc2D.OPEN));
                g2.setFont(TemaCineTrinta.FONTE_SELO_9);
                FontMetrics fm = g2.getFontMetrics();
                String texto = avancar ? "+10" : "-10";
                g2.drawString(texto, cx - fm.stringWidth(texto) / 2, cy + 3);
            }
            case VOLUME, MUDO -> {
                int[] sx = {cx - raio + 2, cx - 2, cx + 2, cx + 2, cx - 2, cx - raio + 2};
                int[] sy = {cy - 3, cy - 3, cy - 7, cy + 7, cy + 3, cy + 3};
                g2.fillPolygon(sx, sy, 6);
                if (tipo == TipoIconeHud.MUDO) {
                    g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                    g2.drawLine(cx + 4, cy - 4, cx + raio, cy + 4);
                    g2.drawLine(cx + raio, cy - 4, cx + 4, cy + 4);
                } else {
                    g2.draw(new Arc2D.Double(cx, cy - 6, 8, 12, -55, 110, Arc2D.OPEN));
                }
            }
            case EPISODIOS -> {
                for (int i = -1; i <= 1; i++) {
                    g2.drawLine(cx - raio + 2, cy + i * 5, cx + raio - 2, cy + i * 5);
                }
            }
            case TELA_CHEIA -> {
                int dist = raio - 2;
                g2.drawLine(cx - dist, cy - dist, cx - dist + 4, cy - dist);
                g2.drawLine(cx - dist, cy - dist, cx - dist, cy - dist + 4);
                g2.drawLine(cx + dist, cy - dist, cx + dist - 4, cy - dist);
                g2.drawLine(cx + dist, cy - dist, cx + dist, cy - dist + 4);
                g2.drawLine(cx - dist, cy + dist, cx - dist + 4, cy + dist);
                g2.drawLine(cx - dist, cy + dist, cx - dist, cy + dist - 4);
                g2.drawLine(cx + dist, cy + dist, cx + dist - 4, cy + dist);
                g2.drawLine(cx + dist, cy + dist, cx + dist, cy + dist - 4);
            }
        }
    }
}
