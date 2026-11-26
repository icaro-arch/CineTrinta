// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JPanel;
import javax.swing.Timer;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Cartão unificado de pôster (padrão ou Top 10 numerado) com animação hover 60 FPS e ação rápida na Minha Lista.
 */
public class CartaoPoster extends JPanel {

    private final int posicaoTop10;
    private final Midia midia;
    private final Supplier<Perfil> fornecedorPerfil;
    private final CarregadorImagemAssincrono carregadorImagens;
    private final Supplier<Float> fornecedorBrilho;
    private float progressoHover = 0.0f;
    private float alvoHover = 0.0f;
    private boolean botaoListaSobreposto = false;
    private final Rectangle limitesBotaoLista = new Rectangle();
    private final Timer temporizadorHover;
    private Point pontoCliqueInicial;

    public CartaoPoster(
        Midia midia,
        Supplier<Perfil> fornecedorPerfil,
        CarregadorImagemAssincrono carregadorImagens,
        Supplier<Float> fornecedorBrilho,
        Consumer<Midia> aoAlternarMinhaLista,
        Consumer<Midia> aoAbrirDetalhes
    ) {
        this(0, midia, fornecedorPerfil, carregadorImagens, fornecedorBrilho, aoAlternarMinhaLista, aoAbrirDetalhes);
    }

    public CartaoPoster(
        int posicaoTop10,
        Midia midia,
        Supplier<Perfil> fornecedorPerfil,
        CarregadorImagemAssincrono carregadorImagens,
        Supplier<Float> fornecedorBrilho,
        Consumer<Midia> aoAlternarMinhaLista,
        Consumer<Midia> aoAbrirDetalhes
    ) {
        this.posicaoTop10 = posicaoTop10;
        this.midia = midia;
        this.fornecedorPerfil = fornecedorPerfil;
        this.carregadorImagens = carregadorImagens;
        this.fornecedorBrilho = fornecedorBrilho;

        setPreferredSize(posicaoTop10 > 0 ? new Dimension(264, 266) : new Dimension(208, 266));
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (carregadorImagens != null && midia.getCaminhoPoster() != null && !midia.getCaminhoPoster().isEmpty()) {
            carregadorImagens.solicitarImagem(midia.getCaminhoPoster(), this::repaint);
        }

        temporizadorHover = new Timer(16, evento -> {
            float diferenca = alvoHover - progressoHover;
            if (Math.abs(diferenca) < 0.01f) {
                progressoHover = alvoHover;
                ((Timer) evento.getSource()).stop();
            } else {
                progressoHover += diferenca * 0.22f;
            }
            repaint();
        });

        MouseAdapter adaptador = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evento) {
                alvoHover = 1.0f;
                if (!temporizadorHover.isRunning()) {
                    temporizadorHover.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent evento) {
                alvoHover = 0.0f;
                botaoListaSobreposto = false;
                if (!temporizadorHover.isRunning()) {
                    temporizadorHover.start();
                }
            }

            @Override
            public void mouseMoved(MouseEvent evento) {
                boolean sobreBotao = limitesBotaoLista.contains(evento.getPoint());
                if (sobreBotao != botaoListaSobreposto) {
                    botaoListaSobreposto = sobreBotao;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent evento) {
                pontoCliqueInicial = evento.getLocationOnScreen();
            }

            @Override
            public void mouseClicked(MouseEvent evento) {
                if (pontoCliqueInicial != null && pontoCliqueInicial.distance(evento.getLocationOnScreen()) > 6.0) {
                    return;
                }
                if (limitesBotaoLista.contains(evento.getPoint())) {
                    if (aoAlternarMinhaLista != null) {
                        aoAlternarMinhaLista.accept(midia);
                    }
                } else if (aoAbrirDetalhes != null) {
                    aoAbrirDetalhes.accept(midia);
                }
            }
        };
        addMouseListener(adaptador);
        addMouseMotionListener(adaptador);
    }

