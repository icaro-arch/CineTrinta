// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Banner rotativo em destaque na vitrine do catálogo.
 */
public class PainelDestaque extends JPanel {

    private static final double DURACAO_SLIDE_SEG = 8.0;

    private final List<Midia> itensDestaque = new ArrayList<>();
    private final CarregadorImagemAssincrono carregadorImagens;
    private final Supplier<Perfil> fornecedorPerfil;
    private final Supplier<Boolean> fornecedorModalAberto;
    private final Supplier<Float> fornecedorBrilho;
    private final Consumer<Midia> aoReproduzir;
    private final Consumer<Midia> aoAlternarMinhaLista;
    private final Consumer<Midia> aoAbrirDetalhes;

    private int indiceAtivo = 0;
    private double tempoDecorridoSlideSeg = 0.0;
    private double faseAmbiente = 0.0;
    private boolean mouseSobreposto = false;

    private BufferedImage capturaAnterior;
    private float opacidadeTransicao = 1.0f;

    private final Timer temporizadorAnimacao;
    private final RenderizadorArteProcedural.Particula[] particulasAmbiente = RenderizadorArteProcedural.criarParticulas(22);

    private final JLabel rotuloEtiqueta = new JLabel();
    private final JLabel rotuloTitulo = new JLabel();
    private final JLabel rotuloMetadados = new JLabel();
    private final JTextArea areaSinopse = new JTextArea();
    private final BotaoEstilizado botaoAssistir = new BotaoEstilizado("Assistir", Color.WHITE, Color.BLACK, BotaoEstilizado.TipoIcone.REPRODUZIR);
    private final BotaoEstilizado botaoLista = new BotaoEstilizado("Minha Lista", new Color(72, 72, 82, 200), Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
    private final BotaoEstilizado botaoDetalhes = new BotaoEstilizado("Mais informações", new Color(108, 108, 118, 190), Color.WHITE, BotaoEstilizado.TipoIcone.INFORMACAO);
    private final JLabel seloClassificacao = new JLabel("", SwingConstants.CENTER);
    private final IndicadoresSlide indicadores;

    public PainelDestaque(
        List<Midia> itensIniciais,
        CarregadorImagemAssincrono carregadorImagens,
        Supplier<Perfil> fornecedorPerfil,
        Supplier<Boolean> fornecedorModalAberto,
        Supplier<Float> fornecedorBrilho,
        Consumer<Midia> aoReproduzir,
        Consumer<Midia> aoAlternarMinhaLista,
        Consumer<Midia> aoAbrirDetalhes
    ) {
        this.carregadorImagens = carregadorImagens;
        this.fornecedorPerfil = fornecedorPerfil;
        this.fornecedorModalAberto = fornecedorModalAberto;
        this.fornecedorBrilho = fornecedorBrilho;
        this.aoReproduzir = aoReproduzir;
        this.aoAlternarMinhaLista = aoAlternarMinhaLista;
        this.aoAbrirDetalhes = aoAbrirDetalhes;
        if (itensIniciais != null) {
            this.itensDestaque.addAll(itensIniciais);
        }

        setLayout(new BorderLayout());
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(920, 445));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 445));
        setBorder(new EmptyBorder(46, 48, 32, 48));

        JPanel painelInfo = new JPanel();
        painelInfo.setLayout(new BoxLayout(painelInfo, BoxLayout.Y_AXIS));
        painelInfo.setOpaque(false);

        JPanel linhaEtiqueta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linhaEtiqueta.setOpaque(false);
        linhaEtiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel barraDestaque = new JPanel();
        barraDestaque.setBackground(TemaCineTrinta.VERMELHO_MARCA);
        barraDestaque.setPreferredSize(new Dimension(4, 16));

        rotuloEtiqueta.setFont(TemaCineTrinta.FONTE_AVISO_13);
        rotuloEtiqueta.setForeground(new Color(230, 232, 238));
        linhaEtiqueta.add(barraDestaque);
        linhaEtiqueta.add(rotuloEtiqueta);

        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 46));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        rotuloMetadados.setFont(TemaCineTrinta.FONTE_NAVEGACAO_NEGRITO);
        rotuloMetadados.setForeground(TemaCineTrinta.VERDE_DESTAQUE);
        rotuloMetadados.setAlignmentX(Component.LEFT_ALIGNMENT);

        areaSinopse.setEditable(false);
        areaSinopse.setFocusable(false);
        areaSinopse.setOpaque(false);
        areaSinopse.setLineWrap(true);
        areaSinopse.setWrapStyleWord(true);
        areaSinopse.setFont(new Font("SansSerif", Font.PLAIN, 15));
        areaSinopse.setForeground(new Color(224, 226, 234));
        areaSinopse.setMaximumSize(new Dimension(560, 82));
        areaSinopse.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel botoes = new JPanel(new GerenciadorLayoutQuebra(FlowLayout.LEFT, 12, 6));
        botoes.setOpaque(false);
        botoes.setAlignmentX(Component.LEFT_ALIGNMENT);

        botaoAssistir.addActionListener(evento -> {
            Midia atual = obterItemAtual();
            if (atual != null && this.aoReproduzir != null) {
                this.aoReproduzir.accept(atual);
            }
        });
        botaoLista.addActionListener(evento -> {
            Midia atual = obterItemAtual();
            if (atual != null && this.aoAlternarMinhaLista != null) {
                this.aoAlternarMinhaLista.accept(atual);
            }
        });
        botaoDetalhes.addActionListener(evento -> {
            Midia atual = obterItemAtual();
            if (atual != null && this.aoAbrirDetalhes != null) {
                this.aoAbrirDetalhes.accept(atual);
            }
        });

        botoes.add(botaoAssistir);
        botoes.add(botaoLista);
        botoes.add(botaoDetalhes);

        painelInfo.add(linhaEtiqueta);
        painelInfo.add(Box.createRigidArea(new Dimension(0, 10)));
        painelInfo.add(rotuloTitulo);
        painelInfo.add(Box.createRigidArea(new Dimension(0, 10)));
        painelInfo.add(rotuloMetadados);
        painelInfo.add(Box.createRigidArea(new Dimension(0, 14)));
        painelInfo.add(areaSinopse);
        painelInfo.add(Box.createRigidArea(new Dimension(0, 22)));
        painelInfo.add(botoes);

        JPanel pilhaDireitaInferior = new JPanel();
        pilhaDireitaInferior.setLayout(new BoxLayout(pilhaDireitaInferior, BoxLayout.Y_AXIS));
        pilhaDireitaInferior.setOpaque(false);

        JPanel ferramentasDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        ferramentasDireita.setOpaque(false);

        seloClassificacao.setFont(TemaCineTrinta.FONTE_AVISO_13);
        seloClassificacao.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        seloClassificacao.setOpaque(true);
        seloClassificacao.setBackground(new Color(22, 22, 28, 210));
        seloClassificacao.setPreferredSize(new Dimension(52, 32));
        ferramentasDireita.add(seloClassificacao);

        indicadores = new IndicadoresSlide();

        JPanel conteinerLeste = new JPanel(new BorderLayout());
        conteinerLeste.setOpaque(false);
        pilhaDireitaInferior.add(ferramentasDireita);
        pilhaDireitaInferior.add(Box.createRigidArea(new Dimension(0, 14)));
        pilhaDireitaInferior.add(indicadores);
        conteinerLeste.add(pilhaDireitaInferior, BorderLayout.SOUTH);

        add(painelInfo, BorderLayout.CENTER);
        add(conteinerLeste, BorderLayout.EAST);

        MouseAdapter observadorHover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evento) {
                mouseSobreposto = true;
            }

            @Override
            public void mouseExited(MouseEvent evento) {
                Point ponto = SwingUtilities.convertPoint(evento.getComponent(), evento.getPoint(), PainelDestaque.this);
                if (!PainelDestaque.this.contains(ponto)) {
                    mouseSobreposto = false;
                }
            }
        };
        vincularHoverRecursivamente(this, observadorHover);

        temporizadorAnimacao = new Timer(16, evento -> aoAtualizarQuadro());
        if (!itensDestaque.isEmpty()) {
            aplicarConteudoSlide(0, false);
        }
    }

    public void definirItensDestaque(List<Midia> itens) {
        itensDestaque.clear();
        if (itens != null) {
            itensDestaque.addAll(itens);
        }
        if (indiceAtivo >= itensDestaque.size()) {
            indiceAtivo = 0;
        }
        if (!itensDestaque.isEmpty()) {
            aplicarConteudoSlide(indiceAtivo, true);
        }
    }

    private void vincularHoverRecursivamente(Component componente, MouseAdapter observador) {
        componente.addMouseListener(observador);
        if (componente instanceof Container conteiner) {
            for (Component filho : conteiner.getComponents()) {
                vincularHoverRecursivamente(filho, observador);
            }
        }
    }

    public Midia obterItemAtual() {
        if (itensDestaque.isEmpty()) {
            return null;
        }
        return itensDestaque.get(indiceAtivo % itensDestaque.size());
    }

    public void iniciarTemporizadoresSeNecessario() {
        if (!temporizadorAnimacao.isRunning() && !itensDestaque.isEmpty()) {
            temporizadorAnimacao.start();
        }
    }

    public void pararTemporizadores() {
        temporizadorAnimacao.stop();
    }

    @Override
    public void removeNotify() {
        pararTemporizadores();
        super.removeNotify();
    }

    public void sincronizarBotoesSlideAtual() {
        Midia atual = obterItemAtual();
        if (atual == null) {
            return;
        }
        Perfil perfil = fornecedorPerfil != null ? fornecedorPerfil.get() : null;
        boolean salvo = perfil != null && perfil.getMinhaListaFavoritos().contains(atual);
        botaoLista.setText(salvo ? "Na Minha Lista" : "Minha Lista");
        botaoLista.definirTipoIcone(salvo ? BotaoEstilizado.TipoIcone.CONFIRMADO : BotaoEstilizado.TipoIcone.ADICIONAR);
    }

    private void alternarParaSlide(int proximoIndice) {
        if (itensDestaque.isEmpty() || proximoIndice == indiceAtivo) {
            return;
        }
        if (getWidth() > 0 && getHeight() > 0) {
            capturaAnterior = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D gc = capturaAnterior.createGraphics();
            paint(gc);
            gc.dispose();
            opacidadeTransicao = 0.0f;
        }
        indiceAtivo = proximoIndice;
        tempoDecorridoSlideSeg = 0.0;
        aplicarConteudoSlide(indiceAtivo, true);
    }

    private void aplicarConteudoSlide(int indice, boolean atualizarBotaoLista) {
        if (itensDestaque.isEmpty()) {
            return;
        }
        Midia midia = itensDestaque.get(indice % itensDestaque.size());
        if (midia instanceof Serie) {
            rotuloEtiqueta.setText("EM DESTAQUE  •  SÉRIE");
        } else if (midia instanceof Documentario) {
            rotuloEtiqueta.setText("EM DESTAQUE  •  DOCUMENTÁRIO");
        } else {
            rotuloEtiqueta.setText("EM DESTAQUE  •  FILME");
        }
        String tituloMaiusculo = midia.getTitulo().toUpperCase(Locale.ROOT);
        int tamanhoTitulo = tituloMaiusculo.length();
        int tamanhoFonte = tamanhoTitulo <= 22 ? 42 : (tamanhoTitulo <= 34 ? 32 : 24);
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, tamanhoFonte));
        rotuloTitulo.setText(tituloMaiusculo);

        String prefixoNota = midia.getMediaAvaliacoes() > 0.0
            ? String.format(Locale.US, "★ %.1f   •   ", midia.getMediaAvaliacoes())
            : "";
        rotuloMetadados.setForeground(midia.getMediaAvaliacoes() > 0.0 ? TemaCineTrinta.VERDE_DESTAQUE : TemaCineTrinta.TEXTO_CINZA);
        rotuloMetadados.setText(
            prefixoNota + midia.getAnoLancamento()
                + "   •   " + TemaCineTrinta.obterRotuloDuracaoMidia(midia)
                + "   •   " + midia.getGenero().getDescricao()
        );
        areaSinopse.setText(midia.getSinopse());
        String rotuloIdade = midia.getClassificacao() != null ? midia.getClassificacao().getRotulo() : "L";
        seloClassificacao.setText(rotuloIdade);
        seloClassificacao.setBorder(BorderFactory.createMatteBorder(
            0, 3, 0, 0, TemaCineTrinta.obterCorClassificacao(midia.getClassificacao())
        ));
        if (carregadorImagens != null && midia.getCaminhoPoster() != null && !midia.getCaminhoPoster().isEmpty()) {
            carregadorImagens.solicitarImagem(midia.getCaminhoPoster(), this::repaint);
        }
        if (atualizarBotaoLista) {
            sincronizarBotoesSlideAtual();
        } else {
            Perfil perfil = fornecedorPerfil != null ? fornecedorPerfil.get() : null;
            boolean salvo = perfil != null && perfil.getMinhaListaFavoritos().contains(midia);
            botaoLista.setText(salvo ? "Na Minha Lista" : "Minha Lista");
            botaoLista.definirTipoIcone(salvo ? BotaoEstilizado.TipoIcone.CONFIRMADO : BotaoEstilizado.TipoIcone.ADICIONAR);
        }
        revalidate();
        repaint();
    }

    private void aoAtualizarQuadro() {
        if (!isShowing() || itensDestaque.isEmpty()) {
            return;
        }
        faseAmbiente += 0.016;

        for (RenderizadorArteProcedural.Particula particula : particulasAmbiente) {
            particula.x += particula.velocidadeX * 0.016f;
            particula.y += particula.velocidadeY * 0.016f;
            if (particula.x < -0.05f) particula.x = 1.05f;
            if (particula.x > 1.05f) particula.x = -0.05f;
            if (particula.y < -0.05f) particula.y = 1.05f;
            if (particula.y > 1.05f) particula.y = -0.05f;
        }

        if (opacidadeTransicao < 1.0f) {
            opacidadeTransicao = Math.min(1.0f, opacidadeTransicao + 0.032f);
            if (opacidadeTransicao >= 1.0f) {
                capturaAnterior = null;
            }
        }

        boolean modalAberto = fornecedorModalAberto != null && Boolean.TRUE.equals(fornecedorModalAberto.get());
        if (!mouseSobreposto && !modalAberto && itensDestaque.size() > 1) {
            tempoDecorridoSlideSeg += 0.016;
            if (tempoDecorridoSlideSeg >= DURACAO_SLIDE_SEG) {
                alternarParaSlide((indiceAtivo + 1) % itensDestaque.size());
            }
        }

        indicadores.repaint();
        repaint();
    }

    @Override
    public void paint(Graphics graficos) {
        super.paint(graficos);
        if (capturaAnterior != null && opacidadeTransicao < 1.0f) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f - opacidadeTransicao));
            g2.drawImage(capturaAnterior, 0, 0, null);
            g2.dispose();
        }
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g2 = (Graphics2D) graficos.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int largura = getWidth();
        int altura = getHeight();
        Midia item = obterItemAtual();
        if (item == null) {
            g2.setColor(TemaCineTrinta.FUNDO_ESCURO);
            g2.fillRect(0, 0, largura, altura);
            g2.dispose();
            return;
        }

        Color primaria = TemaCineTrinta.obterCorPrimaria(item);
        Color secundaria = TemaCineTrinta.obterCorSecundaria(item);

        LinearGradientPaint gradienteBase = new LinearGradientPaint(
            0, 0, largura, altura,
            new float[]{0.0f, 0.55f, 1.0f},
            new Color[]{primaria.darker(), TemaCineTrinta.misturarCores(primaria, secundaria, 0.65f), TemaCineTrinta.FUNDO_ESCURO}
        );
        g2.setPaint(gradienteBase);
        g2.fillRect(0, 0, largura, altura);

        BufferedImage fundoLocal = carregadorImagens != null ? carregadorImagens.obterSePronta(item.getCaminhoPoster()) : null;
        if (fundoLocal != null) {
            int altDesenho = Math.max(100, altura - 24);
            int largDesenho = Math.min(largura / 2, Math.max(160, Math.round(altDesenho * (fundoLocal.getWidth() / (float) Math.max(1, fundoLocal.getHeight())))));
            RenderizadorArteProcedural.desenharImagemPreenchida(g2, fundoLocal, largura - largDesenho - 36, 12, largDesenho, altDesenho);
        } else {
            float pulsoX = largura * (0.76f + 0.03f * (float) Math.cos(faseAmbiente * 0.7));
            float pulsoY = altura * (0.44f + 0.04f * (float) Math.sin(faseAmbiente * 0.5));
            RadialGradientPaint holofote = new RadialGradientPaint(
                pulsoX, pulsoY, Math.max(240, largura * 0.40f),
                new float[]{0.0f, 0.6f, 1.0f},
                new Color[]{
                    new Color(primaria.getRed(), primaria.getGreen(), primaria.getBlue(), 110),
                    new Color(TemaCineTrinta.VERMELHO_MARCA.getRed(), TemaCineTrinta.VERMELHO_MARCA.getGreen(), TemaCineTrinta.VERMELHO_MARCA.getBlue(), 34),
                    new Color(16, 16, 20, 0)
                }
            );
            g2.setPaint(holofote);
            g2.fillRect(0, 0, largura, altura);

            for (int indiceOnda = 0; indiceOnda < 3; indiceOnda++) {
                Path2D onda = new Path2D.Float();
                double baseY = altura * (0.48 + indiceOnda * 0.14);
                onda.moveTo(0, altura);
                for (int px = 0; px <= largura + 24; px += 24) {
                    double py = baseY + Math.sin(px * 0.005 + faseAmbiente * (0.9 + indiceOnda * 0.35)) * (16 + indiceOnda * 6);
                    onda.lineTo(px, py);
                }
                onda.lineTo(largura, altura);
                onda.closePath();
                g2.setColor(new Color(255, 255, 255, 10 - indiceOnda * 2));
                g2.fill(onda);
            }

            for (RenderizadorArteProcedural.Particula p : particulasAmbiente) {
                int px = Math.round(p.x * largura);
                int py = Math.round(p.y * altura);
                int raio = Math.round(p.tamanho);
                g2.setColor(new Color(255, 255, 255, p.opacidade));
                g2.fillOval(px - raio, py - raio, raio * 2, raio * 2);
            }

            int centroArtX = (int) (largura * 0.78);
            int centroArtY = (int) (altura * 0.44);
            g2.setStroke(TemaCineTrinta.TRACO_1_8);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawOval(centroArtX - 190, centroArtY - 190, 380, 380);
            g2.setColor(new Color(TemaCineTrinta.VERMELHO_MARCA.getRed(), TemaCineTrinta.VERMELHO_MARCA.getGreen(), TemaCineTrinta.VERMELHO_MARCA.getBlue(), 75));
            g2.drawOval(centroArtX - 130, centroArtY - 130, 260, 260);

            Graphics2D gCartao = (Graphics2D) g2.create();
            gCartao.rotate(Math.toRadians(-10 + Math.sin(faseAmbiente * 0.6) * 1.5), centroArtX, centroArtY);
            gCartao.setColor(new Color(255, 255, 255, 14));
            gCartao.fillRoundRect(centroArtX - 120, centroArtY - 80, 230, 150, 18, 18);
            gCartao.setColor(new Color(255, 255, 255, 36));
            gCartao.drawRoundRect(centroArtX - 120, centroArtY - 80, 230, 150, 18, 18);
            gCartao.setColor(new Color(229, 9, 20, 170));
            gCartao.fillRoundRect(centroArtX - 100, centroArtY - 56, 56, 8, 4, 4);
            gCartao.setColor(new Color(255, 255, 255, 42));
            gCartao.fillRoundRect(centroArtX - 100, centroArtY - 34, 155, 10, 5, 5);
            gCartao.fillRoundRect(centroArtX - 100, centroArtY - 16, 115, 10, 5, 5);
            gCartao.dispose();

            if (carregadorImagens != null && carregadorImagens.estaCarregando(item.getCaminhoPoster())) {
                float brilho = fornecedorBrilho != null ? fornecedorBrilho.get() : 0.0f;
                CarregadorImagemAssincrono.pintarBrilhoDeslizante(g2, 0, 0, largura, altura, brilho, 14);
            }
        }

        GradientPaint sombraEsquerda = new GradientPaint(
            0, 0, new Color(16, 16, 20, 228),
            largura * 0.66f, 0, new Color(16, 16, 20, 0)
        );
        g2.setPaint(sombraEsquerda);
        g2.fillRect(0, 0, largura, altura);

        GradientPaint sombraBase = new GradientPaint(
            0, altura - 140, new Color(16, 16, 20, 0),
            0, altura, TemaCineTrinta.FUNDO_ESCURO
        );
        g2.setPaint(sombraBase);
        g2.fillRect(0, altura - 140, largura, 140);

        g2.dispose();
    }

    private final class IndicadoresSlide extends JPanel {
        IndicadoresSlide() {
            setPreferredSize(new Dimension(176, 18));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent evento) {
                    int total = itensDestaque.size();
                    if (total <= 0) return;
                    int larguraBarra = 48;
                    int espaco = 10;
                    int inicioX = getWidth() - (total * larguraBarra + (total - 1) * espaco);
                    for (int i = 0; i < total; i++) {
                        int bx = inicioX + i * (larguraBarra + espaco);
                        if (evento.getX() >= bx - 4 && evento.getX() <= bx + larguraBarra + 4) {
                            alternarParaSlide(i);
                            break;
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int total = itensDestaque.size();
            int larguraBarra = 48;
            int alturaBarra = 5;
            int espaco = 10;
            int inicioX = getWidth() - (total * larguraBarra + (total - 1) * espaco);
            int y = (getHeight() - alturaBarra) / 2;

            for (int i = 0; i < total; i++) {
                int bx = inicioX + i * (larguraBarra + espaco);
                g2.setColor(new Color(255, 255, 255, i == indiceAtivo ? 85 : 42));
                g2.fillRoundRect(bx, y, larguraBarra, alturaBarra, 4, 4);

                if (i == indiceAtivo) {
                    float proporcao = (float) Math.max(0.05, Math.min(1.0, tempoDecorridoSlideSeg / DURACAO_SLIDE_SEG));
                    g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                    g2.fillRoundRect(bx, y, Math.round(larguraBarra * proporcao), alturaBarra, 4, 4);
                }
            }
            g2.dispose();
        }
    }
}
