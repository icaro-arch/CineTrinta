// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import br.ufc.cinetrinta.ui.componentes.RenderizadorArteProcedural;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Barra superior do catálogo com navegação por abas, busca em tempo real e avatar do perfil.
 */
class BarraNavegacaoCatalogo extends JPanel {

    private static final String TEXTO_DICA_BUSCA = "Títulos, gênero ou direção";

    private final List<RotuloAbaNavegacao> linksNavegacao = new ArrayList<>();
    private final AvatarPerfil visualizacaoAvatar;
    private JTextField campoBusca;
    private JButton botaoLimparBusca;
    private boolean suprimirEventosBusca = false;

    private final Consumer<String> aoAlterarBusca;

    BarraNavegacaoCatalogo(
        Supplier<Perfil> fornecedorPerfil,
        String abaInicial,
        Consumer<String> aoSelecionarAba,
        Consumer<String> aoAlterarBusca,
        Runnable aoSolicitarTrocaPerfil
    ) {
        super(new BorderLayout(8, 0));
        this.aoAlterarBusca = aoAlterarBusca;

        setBackground(TemaCineTrinta.FUNDO_NAVEGACAO);
        setBorder(new EmptyBorder(12, 24, 12, 24));

        JPanel painelEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        painelEsquerda.setOpaque(false);

        JLabel logotipo = new JLabel("CINETRINTA");
        logotipo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logotipo.setForeground(TemaCineTrinta.VERMELHO_MARCA);
        logotipo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logotipo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (aoSelecionarAba != null) {
                    aoSelecionarAba.accept("Início");
                }
            }
        });
        painelEsquerda.add(logotipo);

        for (String textoAba : List.of("Início", "Séries", "Filmes", "Documentários", "Minhas Mídias")) {
            RotuloAbaNavegacao aba = new RotuloAbaNavegacao(textoAba);
            aba.definirSelecionada(textoAba.equals(abaInicial));
            aba.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent evento) {
                    if (aoSelecionarAba != null) {
                        aoSelecionarAba.accept(textoAba);
                    }
                }
            });
            linksNavegacao.add(aba);
            painelEsquerda.add(aba);
        }

        JPanel painelDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelDireita.setOpaque(false);
        painelDireita.add(criarBarraBusca());

        visualizacaoAvatar = new AvatarPerfil(fornecedorPerfil != null ? fornecedorPerfil.get() : null);
        visualizacaoAvatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (aoSolicitarTrocaPerfil != null) {
                    aoSolicitarTrocaPerfil.run();
                }
            }
        });
        painelDireita.add(visualizacaoAvatar);

        add(painelEsquerda, BorderLayout.WEST);
        add(painelDireita, BorderLayout.EAST);
    }

    public void definirAbaAtiva(String aba) {
        for (RotuloAbaNavegacao rotulo : linksNavegacao) {
            rotulo.definirSelecionada(rotulo.getText().equals(aba));
        }
    }

    public void definirPerfil(Perfil perfil) {
        if (visualizacaoAvatar != null) {
            visualizacaoAvatar.definirPerfil(perfil);
        }
    }

    public void limparBusca() {
        if (campoBusca != null) {
            campoBusca.setText("");
            campoBusca.requestFocusInWindow();
        }
    }

    private JPanel criarBarraBusca() {
        JPanel caixa = new JPanel(new BorderLayout(6, 0)) {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean focado = campoBusca != null && campoBusca.hasFocus();
                g2.setColor(TemaCineTrinta.FUNDO_SUPERFICIE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(focado ? new Color(210, 212, 222) : new Color(68, 68, 78));
                g2.setStroke(TemaCineTrinta.TRACO_1_2);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        caixa.setOpaque(false);
        caixa.setBorder(new EmptyBorder(5, 8, 5, 6));

        JPanel iconeLupa = new JPanel() {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TemaCineTrinta.TEXTO_CINZA);
                g2.setStroke(TemaCineTrinta.TRACO_1_8);
                g2.drawOval(2, 4, 10, 10);
                g2.drawLine(10, 12, 15, 17);
                g2.dispose();
            }
        };
        iconeLupa.setPreferredSize(new Dimension(18, 22));
        iconeLupa.setOpaque(false);

        campoBusca = new JTextField(TEXTO_DICA_BUSCA, 10);
        campoBusca.setOpaque(false);
        campoBusca.setBorder(null);
        campoBusca.setForeground(TemaCineTrinta.TEXTO_SUAVE);
        campoBusca.setCaretColor(TemaCineTrinta.TEXTO_BRANCO);
        campoBusca.setFont(new Font("SansSerif", Font.PLAIN, 12));

        botaoLimparBusca = new JButton() {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? TemaCineTrinta.TEXTO_BRANCO : TemaCineTrinta.TEXTO_CINZA);
                g2.setStroke(TemaCineTrinta.TRACO_1_8);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 4);
                g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 4);
                g2.dispose();
            }
        };
        botaoLimparBusca.setPreferredSize(new Dimension(20, 20));
        botaoLimparBusca.setContentAreaFilled(false);
        botaoLimparBusca.setBorderPainted(false);
        botaoLimparBusca.setFocusPainted(false);
        botaoLimparBusca.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoLimparBusca.setVisible(false);
        botaoLimparBusca.addActionListener(evento -> limparBusca());

        campoBusca.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evento) {
                if (campoBusca.getText().equals(TEXTO_DICA_BUSCA)
                    && campoBusca.getForeground().equals(TemaCineTrinta.TEXTO_SUAVE)) {
                    suprimirEventosBusca = true;
                    try {
                        campoBusca.setText("");
                        campoBusca.setForeground(TemaCineTrinta.TEXTO_BRANCO);
                    } finally {
                        suprimirEventosBusca = false;
                    }
                }
                caixa.repaint();
            }

            @Override
            public void focusLost(FocusEvent evento) {
                if (campoBusca.getText().trim().isEmpty()) {
                    suprimirEventosBusca = true;
                    try {
                        campoBusca.setForeground(TemaCineTrinta.TEXTO_SUAVE);
                        campoBusca.setText(TEXTO_DICA_BUSCA);
                        botaoLimparBusca.setVisible(false);
                    } finally {
                        suprimirEventosBusca = false;
                    }
                }
                caixa.repaint();
            }
        });

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            private void aoMudarTexto() {
                if (suprimirEventosBusca) {
                    return;
                }
                String texto = campoBusca.getText();
                String consulta = (texto.equals(TEXTO_DICA_BUSCA) && campoBusca.getForeground().equals(TemaCineTrinta.TEXTO_SUAVE))
                    ? ""
                    : texto.trim();
                botaoLimparBusca.setVisible(!consulta.isEmpty());
                if (aoAlterarBusca != null) {
                    aoAlterarBusca.accept(consulta);
                }
            }

            @Override public void insertUpdate(DocumentEvent evento) { aoMudarTexto(); }
            @Override public void removeUpdate(DocumentEvent evento) { aoMudarTexto(); }
            @Override public void changedUpdate(DocumentEvent evento) { aoMudarTexto(); }
        });

        caixa.add(iconeLupa, BorderLayout.WEST);
        caixa.add(campoBusca, BorderLayout.CENTER);
        caixa.add(botaoLimparBusca, BorderLayout.EAST);
        return caixa;
    }

    private static final class RotuloAbaNavegacao extends JLabel {

        private static final Font FONTE_ABA_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
        private static final Font FONTE_ABA_NEGRITO = new Font("SansSerif", Font.BOLD, 13);
        private boolean selecionada;

        RotuloAbaNavegacao(String texto) {
            super(texto);
            setFont(FONTE_ABA_NORMAL);
            setForeground(TemaCineTrinta.TEXTO_CINZA);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    setForeground(TemaCineTrinta.TEXTO_BRANCO);
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    setForeground(selecionada ? TemaCineTrinta.TEXTO_BRANCO : TemaCineTrinta.TEXTO_CINZA);
                }
            });
        }

        void definirSelecionada(boolean selecionada) {
            this.selecionada = selecionada;
            setFont(selecionada ? FONTE_ABA_NEGRITO : FONTE_ABA_NORMAL);
            setForeground(selecionada ? TemaCineTrinta.TEXTO_BRANCO : TemaCineTrinta.TEXTO_CINZA);
        }
    }

    private static final class AvatarPerfil extends JPanel {
        private Perfil perfil;
        private boolean sobreposto = false;

        AvatarPerfil(Perfil perfil) {
            this.perfil = perfil;
            setPreferredSize(new Dimension(36, 36));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            atualizarDica();
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    sobreposto = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    sobreposto = false;
                    repaint();
                }
            });
        }

        void definirPerfil(Perfil perfil) {
            this.perfil = perfil;
            atualizarDica();
            repaint();
        }

        private void atualizarDica() {
            if (perfil != null) {
                setToolTipText("Trocar perfil (" + perfil.getNome() + (perfil.isInfantil() ? " - Kids" : "") + ")");
            } else {
                setToolTipText("Selecionar perfil");
            }
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (perfil != null) {
                RenderizadorArteProcedural.pintarAvatarPerfil(g2, perfil, 1, 1, getWidth() - 2, getHeight() - 2, 8);
                if (perfil.isInfantil()) {
                    g2.setColor(TemaCineTrinta.CIANO_INFANTIL);
                    g2.fillRoundRect(getWidth() - 14, getHeight() - 12, 13, 11, 4, 4);
                    g2.setColor(Color.BLACK);
                    g2.setFont(TemaCineTrinta.FONTE_SELO_9);
                    g2.drawString("K", getWidth() - 10, getHeight() - 3);
                }
            }
            if (sobreposto) {
                g2.setColor(Color.WHITE);
                g2.setStroke(TemaCineTrinta.TRACO_1_8);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
            }
            g2.dispose();
        }
    }
}
