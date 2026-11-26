// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.tema;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Tokens visuais, paleta, fontes e utilitários Java2D consolidados do CineTrinta.
 */
public final class TemaCineTrinta {

    public static final Color FUNDO_ESCURO = new Color(16, 16, 20);
    public static final Color FUNDO_SUPERFICIE = new Color(26, 26, 32);
    public static final Color FUNDO_ELEVADO = new Color(34, 34, 42);
    public static final Color FUNDO_NAVEGACAO = new Color(11, 11, 14);
    public static final Color VERMELHO_MARCA = new Color(229, 9, 20);
    public static final Color VERMELHO_BRILHO = new Color(255, 45, 58);
    public static final Color VERDE_DESTAQUE = new Color(70, 211, 105);
    public static final Color CIANO_INFANTIL = new Color(34, 184, 207);
    public static final Color DOURADO_ESTRELA = new Color(250, 204, 21);
    public static final Color TEXTO_BRANCO = new Color(245, 246, 250);
    public static final Color TEXTO_CINZA = new Color(172, 175, 184);
    public static final Color TEXTO_SUAVE = new Color(122, 125, 136);

    public static final Font FONTE_MARCA_30 = new Font("SansSerif", Font.BOLD, 30);
    public static final Font FONTE_ABERTURA_66 = new Font("SansSerif", Font.BOLD, 66);
    public static final Font FONTE_NAVEGACAO_NORMAL = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONTE_NAVEGACAO_NEGRITO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONTE_CARTAO_TITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONTE_CARTAO_SUBTITULO = new Font("SansSerif", Font.BOLD, 11);
    public static final Font FONTE_CARTAO_META = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONTE_CARTAO_IDADE = new Font("SansSerif", Font.BOLD, 10);
    public static final Font FONTE_SELO_9 = new Font("SansSerif", Font.BOLD, 9);
    public static final Font FONTE_PERFIL_NORMAL = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font FONTE_PERFIL_NEGRITO = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONTE_TOP10_NORMAL = new Font("SansSerif", Font.BOLD, 196);
    public static final Font FONTE_TOP10_DEZ = new Font("SansSerif", Font.BOLD, 156);
    public static final Font FONTE_AVISO_13 = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONTE_PREVIA_TEMPO = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONTE_TEMPO_12 = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONTE_MENU_NEGRITO = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONTE_MENU_NORMAL = new Font("SansSerif", Font.PLAIN, 12);

    public static final BasicStroke TRACO_1 = new BasicStroke(1.0f);
    public static final BasicStroke TRACO_1_2 = new BasicStroke(1.2f);
    public static final BasicStroke TRACO_1_5 = new BasicStroke(1.5f);
    public static final BasicStroke TRACO_1_8 = new BasicStroke(1.8f);
    public static final BasicStroke TRACO_2_ARREDONDADO = new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    public static final BasicStroke TRACO_2_2_ARREDONDADO = new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    public static final BasicStroke TRACO_2_5 = new BasicStroke(2.5f);
    public static final BasicStroke TRACO_3_2_ARREDONDADO = new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

    private static final Color FUNDO_CAMPO = new Color(14, 14, 19);
    private static final Color BORDA_CAMPO = new Color(56, 58, 72);

    private static final Color[][] PARES_PALETA = {
        {new Color(175, 24, 38), new Color(28, 12, 22)},
        {new Color(24, 86, 170), new Color(10, 22, 52)},
        {new Color(142, 34, 148), new Color(32, 10, 44)},
        {new Color(205, 92, 18), new Color(48, 20, 8)},
        {new Color(22, 132, 92), new Color(10, 36, 26)},
        {new Color(156, 118, 24), new Color(38, 28, 10)},
        {new Color(215, 28, 104), new Color(36, 10, 26)},
        {new Color(38, 52, 78), new Color(10, 12, 20)},
        {new Color(26, 138, 138), new Color(10, 34, 42)},
        {new Color(126, 62, 158), new Color(30, 15, 42)}
    };

