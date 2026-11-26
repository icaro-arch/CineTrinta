// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.FavoritoDuplicadoException;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.CarregadorImagemAssincrono;
import br.ufc.cinetrinta.ui.componentes.GerenciadorLayoutQuebra;
import br.ufc.cinetrinta.ui.componentes.RenderizadorArteProcedural;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta.PainelRolavel;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Diálogo de Detalhes da Mídia: sinopse, episódios (Séries), Favoritos (RN03) e Avaliações 1-5 estrelas (RN03).
 */
public class DialogoDetalhesMidia extends JDialog {

    @FunctionalInterface
    public interface ManipuladorReproducao {
        void reproduzir(Midia midia, int indiceTemporada, int indiceEpisodio);
    }

    private final Midia midia;
    private final Perfil perfilAtivo;
    private final ServicoAvaliacaoEFavoritos servicoEngajamento;
    private final CarregadorImagemAssincrono carregadorImagens;
    private final ManipuladorReproducao manipuladorReproducao;
    private final Runnable aoAlterarEstado;

    private JLabel rotuloResumoNota;

    public DialogoDetalhesMidia(
        Window proprietario,
        Midia midia,
        Perfil perfilAtivo,
        ServicoAvaliacaoEFavoritos servicoEngajamento,
        CarregadorImagemAssincrono carregadorImagens,
        ManipuladorReproducao manipuladorReproducao,
        Runnable aoAlterarEstado
    ) {
        super(proprietario, midia.getTitulo(), Dialog.ModalityType.APPLICATION_MODAL);
        this.midia = midia;
        this.perfilAtivo = perfilAtivo;
        this.servicoEngajamento = servicoEngajamento;
        this.carregadorImagens = carregadorImagens;
        this.manipuladorReproducao = manipuladorReproducao;
        this.aoAlterarEstado = aoAlterarEstado;

        setUndecorated(true);
        Dimension tamanhoJanela = proprietario != null ? proprietario.getSize() : new Dimension(1280, 840);
        int larguraModal = Math.min(980, Math.max(720, tamanhoJanela.width - 90));
        int alturaModal = Math.min(760, Math.max(540, tamanhoJanela.height - 60));
        setSize(larguraModal, alturaModal);
        setLocationRelativeTo(proprietario);

        if (carregadorImagens != null && midia.getCaminhoPoster() != null && !midia.getCaminhoPoster().isEmpty()) {
            carregadorImagens.solicitarImagem(midia.getCaminhoPoster(), this::repaint);
        }

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(new Color(19, 19, 24));
        raiz.setBorder(BorderFactory.createLineBorder(new Color(74, 76, 90), 1));

        PainelRolavel conteudoRolavel = new PainelRolavel();
        conteudoRolavel.setLayout(new BorderLayout());
        conteudoRolavel.setBackground(new Color(19, 19, 24));
        conteudoRolavel.add(construirBanner(larguraModal), BorderLayout.NORTH);
        conteudoRolavel.add(construirCorpo(), BorderLayout.CENTER);

        JScrollPane painelRolagem = new JScrollPane(conteudoRolavel);
        TemaCineTrinta.configurarRolagemVertical(painelRolagem, new Color(19, 19, 24), 22);

        raiz.add(painelRolagem, BorderLayout.CENTER);
        raiz.registerKeyboardAction(
            evento -> fecharENotificar(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                if (aoAlterarEstado != null) {
                    aoAlterarEstado.run();
                }
            }
        });