    @Override
    public void removeNotify() {
        temporizadorHover.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g2 = (Graphics2D) graficos.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int x;
        int y;
        int largura;
        int altura;

        if (posicaoTop10 > 0) {
            String textoPosicao = String.valueOf(posicaoTop10);
            Font fonteNumero = posicaoTop10 == 10 ? TemaCineTrinta.FONTE_TOP10_DEZ : TemaCineTrinta.FONTE_TOP10_NORMAL;
            FontRenderContext contextoFonte = g2.getFontRenderContext();
            TextLayout layoutTexto = new TextLayout(textoPosicao, fonteNumero, contextoFonte);
            Rectangle limites = layoutTexto.getPixelBounds(null, 0, 0);

            AffineTransform transformacao = new AffineTransform();
            double escalaX = posicaoTop10 == 10 ? 0.76 : 0.94;
            double numX = (posicaoTop10 == 10 ? 3 : 10) - (limites.x * escalaX);
            double numY = getHeight() - 18 - (progressoHover * 4);
            transformacao.translate(numX, numY);
            transformacao.scale(escalaX, 1.04);
            Shape contornoNumero = layoutTexto.getOutline(transformacao);

            g2.setColor(new Color(20, 20, 26));
            g2.fill(contornoNumero);
            g2.setColor(TemaCineTrinta.misturarCores(new Color(138, 142, 154), TemaCineTrinta.TEXTO_BRANCO, progressoHover * 0.85f));
            g2.setStroke(TemaCineTrinta.TRACO_3_2_ARREDONDADO);
            g2.draw(contornoNumero);

            int margem = Math.round(9 - 6 * progressoHover);
            x = (posicaoTop10 == 10 ? 86 : 78) + (margem / 2);
            y = margem;
            largura = getWidth() - x - margem;
            altura = getHeight() - margem * 2;
        } else {
            int margem = Math.round(9 - 7 * progressoHover);
            int elevacao = Math.round(2 - 2 * progressoHover);
            x = margem;
            y = margem + elevacao - 2;
            largura = getWidth() - (margem * 2);
            altura = getHeight() - (margem * 2);
        }

        float brilho = fornecedorBrilho != null ? fornecedorBrilho.get() : 0.0f;
        Perfil perfil = fornecedorPerfil != null ? fornecedorPerfil.get() : null;
        pintarConteudoPoster(g2, perfil, x, y, largura, altura, brilho);
        g2.dispose();
    }