    private static final Color[][] PALETAS_PERFIL = {
        {new Color(229, 9, 20), new Color(138, 12, 24)},
        {new Color(24, 120, 215), new Color(14, 58, 125)},
        {new Color(138, 56, 210), new Color(64, 22, 115)},
        {new Color(26, 165, 130), new Color(12, 78, 66)},
        {new Color(225, 130, 25), new Color(120, 56, 10)}
    };

    private TemaCineTrinta() {
    }

    /**
     * Painel rolável que acompanha automaticamente a largura da área visível.
     */
    public static class PainelRolavel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle retanguloVisivel, int orientacao, int direcao) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle retanguloVisivel, int orientacao, int direcao) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public static void pintarFundoRadial(Graphics graficos, int largura, int altura) {
        Graphics2D g2 = (Graphics2D) graficos.create();
        g2.setColor(FUNDO_ESCURO);
        g2.fillRect(0, 0, largura, altura);
        RadialGradientPaint gradienteRadial = new RadialGradientPaint(
            largura * 0.5f, altura * 0.25f, Math.max(240, largura * 0.65f),
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(185, 15, 25, 42), new Color(16, 16, 20, 0)}
        );
        g2.setPaint(gradienteRadial);
        g2.fillRect(0, 0, largura, altura);
        g2.dispose();
    }

    public static <T extends JTextField> T estilizarCampoTexto(T campo) {
        campo.setBackground(FUNDO_CAMPO);
        campo.setForeground(TEXTO_BRANCO);
        campo.setCaretColor(TEXTO_BRANCO);
        campo.setFont(FONTE_NAVEGACAO_NORMAL);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(58, 60, 74), 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        return campo;
    }

    public static JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setBackground(FUNDO_CAMPO);
        campo.setForeground(TEXTO_BRANCO);
        campo.setCaretColor(TEXTO_BRANCO);
        campo.setFont(FONTE_MENU_NORMAL);
        campo.setBorder(criarBordaArredondada(BORDA_CAMPO, 8, 6, 10));
        return campo;
    }

    public static JTextArea criarAreaTexto() {
        JTextArea area = new JTextArea(3, 18);
        area.setBackground(FUNDO_CAMPO);
        area.setForeground(TEXTO_BRANCO);
        area.setCaretColor(TEXTO_BRANCO);
        area.setFont(FONTE_MENU_NORMAL);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(4, 6, 4, 6));
        return area;
    }

    public static void configurarRolagemVertical(JScrollPane rolagem, Color fundoViewport, int incrementoUnidade) {
        rolagem.setBorder(null);
        rolagem.setViewportBorder(null);
        rolagem.setOpaque(false);
        if (fundoViewport != null) {
            rolagem.getViewport().setBackground(fundoViewport);
        } else {
            rolagem.getViewport().setOpaque(false);
        }
        rolagem.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        if (incrementoUnidade > 0) {
            rolagem.getVerticalScrollBar().setUnitIncrement(incrementoUnidade);
        }
        estilizarBarraRolagem(rolagem.getVerticalScrollBar());
    }

    public static JPanel criarCartaoSuperficie(String titulo) {
        JPanel cartao = criarCaixaArredondada(new Color(22, 23, 30), new Color(50, 52, 64), 16);
        cartao.setLayout(new BorderLayout(0, 12));
        cartao.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        rotuloTitulo.setForeground(TEXTO_BRANCO);
        cartao.add(rotuloTitulo, BorderLayout.NORTH);
        return cartao;
    }

    public static JPanel criarCaixaArredondada(Color corFundo, Color corBorda, int raio) {
        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(corFundo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
                g2.setColor(corBorda);
                g2.setStroke(TRACO_1);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
                g2.dispose();
            }
        };
        painel.setOpaque(false);
        return painel;
    }

    public static JPanel envolverCampoComRotulo(String textoRotulo, JComponent componente) {
        return envolverCampoComRotulo(criarRotuloFormulario(textoRotulo), componente);
    }

    public static JPanel envolverCampoComRotulo(JLabel rotulo, JComponent componente) {
        JPanel painel = new JPanel(new BorderLayout(0, 3));
        painel.setOpaque(false);
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(componente, BorderLayout.CENTER);
        return painel;
    }

    public static JLabel criarRotuloFormulario(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(FONTE_CARTAO_SUBTITULO);
        rotulo.setForeground(TEXTO_CINZA);
        return rotulo;
    }

    public static void estilizarBarraRolagem(JScrollBar barra) {
        if (barra == null) {
            return;
        }
        barra.setPreferredSize(new Dimension(8, 8));
        barra.setBackground(FUNDO_ESCURO);
        barra.setOpaque(false);
        barra.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(72, 74, 88);
                this.trackColor = FUNDO_ESCURO;
            }

            @Override
            protected void paintTrack(Graphics graficos, JComponent componente, Rectangle limitesTrilha) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setColor(FUNDO_ESCURO);
                g2.fillRect(limitesTrilha.x, limitesTrilha.y, limitesTrilha.width, limitesTrilha.height);
                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics graficos, JComponent componente, Rectangle limitesPolegar) {
                if (limitesPolegar.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sobreposto = isThumbRollover() || isDragging;
                g2.setColor(sobreposto ? new Color(114, 118, 138) : new Color(72, 74, 88));
                g2.fillRoundRect(
                    limitesPolegar.x + 1, limitesPolegar.y + 1,
                    Math.max(4, limitesPolegar.width - 2), Math.max(4, limitesPolegar.height - 2), 6, 6
                );
                g2.dispose();
            }

            @Override
            protected JButton createDecreaseButton(int orientacao) {
                return criarBotaoVazio();
            }

            @Override
            protected JButton createIncreaseButton(int orientacao) {
                return criarBotaoVazio();
            }

            private JButton criarBotaoVazio() {
                JButton botao = new JButton();
                botao.setPreferredSize(new Dimension(0, 0));
                return botao;
            }
        });
    }

    public static Border criarBordaArredondada(Color corBorda, int raio, int espacamentoVertical, int espacamentoHorizontal) {
        return new AbstractBorder() {
            @Override
            public void paintBorder(Component componente, Graphics graficos, int x, int y, int largura, int altura) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(corBorda);
                g2.setStroke(TRACO_1);
                g2.drawRoundRect(x, y, largura - 1, altura - 1, raio, raio);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component componente) {
                return new Insets(espacamentoVertical, espacamentoHorizontal, espacamentoVertical, espacamentoHorizontal);
            }

            @Override
            public Insets getBorderInsets(Component componente, Insets margens) {
                margens.set(espacamentoVertical, espacamentoHorizontal, espacamentoVertical, espacamentoHorizontal);
                return margens;
            }
        };
    }

    public static <T> void estilizarCaixaSelecao(JComboBox<T> caixaSelecao) {
        Color fundoPopUp = new Color(20, 21, 28);
        caixaSelecao.setBackground(FUNDO_CAMPO);
        caixaSelecao.setForeground(TEXTO_BRANCO);
        caixaSelecao.setFont(FONTE_MENU_NORMAL);
        caixaSelecao.setFocusable(false);
        caixaSelecao.setOpaque(true);
        caixaSelecao.setBorder(criarBordaArredondada(new Color(58, 60, 74), 8, 2, 6));
        caixaSelecao.setUI(new BasicComboBoxUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                comboBox.setBackground(FUNDO_CAMPO);
                comboBox.setForeground(TEXTO_BRANCO);
            }

            @Override
            protected JButton createArrowButton() {
                JButton seta = new JButton() {
                    @Override
                    protected void paintComponent(Graphics graficos) {
                        Graphics2D g2 = (Graphics2D) graficos.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        boolean sobreposto = getModel().isRollover();
                        g2.setColor(sobreposto ? new Color(26, 27, 36) : FUNDO_CAMPO);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.setColor(sobreposto ? TEXTO_BRANCO : TEXTO_CINZA);
                        g2.setStroke(TRACO_1_8);
                        Path2D setaCaminho = new Path2D.Float();
                        setaCaminho.moveTo(cx - 4.5, cy - 2.0);
                        setaCaminho.lineTo(cx, cy + 2.5);
                        setaCaminho.lineTo(cx + 4.5, cy - 2.0);
                        g2.draw(setaCaminho);
                        g2.dispose();
                    }
                };
                seta.setPreferredSize(new Dimension(26, 24));
                seta.setContentAreaFilled(false);
                seta.setBorderPainted(false);
                seta.setFocusPainted(false);
                seta.setOpaque(false);
                seta.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return seta;
            }

            @Override
            public void paintCurrentValueBackground(Graphics graficos, Rectangle limites, boolean temFoco) {
                graficos.setColor(FUNDO_CAMPO);
                graficos.fillRect(limites.x, limites.y, limites.width, limites.height);
            }

            @Override
            public void paintCurrentValue(Graphics graficos, Rectangle limites, boolean temFoco) {
                paintCurrentValueBackground(graficos, limites, temFoco);
                ListCellRenderer<? super Object> renderizador = comboBox.getRenderer();
                Component componente = renderizador.getListCellRendererComponent(
                    listBox, comboBox.getSelectedItem(), -1, false, false
                );
                componente.setFont(comboBox.getFont());
                componente.setForeground(TEXTO_BRANCO);
                componente.setBackground(FUNDO_CAMPO);
                boolean validar = componente instanceof JPanel;
                currentValuePane.paintComponent(graficos, componente, comboBox, limites.x, limites.y, limites.width, limites.height, validar);
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup flutuante = new BasicComboPopup(comboBox) {
                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane rolagem = super.createScroller();
                        rolagem.getViewport().setBackground(fundoPopUp);
                        rolagem.setBorder(null);
                        rolagem.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
                        estilizarBarraRolagem(rolagem.getVerticalScrollBar());
                        return rolagem;
                    }
                };
                flutuante.setBorder(BorderFactory.createLineBorder(new Color(62, 64, 78), 1));
                flutuante.getList().setBackground(fundoPopUp);
                flutuante.getList().setForeground(TEXTO_BRANCO);
                flutuante.getList().setSelectionBackground(VERMELHO_MARCA);
                flutuante.getList().setSelectionForeground(TEXTO_BRANCO);
                return flutuante;
            }
        });
        caixaSelecao.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                JList<?> lista, Object valor, int indice, boolean selecionado, boolean celulaComFoco
            ) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, celulaComFoco);
                if (indice == -1) {
                    setBackground(FUNDO_CAMPO);
                    setBorder(new EmptyBorder(2, 4, 2, 4));
                } else {
                    setBackground(selecionado ? VERMELHO_MARCA : fundoPopUp);
                    setBorder(new EmptyBorder(5, 10, 5, 10));
                }
                setForeground(TEXTO_BRANCO);
                setFont(FONTE_MENU_NORMAL);
                return this;
            }
        });
    }

    public static void estilizarBotaoOpcao(JRadioButton botaoOpcao) {
        botaoOpcao.setForeground(TEXTO_BRANCO);
        botaoOpcao.setFont(FONTE_MENU_NORMAL);
        botaoOpcao.setFocusPainted(false);
        botaoOpcao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoOpcao.setIconTextGap(10);
        botaoOpcao.setIcon(new IconeSelecaoEscura(false));
        botaoOpcao.setSelectedIcon(new IconeSelecaoEscura(true));
    }

    private static final class IconeSelecaoEscura implements Icon {
        private final boolean selecionado;

        IconeSelecaoEscura(boolean selecionado) {
            this.selecionado = selecionado;
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }

        @Override
        public void paintIcon(Component componente, Graphics graficos, int x, int y) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FUNDO_CAMPO);
            g2.fillOval(x + 1, y + 1, 14, 14);
            g2.setColor(selecionado ? VERMELHO_MARCA : new Color(96, 98, 112));
            g2.setStroke(TRACO_1_5);
            g2.drawOval(x + 1, y + 1, 14, 14);
            if (selecionado) {
                g2.setColor(VERMELHO_MARCA);
                g2.fillOval(x + 4, y + 4, 8, 8);
            }
            g2.dispose();
        }
    }

    public static Color misturarCores(Color cor1, Color cor2, float proporcao) {
        float p = Math.max(0f, Math.min(1f, proporcao));
        int vermelho = Math.round(cor1.getRed() * (1f - p) + cor2.getRed() * p);
        int verde = Math.round(cor1.getGreen() * (1f - p) + cor2.getGreen() * p);
        int azul = Math.round(cor1.getBlue() * (1f - p) + cor2.getBlue() * p);
        return new Color(vermelho, verde, azul);
    }

    public static Color obterCorClassificacao(ClassificacaoIndicativa classificacao) {
        if (classificacao == null) {
            return new Color(46, 175, 85);
        }
        return switch (classificacao) {
            case LIVRE -> new Color(46, 175, 85);
            case DEZ_ANOS -> new Color(45, 145, 220);
            case DOZE_ANOS -> new Color(230, 185, 35);
            case QUATORZE_ANOS -> new Color(235, 115, 28);
            case DEZESSEIS_ANOS -> new Color(220, 42, 42);
            case DEZOITO_ANOS -> new Color(150, 18, 24);
        };
    }

    public static String truncarTexto(String texto, FontMetrics metricaFonte, int larguraMaxima) {
        if (texto == null) {
            return "";
        }
        if (metricaFonte.stringWidth(texto) <= larguraMaxima) {
            return texto;
        }
        String reticencias = "...";
        int larguraReticencias = metricaFonte.stringWidth(reticencias);
        for (int i = texto.length() - 1; i > 0; i--) {
            String trecho = texto.substring(0, i);
            if (metricaFonte.stringWidth(trecho) + larguraReticencias <= larguraMaxima) {
                return trecho + reticencias;
            }
        }
        return reticencias;
    }

    public static String formatarRelogio(int totalSegundos) {
        int limitado = Math.max(0, totalSegundos);
        return String.format("%02d:%02d", limitado / 60, limitado % 60);
    }

    private static String formatarDuracaoMinutos(int minutos) {
        int seguro = Math.max(0, minutos);
        if (seguro < 60) {
            return seguro + " min";
        }
        int horas = seguro / 60;
        int resto = seguro % 60;
        return resto == 0 ? horas + "h" : horas + "h " + resto + "min";
    }

    public static String obterRotuloDuracaoMidia(Midia midia) {
        if (midia instanceof Serie serie) {
            int temporadas = serie.getTemporadas().size();
            if (temporadas > 0) {
                return temporadas + (temporadas == 1 ? " Temporada" : " Temporadas");
            }
            return formatarDuracaoMinutos(midia.getDuracaoTotalMinutos());
        }
        return formatarDuracaoMinutos(midia.getDuracaoTotalMinutos());
    }

    public static String obterRotuloAutoriaMidia(Midia midia) {
        if (midia instanceof Filme filme) {
            return "Direção: " + (filme.getDiretor().isEmpty() ? "Não informado" : filme.getDiretor());
        }
        if (midia instanceof Documentario doc) {
            return "Tema: " + (doc.getTemaAbordado().isEmpty() ? "Documental" : doc.getTemaAbordado());
        }
        if (midia instanceof Serie serie) {
            return "Criação: " + (serie.getCriador().isEmpty() ? "Não informado" : serie.getCriador());
        }
        return "";
    }

    public static String obterSeloAvaliacaoMidia(Midia midia) {
        if (midia.getMediaAvaliacoes() > 0.0) {
            return String.format(Locale.US, "★ %.1f", midia.getMediaAvaliacoes());
        }
        return midia.getAnoLancamento() + " • " + obterRotuloDuracaoMidia(midia);
    }

    public static Color obterCorPrimaria(Midia midia) {
        if (midia == null) {
            return PARES_PALETA[0][0];
        }
        int indice = Math.abs((midia.getId() + "|" + midia.getGenero().name()).hashCode()) % PARES_PALETA.length;
        if (midia.getGenero() == Genero.TERROR) {
            return PARES_PALETA[0][0];
        }
        if (midia.getGenero() == Genero.DOCUMENTARIO) {
            return new Color(34, 128, 152);
        }
        return PARES_PALETA[indice][0];
    }

    public static Color obterCorSecundaria(Midia midia) {
        if (midia == null) {
            return PARES_PALETA[0][1];
        }
        int indice = Math.abs((midia.getId() + "|" + midia.getGenero().name()).hashCode()) % PARES_PALETA.length;
        if (midia.getGenero() == Genero.TERROR) {
            return PARES_PALETA[0][1];
        }
        if (midia.getGenero() == Genero.DOCUMENTARIO) {
            return new Color(12, 30, 42);
        }
        return PARES_PALETA[indice][1];
    }

    public static int obterVarianteArte(Midia midia) {
        if (midia == null) {
            return 0;
        }
        return Math.abs(midia.getId().hashCode()) % 6;
    }

    public static Color obterCorPrimariaPerfil(Perfil perfil) {
        if (perfil == null) {
            return PALETAS_PERFIL[0][0];
        }
        if (perfil.isInfantil()) {
            return CIANO_INFANTIL;
        }
        int indice = Math.abs(perfil.getNome().hashCode()) % PALETAS_PERFIL.length;
        return PALETAS_PERFIL[indice][0];
    }

    public static Color obterCorDestaquePerfil(Perfil perfil) {
        if (perfil == null) {
            return PALETAS_PERFIL[0][1];
        }
        if (perfil.isInfantil()) {
            return new Color(20, 92, 130);
        }
        int indice = Math.abs(perfil.getNome().hashCode()) % PALETAS_PERFIL.length;
        return PALETAS_PERFIL[indice][1];
    }

    public static int obterEstiloAvatarPerfil(Perfil perfil) {
        if (perfil == null) {
            return 0;
        }
        if (perfil.isInfantil()) {
            return 3;
        }
        return Math.abs(perfil.getNome().hashCode()) % 4;
    }

    public static JButton criarBotaoFecharCircular(Runnable aoFechar) {
        JButton botaoFechar = new JButton() {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sobreposto = getModel().isRollover();
                g2.setColor(sobreposto ? VERMELHO_MARCA : new Color(34, 36, 44, 232));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(sobreposto ? VERMELHO_BRILHO : new Color(68, 70, 84));
                g2.setStroke(TRACO_1);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setStroke(TRACO_2_ARREDONDADO);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
                g2.drawLine(cx + 5, cy - 5, cx - 5, cy + 5);
                g2.dispose();
            }
        };
        Dimension fixo = new Dimension(34, 34);
        botaoFechar.setPreferredSize(fixo);
        botaoFechar.setMinimumSize(fixo);
        botaoFechar.setMaximumSize(fixo);
        botaoFechar.setContentAreaFilled(false);
        botaoFechar.setBorderPainted(false);
        botaoFechar.setFocusPainted(false);
        botaoFechar.setOpaque(false);
        botaoFechar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoFechar.addActionListener(evento -> {
            if (aoFechar != null) {
                aoFechar.run();
            }
        });
        return botaoFechar;
    }

    public static JPanel criarPainelBotaoFechar(Runnable aoFechar) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        painel.setOpaque(false);
        painel.add(criarBotaoFecharCircular(aoFechar));
        return painel;
    }
}