        setContentPane(raiz);
    }

    private void fecharENotificar() {
        dispose();
        if (aoAlterarEstado != null) {
            aoAlterarEstado.run();
        }
    }

    private JPanel construirBanner(int larguraModal) {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                BufferedImage img = carregadorImagens != null ? carregadorImagens.obterSePronta(midia.getCaminhoPoster()) : null;
                if (img != null) {
                    RenderizadorArteProcedural.desenharImagemPreenchida(g2, img, 0, 0, getWidth(), getHeight());
                } else {
                    RenderizadorArteProcedural.pintarArtePosterDireto(g2, midia, 0, 0, getWidth(), getHeight());
                }
                GradientPaint sombra = new GradientPaint(
                    0, 30, new Color(19, 19, 24, 50),
                    0, getHeight(), new Color(19, 19, 24, 255)
                );
                g2.setPaint(sombra);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(larguraModal, 236));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 236));
        banner.setBorder(new EmptyBorder(18, 30, 18, 22));

        JPanel topoBanner = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topoBanner.setOpaque(false);
        topoBanner.add(TemaCineTrinta.criarBotaoFecharCircular(this::fecharENotificar));

        JPanel baseBanner = new JPanel();
        baseBanner.setLayout(new BoxLayout(baseBanner, BoxLayout.Y_AXIS));
        baseBanner.setOpaque(false);

        JLabel etiquetaModal = new JLabel(
            midia.getTipoMidia().toUpperCase(Locale.ROOT)
                + "   •   "
                + midia.getGenero().getDescricao().toUpperCase(Locale.ROOT)
        );
        etiquetaModal.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        etiquetaModal.setForeground(TemaCineTrinta.VERMELHO_MARCA);
        etiquetaModal.setAlignmentX(Component.LEFT_ALIGNMENT);

        String tituloTexto = midia.getTitulo() != null ? midia.getTitulo() : "";
        int tamanhoTexto = tituloTexto.length();
        int tamanhoFonte = tamanhoTexto <= 26 ? 34 : (tamanhoTexto <= 40 ? 26 : 21);
        JLabel rotuloTituloModal = new JLabel(tituloTexto);
        rotuloTituloModal.setFont(new Font("SansSerif", Font.BOLD, tamanhoFonte));
        rotuloTituloModal.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTituloModal.setAlignmentX(Component.LEFT_ALIGNMENT);

        baseBanner.add(etiquetaModal);
        baseBanner.add(Box.createRigidArea(new Dimension(0, 4)));
        baseBanner.add(rotuloTituloModal);

        banner.add(topoBanner, BorderLayout.NORTH);
        banner.add(baseBanner, BorderLayout.SOUTH);
        return banner;
    }

    private JPanel construirCorpo() {
        JPanel corpo = new JPanel();
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        corpo.setBackground(new Color(19, 19, 24));
        corpo.setBorder(new EmptyBorder(10, 30, 28, 30));

        JPanel linhaMetadados = new JPanel(new GerenciadorLayoutQuebra(FlowLayout.LEFT, 10, 4));
        linhaMetadados.setOpaque(false);
        linhaMetadados.setAlignmentX(Component.LEFT_ALIGNMENT);

        rotuloResumoNota = new JLabel(SecaoAvaliacoesMidia.construirResumoAvaliacoes(midia, servicoEngajamento));
        rotuloResumoNota.setFont(TemaCineTrinta.FONTE_NAVEGACAO_NEGRITO);
        rotuloResumoNota.setForeground(TemaCineTrinta.VERDE_DESTAQUE);

        JLabel rotuloAno = new JLabel(midia.getAnoLancamento() + "  •  " + TemaCineTrinta.obterRotuloDuracaoMidia(midia));
        rotuloAno.setFont(TemaCineTrinta.FONTE_NAVEGACAO_NORMAL);
        rotuloAno.setForeground(TemaCineTrinta.TEXTO_CINZA);

        String rotulo = midia.getClassificacao() != null ? midia.getClassificacao().getRotulo() : "L";
        JLabel seloIdade = new JLabel(" " + rotulo + " ");
        seloIdade.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        seloIdade.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        seloIdade.setOpaque(true);
        seloIdade.setBackground(TemaCineTrinta.FUNDO_ELEVADO);
        seloIdade.setBorder(BorderFactory.createLineBorder(TemaCineTrinta.obterCorClassificacao(midia.getClassificacao()), 1));

        JLabel seloGenero = new JLabel(" " + midia.getGenero().getDescricao() + " ");
        seloGenero.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        seloGenero.setForeground(TemaCineTrinta.TEXTO_CINZA);
        seloGenero.setOpaque(true);
        seloGenero.setBackground(new Color(38, 40, 48));
        seloGenero.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        linhaMetadados.add(rotuloResumoNota);
        linhaMetadados.add(rotuloAno);
        linhaMetadados.add(seloIdade);
        linhaMetadados.add(seloGenero);

        if (perfilAtivo != null && !perfilAtivo.podeAcessarMidia(midia)) {
            JLabel avisoKids = new JLabel(" BLOQUEADO NO PERFIL KIDS (RN02) ");
            avisoKids.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
            avisoKids.setForeground(Color.WHITE);
            avisoKids.setOpaque(true);
            avisoKids.setBackground(TemaCineTrinta.VERMELHO_MARCA);
            avisoKids.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            linhaMetadados.add(avisoKids);
        }

        JPanel linhaAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        linhaAcoes.setOpaque(false);
        linhaAcoes.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoEstilizado botaoAssistir = new BotaoEstilizado("Assistir", Color.WHITE, Color.BLACK, BotaoEstilizado.TipoIcone.REPRODUZIR);
        botaoAssistir.addActionListener(evento -> {
            dispose();
            if (manipuladorReproducao != null) {
                manipuladorReproducao.reproduzir(midia, -1, -1);
            }
        });

        boolean salvo = perfilAtivo != null && perfilAtivo.getMinhaListaFavoritos().contains(midia);
        BotaoEstilizado botaoLista = new BotaoEstilizado(
            salvo ? "Na Minha Lista" : "Minha Lista",
            new Color(54, 54, 64),
            Color.WHITE,
            salvo ? BotaoEstilizado.TipoIcone.CONFIRMADO : BotaoEstilizado.TipoIcone.ADICIONAR
        );
        botaoLista.addActionListener(evento -> {
            if (perfilAtivo == null) return;
            if (perfilAtivo.getMinhaListaFavoritos().contains(midia)) {
                servicoEngajamento.removerDosFavoritos(perfilAtivo, midia);
            } else {
                try {
                    servicoEngajamento.adicionarAosFavoritos(perfilAtivo, midia);
                } catch (FavoritoDuplicadoException ex) {
                    AlertasInterface.exibirErro(this, "Minha Lista (RN03)", ex.getMessage());
                }
            }
            boolean agoraSalvo = perfilAtivo.getMinhaListaFavoritos().contains(midia);
            botaoLista.setText(agoraSalvo ? "Na Minha Lista" : "Minha Lista");
            botaoLista.definirTipoIcone(agoraSalvo ? BotaoEstilizado.TipoIcone.CONFIRMADO : BotaoEstilizado.TipoIcone.ADICIONAR);
            if (aoAlterarEstado != null) {
                aoAlterarEstado.run();
            }
        });

        linhaAcoes.add(botaoAssistir);
        linhaAcoes.add(botaoLista);

        JTextArea areaSinopse = new JTextArea(midia.getSinopse());
        areaSinopse.setEditable(false);
        areaSinopse.setFocusable(false);
        areaSinopse.setOpaque(false);
        areaSinopse.setLineWrap(true);
        areaSinopse.setWrapStyleWord(true);
        areaSinopse.setFont(new Font("SansSerif", Font.PLAIN, 15));
        areaSinopse.setForeground(new Color(224, 226, 234));
        areaSinopse.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloCriacao = new JLabel(TemaCineTrinta.obterRotuloAutoriaMidia(midia));
        rotuloCriacao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        rotuloCriacao.setForeground(TemaCineTrinta.TEXTO_CINZA);
        rotuloCriacao.setAlignmentX(Component.LEFT_ALIGNMENT);

        corpo.add(linhaMetadados);
        corpo.add(Box.createRigidArea(new Dimension(0, 14)));
        corpo.add(linhaAcoes);
        corpo.add(Box.createRigidArea(new Dimension(0, 16)));
        corpo.add(areaSinopse);
        corpo.add(Box.createRigidArea(new Dimension(0, 10)));
        corpo.add(rotuloCriacao);

        if (midia instanceof Serie serie) {
            corpo.add(Box.createRigidArea(new Dimension(0, 24)));
            corpo.add(new SecaoTemporadasMidia(serie, perfilAtivo, manipuladorReproducao, this::dispose));
        }

        corpo.add(Box.createRigidArea(new Dimension(0, 26)));
        corpo.add(new SecaoAvaliacoesMidia(
            this,
            midia,
            perfilAtivo,
            servicoEngajamento,
            resumo -> rotuloResumoNota.setText(resumo),
            aoAlterarEstado
        ));

        return corpo;
    }
}