    private void pintarConteudoPoster(Graphics2D g2, Perfil perfil, int x, int y, int largura, int altura, float brilho) {
        for (int s = 4; s >= 1; s--) {
            int alfaSombra = Math.round((12 + 36 * progressoHover) * (5 - s) / 4f);
            g2.setColor(new Color(0, 0, 0, Math.min(255, alfaSombra)));
            g2.fillRoundRect(x - s, y + s * 2, largura + s * 2, altura + s, 16, 16);
        }

        RoundRectangle2D formaCartao = new RoundRectangle2D.Float(x, y, largura, altura, 14, 14);
        Shape recorteAnterior = g2.getClip();
        g2.clip(formaCartao);

        BufferedImage posterCarregado = carregadorImagens != null ? carregadorImagens.obterSePronta(midia.getCaminhoPoster()) : null;
        if (posterCarregado != null) {
            RenderizadorArteProcedural.desenharImagemPreenchida(g2, posterCarregado, x, y, largura, altura);
        } else {
            RenderizadorArteProcedural.pintarArtePosterEmCache(g2, midia, x, y, largura, altura);
            if (carregadorImagens != null && carregadorImagens.estaCarregando(midia.getCaminhoPoster())) {
                CarregadorImagemAssincrono.pintarBrilhoDeslizante(g2, x, y, largura, altura, brilho, 22);
            }
        }

        GradientPaint sombraInferior = new GradientPaint(
            0, y + altura - 128, new Color(10, 10, 14, 0),
            0, y + altura, new Color(8, 8, 12, 240)
        );
        g2.setPaint(sombraInferior);
        g2.fillRect(x, y + altura - 128, largura, 128);

        String rotuloIdade = midia.getClassificacao() != null ? midia.getClassificacao().getRotulo() : "L";
        int larguraSelo = Math.max(28, g2.getFontMetrics(TemaCineTrinta.FONTE_CARTAO_IDADE).stringWidth(rotuloIdade) + 12);
        g2.setColor(new Color(14, 14, 18, 185));
        g2.fillRoundRect(x + largura - larguraSelo - 10, y + 10, larguraSelo, 21, 6, 6);
        g2.setColor(TemaCineTrinta.obterCorClassificacao(midia.getClassificacao()));
        g2.setStroke(TemaCineTrinta.TRACO_1_2);
        g2.drawRoundRect(x + largura - larguraSelo - 10, y + 10, larguraSelo, 21, 6, 6);
        g2.setColor(TemaCineTrinta.TEXTO_BRANCO);
        g2.setFont(TemaCineTrinta.FONTE_CARTAO_IDADE);
        FontMetrics fmIdade = g2.getFontMetrics();
        int idadeX = x + largura - larguraSelo - 10 + (larguraSelo - fmIdade.stringWidth(rotuloIdade)) / 2;
        g2.drawString(rotuloIdade, idadeX, y + 24);

        boolean bloqueadoKids = perfil != null && !perfil.podeAcessarMidia(midia);
        if (bloqueadoKids) {
            g2.setColor(new Color(180, 24, 34, 215));
            g2.fillRoundRect(x + 10, y + 10, 92, 20, 6, 6);
            g2.setColor(Color.WHITE);
            g2.setFont(TemaCineTrinta.FONTE_SELO_9);
            g2.drawString("BLOQUEIO KIDS", x + 17, y + 23);
        }

        if (progressoHover > 0.01f) {
            g2.setColor(new Color(0, 0, 0, Math.round(92 * progressoHover)));
            g2.fillRect(x, y, largura, altura);

            int tamanhoBotao = Math.round(38 + 10 * progressoHover);
            int bx = x + (largura - tamanhoBotao) / 2;
            int by = y + (altura - tamanhoBotao) / 2 - 14;

            g2.setColor(bloqueadoKids
                ? new Color(110, 32, 40, Math.round(235 * progressoHover))
                : new Color(229, 9, 20, Math.round(238 * progressoHover)));
            g2.fillOval(bx, by, tamanhoBotao, tamanhoBotao);

            g2.setColor(new Color(255, 255, 255, Math.round(255 * progressoHover)));
            int esq = bx + Math.round(tamanhoBotao * 0.39f);
            int dir = bx + Math.round(tamanhoBotao * 0.70f);
            int topo = by + Math.round(tamanhoBotao * 0.28f);
            int base = by + Math.round(tamanhoBotao * 0.72f);
            int[] px = {esq, esq, dir};
            int[] py = {topo, base, by + tamanhoBotao / 2};
            g2.fillPolygon(px, py, 3);
        }

        int totalMinutos = Math.max(1, midia.getDuracaoTotalMinutos());
        int assistidoMinutos = perfil != null ? perfil.getMinutosAssistidos(midia.getId()) : 0;
        float progressoMidia = assistidoMinutos > 0 ? Math.min(1.0f, assistidoMinutos / (float) totalMinutos) : 0.0f;

        int recuoInferior = progressoMidia > 0f ? 14 : 6;
        g2.setColor(TemaCineTrinta.TEXTO_BRANCO);
        g2.setFont(TemaCineTrinta.FONTE_CARTAO_TITULO);
        String tituloRecortado = TemaCineTrinta.truncarTexto(midia.getTitulo(), g2.getFontMetrics(), largura - 54);
        g2.drawString(tituloRecortado, x + 12, y + altura - 34 - recuoInferior);

        boolean exibirProgresso = progressoMidia > 0f;
        boolean possuiAvaliacao = midia.getMediaAvaliacoes() > 0.0;
        g2.setColor(exibirProgresso ? new Color(210, 212, 220) : (possuiAvaliacao ? TemaCineTrinta.VERDE_DESTAQUE : TemaCineTrinta.TEXTO_CINZA));
        g2.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        String textoSub = exibirProgresso
            ? Math.round(progressoMidia * 100) + "% assistido"
            : TemaCineTrinta.obterSeloAvaliacaoMidia(midia);
        g2.drawString(TemaCineTrinta.truncarTexto(textoSub, g2.getFontMetrics(), largura - 54), x + 12, y + altura - 18 - recuoInferior);

        g2.setColor(TemaCineTrinta.TEXTO_SUAVE);
        g2.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        String metadados = (!exibirProgresso && !possuiAvaliacao)
            ? midia.getTipoMidia() + " • " + midia.getGenero().getDescricao()
            : midia.getAnoLancamento() + " • " + midia.getTipoMidia() + " • " + midia.getGenero().getDescricao();
        g2.drawString(TemaCineTrinta.truncarTexto(metadados, g2.getFontMetrics(), largura - 54), x + 12, y + altura - 3 - recuoInferior);

        boolean salvoNaLista = perfil != null && perfil.getMinhaListaFavoritos().contains(midia);
        int tamanhoLista = 28;
        int lx = x + largura - tamanhoLista - 10;
        int ly = y + altura - tamanhoLista - (progressoMidia > 0f ? 16 : 10);
        limitesBotaoLista.setBounds(lx - 2, ly - 2, tamanhoLista + 4, tamanhoLista + 4);

        float visibilidadeBotao = salvoNaLista ? Math.max(0.75f, progressoHover) : Math.max(0.28f, progressoHover);
        Color preenchimentoBotao = salvoNaLista
            ? new Color(36, 155, 82, Math.round(230 * visibilidadeBotao))
            : new Color(24, 24, 28, Math.round(220 * visibilidadeBotao));
        if (botaoListaSobreposto) {
            preenchimentoBotao = salvoNaLista ? new Color(48, 185, 100) : TemaCineTrinta.VERMELHO_MARCA;
        }
        g2.setColor(preenchimentoBotao);
        g2.fillOval(lx, ly, tamanhoLista, tamanhoLista);

        g2.setColor(new Color(255, 255, 255, Math.round(230 * (botaoListaSobreposto ? 1.0f : visibilidadeBotao))));
        g2.setStroke(TemaCineTrinta.TRACO_1_5);
        g2.drawOval(lx, ly, tamanhoLista, tamanhoLista);

        g2.setStroke(TemaCineTrinta.TRACO_2_ARREDONDADO);
        int cx = lx + tamanhoLista / 2;
        int cy = ly + tamanhoLista / 2;
        if (salvoNaLista) {
            g2.drawLine(cx - 5, cy, cx - 1, cy + 4);
            g2.drawLine(cx - 1, cy + 4, cx + 6, cy - 4);
        } else {
            g2.drawLine(cx - 5, cy, cx + 5, cy);
            g2.drawLine(cx, cy - 5, cx, cy + 5);
        }

        if (progressoMidia > 0f) {
            int alturaBarra = 4;
            int barraY = y + altura - alturaBarra;
            g2.setColor(new Color(70, 70, 78, 220));
            g2.fillRect(x, barraY, largura, alturaBarra);
            g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
            g2.fillRect(x, barraY, Math.round(largura * Math.min(1.0f, progressoMidia)), alturaBarra);
        }

        g2.setClip(recorteAnterior);
        if (progressoHover > 0.01f) {
            g2.setColor(new Color(255, 255, 255, Math.round(205 * progressoHover)));
            g2.setStroke(TemaCineTrinta.TRACO_1_8);
            g2.draw(formaCartao);
        }
    }
}
