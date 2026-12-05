// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.GerenciadorLayoutQuebra;
import br.ufc.cinetrinta.ui.componentes.RenderizadorArteProcedural;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Seção de seleção de temporadas e lista de episódios no diálogo de detalhes de séries.
 */
final class SecaoTemporadasMidia extends JPanel {
    private final Perfil perfilAtivo;
    private final DialogoDetalhesMidia.ManipuladorReproducao manipuladorReproducao;
    private final Runnable aoFecharModal;

    SecaoTemporadasMidia(
        Serie serieInicial,
        Perfil perfilAtivo,
        DialogoDetalhesMidia.ManipuladorReproducao manipuladorReproducao,
        Runnable aoFecharModal
    ) {
        this.perfilAtivo = perfilAtivo;
        this.manipuladorReproducao = manipuladorReproducao;
        this.aoFecharModal = aoFecharModal;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        atualizarTemporadas(serieInicial);
    }

    private void atualizarTemporadas(Serie serie) {
        removeAll();
        if (serie == null) {
            revalidate();
            repaint();
            return;
        }

        List<Temporada> temporadas = serie.getTemporadas();
        if (temporadas.isEmpty()) {
            JLabel rotulo = new JLabel("Esta série ainda não possui temporadas cadastradas.");
            rotulo.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
            rotulo.setForeground(TemaCineTrinta.TEXTO_CINZA);
            add(rotulo);
            revalidate();
            repaint();
            return;
        }

        JPanel linhaCabecalho = new JPanel(new BorderLayout(12, 0));
        linhaCabecalho.setOpaque(false);
        linhaCabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaCabecalho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel rotuloTitulo = new JLabel("Episódios (" + serie.getQuantidadeTotalEpisodios() + ")");
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        JPanel botoesTemporadasPanel = new JPanel(new GerenciadorLayoutQuebra(FlowLayout.RIGHT, 8, 2));
        botoesTemporadasPanel.setOpaque(false);

        JPanel painelListaEpisodios = new JPanel();
        painelListaEpisodios.setLayout(new BoxLayout(painelListaEpisodios, BoxLayout.Y_AXIS));
        painelListaEpisodios.setOpaque(false);
        painelListaEpisodios.setAlignmentX(Component.LEFT_ALIGNMENT);

        final int[] temporadaSelecionada = {0};
        final List<BotaoEstilizado> botoesTemporadas = new ArrayList<>();

        Runnable atualizarListaEpisodios = () -> renderizarListaEpisodios(
            serie, temporadas, temporadaSelecionada[0], botoesTemporadas, painelListaEpisodios
        );

        for (int s = 0; s < temporadas.size(); s++) {
            final int indiceTemp = s;
            BotaoEstilizado botaoTemp = new BotaoEstilizado(
                "T" + temporadas.get(s).getNumeroTemporada(),
                s == 0 ? TemaCineTrinta.VERMELHO_MARCA : new Color(42, 42, 52),
                Color.WHITE,
                BotaoEstilizado.TipoIcone.NENHUM
            );
            botaoTemp.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
            botaoTemp.setBorder(new EmptyBorder(7, 14, 7, 14));
            botaoTemp.addActionListener(evento -> {
                temporadaSelecionada[0] = indiceTemp;
                atualizarListaEpisodios.run();
            });
            botoesTemporadas.add(botaoTemp);
            botoesTemporadasPanel.add(botaoTemp);
        }

        linhaCabecalho.add(rotuloTitulo, BorderLayout.WEST);
        linhaCabecalho.add(botoesTemporadasPanel, BorderLayout.EAST);

        add(linhaCabecalho);
        add(Box.createRigidArea(new Dimension(0, 12)));
        add(painelListaEpisodios);

        atualizarListaEpisodios.run();
        revalidate();
        repaint();
    }

    private void renderizarListaEpisodios(
        Serie serie,
        List<Temporada> temporadas,
        int indiceTemporadaSelecionada,
        List<BotaoEstilizado> botoesTemporadas,
        JPanel painelListaEpisodios
    ) {
        painelListaEpisodios.removeAll();
        for (int i = 0; i < botoesTemporadas.size(); i++) {
            botoesTemporadas.get(i).definirCorFundoBase(i == indiceTemporadaSelecionada ? TemaCineTrinta.VERMELHO_MARCA : new Color(42, 42, 52));
        }

        Temporada temp = temporadas.get(indiceTemporadaSelecionada);
        int minutosAnteriores = MotorReproducao.calcularMinutosAnteriores(serie, indiceTemporadaSelecionada, 0);
        int totalAssistido = perfilAtivo != null ? perfilAtivo.getMinutosAssistidos(serie.getId()) : 0;

        List<Episodio> episodios = temp.getEpisodios();
        for (int idxEp = 0; idxEp < episodios.size(); idxEp++) {
            Episodio ep = episodios.get(idxEp);
            int duracaoEp = Math.max(1, ep.getDuracaoMinutos());
            float progressoEp = 0f;
            if (totalAssistido > minutosAnteriores) {
                progressoEp = Math.min(1.0f, (totalAssistido - minutosAnteriores) / (float) duracaoEp);
            }
            minutosAnteriores += duracaoEp;

            final int idxTempFinal = indiceTemporadaSelecionada;
            final int idxEpFinal = idxEp;
            painelListaEpisodios.add(new CartaoLinhaEpisodio(serie, ep, progressoEp, () -> {
                if (aoFecharModal != null) {
                    aoFecharModal.run();
                }
                if (manipuladorReproducao != null) {
                    manipuladorReproducao.reproduzir(serie, idxTempFinal, idxEpFinal);
                }
            }));
            painelListaEpisodios.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        painelListaEpisodios.revalidate();
        painelListaEpisodios.repaint();
    }

    private static final class CartaoLinhaEpisodio extends JPanel {
        private boolean sobreposto = false;

        CartaoLinhaEpisodio(Serie serie, Episodio episodio, float progressoEpisodio, Runnable aoReproduzir) {
            setLayout(new BorderLayout(14, 0));
            setBackground(new Color(28, 28, 36));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            JPanel miniatura = new JPanel() {
                @Override
                protected void paintComponent(Graphics graficos) {
                    Graphics2D g2 = (Graphics2D) graficos.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    RoundRectangle2D recorte = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.clip(recorte);
                    BufferedImage imgSerie = RenderizadorArteProcedural.carregarBackdropLocal(serie);
                    if (imgSerie == null) {
                        imgSerie = RenderizadorArteProcedural.carregarImagemLocal(serie.getCaminhoPoster());
                    }
                    if (imgSerie != null) {
                        RenderizadorArteProcedural.desenharImagemPreenchida(g2, imgSerie, 0, 0, getWidth(), getHeight());
                    } else {
                        RenderizadorArteProcedural.desenharBackdropPadrao(g2, 0, 0, getWidth(), getHeight());
                    }

                    if (sobreposto) {
                        g2.setColor(new Color(0, 0, 0, 110));
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.setColor(new Color(229, 9, 20, 235));
                        g2.fillOval(cx - 15, cy - 15, 30, 30);
                        g2.setColor(Color.WHITE);
                        int[] px = {cx - 4, cx - 4, cx + 7};
                        int[] py = {cy - 7, cy + 7, cy};
                        g2.fillPolygon(px, py, 3);
                    }

                    if (progressoEpisodio > 0.01f) {
                        g2.setColor(new Color(70, 70, 78, 220));
                        g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                        g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                        g2.fillRect(0, getHeight() - 4, Math.round(getWidth() * Math.min(1.0f, progressoEpisodio)), 4);
                    }
                    g2.dispose();
                }
            };
            miniatura.setPreferredSize(new Dimension(134, 76));
            miniatura.setOpaque(false);

            JPanel grupoEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            grupoEsquerda.setOpaque(false);
            JLabel rotuloNumero = new JLabel(String.valueOf(episodio.getNumeroEpisodio()), SwingConstants.CENTER);
            rotuloNumero.setFont(new Font("SansSerif", Font.BOLD, 18));
            rotuloNumero.setForeground(TemaCineTrinta.TEXTO_CINZA);
            rotuloNumero.setPreferredSize(new Dimension(24, 76));
            grupoEsquerda.add(rotuloNumero);
            grupoEsquerda.add(miniatura);

            JPanel colunaInfo = new JPanel();
            colunaInfo.setLayout(new BoxLayout(colunaInfo, BoxLayout.Y_AXIS));
            colunaInfo.setOpaque(false);

            JPanel linhaTopo = new JPanel(new BorderLayout());
            linhaTopo.setOpaque(false);
            JLabel rotuloTituloEp = new JLabel(episodio.getTitulo());
            rotuloTituloEp.setFont(TemaCineTrinta.FONTE_CARTAO_TITULO);
            rotuloTituloEp.setForeground(TemaCineTrinta.TEXTO_BRANCO);
            JLabel rotuloDuracao = new JLabel(episodio.getDuracaoMinutos() + " min");
            rotuloDuracao.setFont(TemaCineTrinta.FONTE_TEMPO_12);
            rotuloDuracao.setForeground(TemaCineTrinta.TEXTO_CINZA);
            linhaTopo.add(rotuloTituloEp, BorderLayout.WEST);
            linhaTopo.add(rotuloDuracao, BorderLayout.EAST);

            colunaInfo.add(linhaTopo);
            String resumo = episodio.getResumo() != null ? episodio.getResumo().trim() : "";
            if (!resumo.isEmpty()) {
                JTextArea areaResumo = new JTextArea(resumo);
                areaResumo.setEditable(false);
                areaResumo.setFocusable(false);
                areaResumo.setOpaque(false);
                areaResumo.setLineWrap(true);
                areaResumo.setWrapStyleWord(true);
                areaResumo.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
                areaResumo.setForeground(TemaCineTrinta.TEXTO_CINZA);
                areaResumo.setBorder(null);
                colunaInfo.add(Box.createRigidArea(new Dimension(0, 6)));
                colunaInfo.add(areaResumo);
            }

            add(grupoEsquerda, BorderLayout.WEST);
            add(colunaInfo, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    sobreposto = true;
                    setBackground(new Color(40, 42, 52));
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    sobreposto = false;
                    setBackground(new Color(28, 28, 36));
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent evento) {
                    if (aoReproduzir != null) {
                        aoReproduzir.run();
                    }
                }
            });
        }
    }
}
