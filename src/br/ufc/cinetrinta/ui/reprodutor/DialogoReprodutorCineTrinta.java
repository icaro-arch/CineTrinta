// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.reprodutor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.player.EstadoPlayer;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.player.PlayerListener;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.reprodutor.ComponentesHudReprodutor.BarraLinhaTempo;
import br.ufc.cinetrinta.ui.reprodutor.ComponentesHudReprodutor.BotaoControleReprodutor;
import br.ufc.cinetrinta.ui.reprodutor.ComponentesHudReprodutor.ControleBarraVolume;
import br.ufc.cinetrinta.ui.reprodutor.ComponentesHudReprodutor.TelaCinemaAmbiente;
import br.ufc.cinetrinta.ui.reprodutor.ComponentesHudReprodutor.TipoIconeHud;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;

// reprodutor swing integrado ao motor de reproducao com vlc portatil embutido
public class DialogoReprodutorCineTrinta extends JDialog implements PlayerListener {

    private static final double[] VELOCIDADES_DISPONIVEIS = {0.75, 1.0, 1.25, 1.5, 2.0};
    private static final int DURACAO_DEMONSTRACAO_SEG = 90;

    private final MotorReproducao motor;
    private final TelaCinemaAmbiente telaCinema = new TelaCinemaAmbiente();
    private final JPanel barraSuperior = new JPanel(new BorderLayout(12, 0));
    private final JPanel pilhaInferior = new JPanel();

    private final JLabel rotuloTitulo = new JLabel();
    private final JLabel rotuloEpisodio = new JLabel();
    private final JLabel rotuloTempo = new JLabel("00:00 / 00:00");
    private final BotaoEstilizado botaoVelocidade = new BotaoEstilizado("1.0x", new Color(38, 40, 50), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
    private final BotaoEstilizado botaoAbrirExterno = new BotaoEstilizado("Abrir Vídeo Real", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.REPRODUZIR);
    private final BotaoEstilizado botaoProximoEpisodio = new BotaoEstilizado("Próximo Episódio →", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.REPRODUZIR);
    private final BarraLinhaTempo barraLinhaTempo;
    private final BotaoControleReprodutor botaoReproduzirPausar = new BotaoControleReprodutor(TipoIconeHud.PAUSAR, 44);
    private final ControleBarraVolume controleVolume;
    private final BotaoControleReprodutor botaoEpisodios = new BotaoControleReprodutor(TipoIconeHud.EPISODIOS, 36);

    private final Timer temporizadorAtualizacao;
    private Path arquivoLocalAtual;
    private MotorVlcEmbutido motorVlc;
    private boolean reproducaoEmbutidaAtiva = false;

    private int indiceVelocidade = 1;
    private boolean hudVisivel = true;
    private long ultimaAtividadeMs = System.currentTimeMillis();
    private double segundosSimulados = 0.0;
    private boolean telaCheia = false;
    private Rectangle limitesJanelaNormal;

    public DialogoReprodutorCineTrinta(Window proprietario, MotorReproducao motor) {
        super(proprietario, "CineTrinta Player", Dialog.ModalityType.APPLICATION_MODAL);
        this.motor = motor;
        this.barraLinhaTempo = new BarraLinhaTempo(this::buscarPorFracao);
        this.controleVolume = new ControleBarraVolume(this::aoAtualizarVolume, this::revelarHud);

        setUndecorated(true);
        setSize(1040, 620);
        setLocationRelativeTo(proprietario);
        setBackground(Color.BLACK);

        telaCinema.setBorder(new EmptyBorder(16, 22, 16, 22));
        construirHud();
        setContentPane(telaCinema);

        registrarAtividadeMouse(telaCinema);
        instalarInteracoes();
        motor.adicionarListener(this);
        carregarFonteMidiaAtual();

        temporizadorAtualizacao = new Timer(33, evento -> aoAtualizarTick());
        temporizadorAtualizacao.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                fecharReprodutor();
            }
        });
    }

    private void construirHud() {
        barraSuperior.setOpaque(false);

        JPanel barraSuperiorEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        barraSuperiorEsquerda.setOpaque(false);
        BotaoControleReprodutor botaoVoltar = new BotaoControleReprodutor(TipoIconeHud.VOLTAR, 40);
        botaoVoltar.addActionListener(evento -> fecharReprodutor());

        JPanel titulos = new JPanel();
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.setOpaque(false);
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloEpisodio.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        rotuloEpisodio.setForeground(TemaCineTrinta.TEXTO_CINZA);
        titulos.add(rotuloTitulo);
        titulos.add(rotuloEpisodio);

        barraSuperiorEsquerda.add(botaoVoltar);
        barraSuperiorEsquerda.add(titulos);

        JPanel barraSuperiorDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        barraSuperiorDireita.setOpaque(false);

        botaoAbrirExterno.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoAbrirExterno.setBorder(new EmptyBorder(7, 30, 7, 14));
        botaoAbrirExterno.setVisible(false);
        botaoAbrirExterno.addActionListener(evento -> {
            if (arquivoLocalAtual != null) {
                if (motor.getEstadoAtual() == EstadoPlayer.REPRODUZINDO) {
                    if (reproducaoEmbutidaAtiva && motorVlc != null) {
                        motorVlc.pausar();
                    }
                    motor.pausar();
                }
                abrirArquivoNoSistema(arquivoLocalAtual);
            }
        });

        barraSuperiorDireita.add(botaoAbrirExterno);
        barraSuperior.add(barraSuperiorEsquerda, BorderLayout.WEST);
        barraSuperior.add(barraSuperiorDireita, BorderLayout.EAST);

        pilhaInferior.setLayout(new BoxLayout(pilhaInferior, BoxLayout.Y_AXIS));
        pilhaInferior.setOpaque(false);

        JPanel linhaProximoEp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        linhaProximoEp.setOpaque(false);
        botaoProximoEpisodio.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoProximoEpisodio.setBorder(new EmptyBorder(7, 30, 7, 14));
        botaoProximoEpisodio.setVisible(false);
        botaoProximoEpisodio.addActionListener(evento -> {
            int[] proximo = motor.obterIndicesProximoEpisodio();
            if (proximo != null) {
                motor.selecionarEpisodio(proximo[0], proximo[1]);
            }
        });
        linhaProximoEp.add(botaoProximoEpisodio);

        JPanel linhaTempo = new JPanel(new BorderLayout(10, 0));
        linhaTempo.setOpaque(false);
        rotuloTempo.setFont(TemaCineTrinta.FONTE_TEMPO_12);
        rotuloTempo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        linhaTempo.add(barraLinhaTempo, BorderLayout.CENTER);
        linhaTempo.add(rotuloTempo, BorderLayout.EAST);

        JPanel linhaControles = new JPanel(new BorderLayout());
        linhaControles.setOpaque(false);

        JPanel controlesEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controlesEsquerda.setOpaque(false);
        BotaoControleReprodutor voltar10Btn = new BotaoControleReprodutor(TipoIconeHud.RETROCEDER_10, 38);
        BotaoControleReprodutor avancar10Btn = new BotaoControleReprodutor(TipoIconeHud.AVANCAR_10, 38);
        botaoReproduzirPausar.addActionListener(evento -> alternarReproducaoPausa());
        voltar10Btn.addActionListener(evento -> deslocarSegundos(-10));
        avancar10Btn.addActionListener(evento -> deslocarSegundos(10));

        controlesEsquerda.add(botaoReproduzirPausar);
        controlesEsquerda.add(voltar10Btn);
        controlesEsquerda.add(avancar10Btn);
        controlesEsquerda.add(controleVolume);

        JPanel controlesDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controlesDireita.setOpaque(false);
        botaoVelocidade.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoVelocidade.setBorder(new EmptyBorder(7, 12, 7, 12));
        botaoVelocidade.addActionListener(evento -> alternarVelocidade());

        botaoEpisodios.addActionListener(evento -> exibirMenuEpisodios(botaoEpisodios));
        BotaoControleReprodutor botaoTelaCheia = new BotaoControleReprodutor(TipoIconeHud.TELA_CHEIA, 38);
        botaoTelaCheia.addActionListener(evento -> alternarTelaCheia());

        controlesDireita.add(botaoVelocidade);
        controlesDireita.add(botaoEpisodios);
        controlesDireita.add(botaoTelaCheia);

        linhaControles.add(controlesEsquerda, BorderLayout.WEST);
        linhaControles.add(controlesDireita, BorderLayout.EAST);

        pilhaInferior.add(linhaProximoEp);
        pilhaInferior.add(linhaTempo);
        pilhaInferior.add(Box.createRigidArea(new Dimension(0, 6)));
        pilhaInferior.add(linhaControles);

        telaCinema.add(barraSuperior, BorderLayout.NORTH);
        telaCinema.add(pilhaInferior, BorderLayout.SOUTH);
    }

    private void instalarInteracoes() {
        telaCinema.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                revelarHud();
                if (!SwingUtilities.isLeftMouseButton(evento) || pontoEstaNasBarrasHud(evento.getPoint())) {
                    return;
                }
                if (evento.getClickCount() == 2) {
                    alternarTelaCheia();
                } else if (evento.getClickCount() == 1) {
                    alternarReproducaoPausa();
                }
            }
        });

        JComponent raiz = getRootPane();
        vincularTecla(raiz, KeyEvent.VK_SPACE, this::alternarReproducaoPausa);
        vincularTecla(raiz, KeyEvent.VK_K, this::alternarReproducaoPausa);
        vincularTecla(raiz, KeyEvent.VK_LEFT, () -> deslocarSegundos(-10));
        vincularTecla(raiz, KeyEvent.VK_RIGHT, () -> deslocarSegundos(10));
        vincularTecla(raiz, KeyEvent.VK_M, () -> {
            controleVolume.alternarMudo();
            aoAtualizarVolume();
        });
        vincularTecla(raiz, KeyEvent.VK_F, this::alternarTelaCheia);
        vincularTecla(raiz, KeyEvent.VK_ESCAPE, () -> {
            if (telaCheia) {
                alternarTelaCheia();
            } else {
                fecharReprodutor();
            }
        });
    }

    private boolean pontoEstaNasBarrasHud(Point ponto) {
        if (hudVisivel) {
            if (barraSuperior.isVisible() && barraSuperior.getBounds().contains(ponto)) {
                return true;
            }
            if (pilhaInferior.isVisible() && pilhaInferior.getBounds().contains(ponto)) {
                return true;
            }
        }
        return false;
    }

    private void vincularTecla(JComponent raiz, int codigoTecla, Runnable acao) {
        String id = "tecla_" + codigoTecla;
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(codigoTecla, 0), id);
        raiz.getActionMap().put(id, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                revelarHud();
                acao.run();
            }
        });
    }

    private static boolean ehArquivoReproduzivelNaoVazio(Path caminho) {
        try {
            return caminho != null && Files.isRegularFile(caminho) && Files.size(caminho) > 0L;
        } catch (Exception ex) {
            return false;
        }
    }

    private void registrarAtividadeMouse(Component componente) {
        MouseAdapter detector = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent evento) {
                revelarHud();
            }

            @Override
            public void mouseDragged(MouseEvent evento) {
                revelarHud();
            }

            @Override
            public void mousePressed(MouseEvent evento) {
                revelarHud();
            }
        };
        componente.addMouseMotionListener(detector);
        componente.addMouseListener(detector);
        if (componente instanceof Container conteiner) {
            for (Component filho : conteiner.getComponents()) {
                registrarAtividadeMouse(filho);
            }
        }
    }

    private void carregarFonteMidiaAtual() {
        Midia midia = motor.getMidiaEmReproducao();
        if (midia == null) {
            return;
        }
        Episodio ep = motor.getEpisodioAtual();
        rotuloTitulo.setText(midia.getTitulo());
        rotuloEpisodio.setText(motor.getRotuloEpisodioAtual());
        botaoEpisodios.setVisible(midia instanceof Serie);

        String caminhoBruto = (ep != null && ep.getCaminhoMidia() != null && !ep.getCaminhoMidia().isBlank())
            ? ep.getCaminhoMidia()
            : midia.getCaminhoMidia();
        arquivoLocalAtual = resolverArquivoLocal(caminhoBruto);
        telaCinema.definirQuadroVideo(null);
        reproducaoEmbutidaAtiva = false;

        int duracaoMin = Math.max(1, motor.getDuracaoSessaoAtual());
        double fracaoInicial = Math.min(0.98, Math.max(0.0, motor.getMinutoAtual() / (double) duracaoMin));
        segundosSimulados = fracaoInicial * DURACAO_DEMONSTRACAO_SEG;

        if (ehArquivoReproduzivelNaoVazio(arquivoLocalAtual) && MotorVlcEmbutido.estaDisponivel()) {
            try {
                if (motorVlc == null) {
                    motorVlc = new MotorVlcEmbutido();
                }
                int volumePercentual = Math.round(controleVolume.obterVolumeEfetivo() * 100f);
                motorVlc.reproduzirArquivo(arquivoLocalAtual, fracaoInicial, (float) VELOCIDADES_DISPONIVEIS[indiceVelocidade], volumePercentual, controleVolume.estaMudo());
                if (motor.getEstadoAtual() == EstadoPlayer.PAUSADO) {
                    motorVlc.pausar();
                }
                reproducaoEmbutidaAtiva = true;
                botaoAbrirExterno.setVisible(false);
            } catch (Throwable ignorado) {
                reproducaoEmbutidaAtiva = false;
                botaoAbrirExterno.setVisible(arquivoLocalAtual != null);
            }
        } else {
            if (motorVlc != null) {
                motorVlc.parar();
            }
            botaoAbrirExterno.setVisible(arquivoLocalAtual != null);
        }

        telaCinema.definirContexto(midia, construirDicaLocal(), motor.getEstadoAtual() == EstadoPlayer.REPRODUZINDO);
        sincronizarIconeBotaoPlay();
    }

    private Path resolverArquivoLocal(String caminhoTexto) {
        if (caminhoTexto == null || caminhoTexto.isBlank()) {
            return null;
        }
        String limpo = caminhoTexto.trim();
        String minusculo = limpo.toLowerCase(Locale.ROOT);
        if (minusculo.startsWith("http://") || minusculo.startsWith("https://")) {
            return null;
        }
        try {
            Path caminho = Paths.get(limpo);
            return Files.isRegularFile(caminho) ? caminho : null;
        } catch (InvalidPathException ignorado) {
            return null;
        }
    }

    private void abrirArquivoNoSistema(Path arquivo) {
        if (arquivo == null || !Files.exists(arquivo)) {
            AlertasInterface.exibirErro(this, "Arquivo não encontrado", "O arquivo de mídia local não existe mais no disco.");
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(arquivo.toFile());
            } else {
                AlertasInterface.exibirErro(this, "Player do Sistema", "Abertura automática pelo sistema operacional não suportada.");
            }
        } catch (Exception ex) {
            AlertasInterface.exibirErro(this, "Erro ao Abrir Vídeo", "Não foi possível abrir o arquivo:\n" + ex.getMessage());
        }
    }

    private String construirDicaLocal() {
        if (reproducaoEmbutidaAtiva && arquivoLocalAtual != null) {
            return "Carregando vídeo integrado (" + arquivoLocalAtual.getFileName() + ")...";
        }
        if (arquivoLocalAtual != null) {
            return "Arquivo local vinculado (" + arquivoLocalAtual.getFileName() + ") • Clique em \"Abrir Vídeo Real\" acima";
        }
        return "";
    }

    private void aoAtualizarTick() {
        EstadoPlayer estado = motor.getEstadoAtual();
        double totalSeg;
        double atualSeg;

        if (reproducaoEmbutidaAtiva && motorVlc != null) {
            if (motorVlc.possuiErro()) {
                reproducaoEmbutidaAtiva = false;
                telaCinema.definirQuadroVideo(null);
                botaoAbrirExterno.setVisible(arquivoLocalAtual != null);
                telaCinema.exibirAviso("Formato não suportado internamente - use Abrir Vídeo Real");
            } else {
                BufferedImage quadro = motorVlc.obterQuadroAtual();
                if (quadro != null) {
                    telaCinema.definirQuadroVideo(quadro);
                }
                if (motorVlc.terminou() && estado != EstadoPlayer.FINALIZADO) {
                    motor.finalizar();
                }
                long durMs = motorVlc.obterDuracaoMs();
                totalSeg = durMs > 0 ? durMs / 1000.0 : Math.max(60.0, motor.getDuracaoSessaoAtual() * 60.0);
                atualSeg = Math.max(0.0, Math.min(totalSeg, motorVlc.obterTempoMs() / 1000.0));
                segundosSimulados = atualSeg;
                double fracao = totalSeg > 0 ? Math.max(0.0, Math.min(1.0, atualSeg / totalSeg)) : 0.0;
                int minutoAlvo = Math.max(0, Math.min(motor.getDuracaoSessaoAtual(), (int) Math.round(fracao * motor.getDuracaoSessaoAtual())));
                if (estado == EstadoPlayer.REPRODUZINDO && minutoAlvo != motor.getMinutoAtual()) {
                    motor.definirMinutoAtual(minutoAlvo);
                }
                barraLinhaTempo.definirEstado(fracao, (int) Math.round(totalSeg));
                rotuloTempo.setText(TemaCineTrinta.formatarRelogio((int) Math.round(atualSeg)) + " / " + TemaCineTrinta.formatarRelogio((int) Math.round(totalSeg)));
                botaoProximoEpisodio.setVisible(durMs > 0 && (totalSeg - atualSeg) <= 15.0 && motor.temProximoEpisodio());
            }
        } else {
            totalSeg = DURACAO_DEMONSTRACAO_SEG;
            if (estado == EstadoPlayer.REPRODUZINDO) {
                segundosSimulados = Math.min(totalSeg, segundosSimulados + 0.033 * VELOCIDADES_DISPONIVEIS[indiceVelocidade]);
                if (segundosSimulados >= totalSeg) {
                    motor.finalizar();
                }
            }

            double fracao = segundosSimulados / totalSeg;
            int minutoAlvo = (int) Math.round(fracao * motor.getDuracaoSessaoAtual());
            if (estado == EstadoPlayer.REPRODUZINDO && minutoAlvo != motor.getMinutoAtual()) {
                motor.definirMinutoAtual(minutoAlvo);
            }

            barraLinhaTempo.definirEstado(fracao, (int) Math.round(totalSeg));
            rotuloTempo.setText(TemaCineTrinta.formatarRelogio((int) Math.round(segundosSimulados)) + " / " + TemaCineTrinta.formatarRelogio((int) Math.round(totalSeg)));
            botaoProximoEpisodio.setVisible((totalSeg - segundosSimulados) <= 15.0 && motor.temProximoEpisodio());
        }

        telaCinema.definirContexto(motor.getMidiaEmReproducao(), construirDicaLocal(), estado == EstadoPlayer.REPRODUZINDO);
        telaCinema.atualizarQuadro(0.033);
        controleVolume.atualizarAnimacao();

        if (hudVisivel && estado == EstadoPlayer.REPRODUZINDO && (System.currentTimeMillis() - ultimaAtividadeMs) > 3200) {
            definirHudVisivel(false);
        }
    }

    private void alternarReproducaoPausa() {
        EstadoPlayer estado = motor.getEstadoAtual();
        if (estado == EstadoPlayer.FINALIZADO) {
            segundosSimulados = 0.0;
            if (reproducaoEmbutidaAtiva && motorVlc != null && ehArquivoReproduzivelNaoVazio(arquivoLocalAtual)) {
                int volumePercentual = Math.round(controleVolume.obterVolumeEfetivo() * 100f);
                motorVlc.reproduzirArquivo(arquivoLocalAtual, 0.0, (float) VELOCIDADES_DISPONIVEIS[indiceVelocidade], volumePercentual, controleVolume.estaMudo());
            }
            motor.reiniciarDoInicio();
            telaCinema.dispararPulso(TipoIconeHud.REPRODUZIR, "Reiniciar");
        } else if (estado == EstadoPlayer.REPRODUZINDO) {
            if (reproducaoEmbutidaAtiva && motorVlc != null) {
                motorVlc.pausar();
            }
            motor.pausar();
            telaCinema.dispararPulso(TipoIconeHud.PAUSAR, "Pausado");
        } else {
            if (reproducaoEmbutidaAtiva && motorVlc != null) {
                motorVlc.retomar();
            }
            motor.retomar();
            telaCinema.dispararPulso(TipoIconeHud.REPRODUZIR, "Reproduzindo");
        }
        sincronizarIconeBotaoPlay();
    }

    private void deslocarSegundos(int deslocamento) {
        if (reproducaoEmbutidaAtiva && motorVlc != null) {
            long durMs = motorVlc.obterDuracaoMs();
            if (durMs > 0) {
                motorVlc.buscarPosicao(motorVlc.obterTempoMs() + deslocamento * 1000L);
            }
        } else {
            double total = DURACAO_DEMONSTRACAO_SEG;
            segundosSimulados = Math.max(0.0, Math.min(total, segundosSimulados + deslocamento));
            int minutoAlvo = (int) Math.round((segundosSimulados / total) * motor.getDuracaoSessaoAtual());
            motor.definirMinutoAtual(minutoAlvo);
        }
        telaCinema.dispararPulso(deslocamento < 0 ? TipoIconeHud.RETROCEDER_10 : TipoIconeHud.AVANCAR_10, (deslocamento > 0 ? "+" : "") + deslocamento + "s");
    }

    private void buscarPorFracao(double fracao) {
        double limitada = Math.max(0.0, Math.min(1.0, fracao));
        if (reproducaoEmbutidaAtiva && motorVlc != null) {
            long durMs = motorVlc.obterDuracaoMs();
            if (durMs > 0) {
                motorVlc.buscarPosicao(Math.round(limitada * durMs));
            }
            int minutoAlvo = (int) Math.round(limitada * motor.getDuracaoSessaoAtual());
            motor.definirMinutoAtual(minutoAlvo);
            return;
        }
        segundosSimulados = limitada * DURACAO_DEMONSTRACAO_SEG;
        int minutoAlvo = (int) Math.round(limitada * motor.getDuracaoSessaoAtual());
        motor.definirMinutoAtual(minutoAlvo);
    }

    private void alternarVelocidade() {
        indiceVelocidade = (indiceVelocidade + 1) % VELOCIDADES_DISPONIVEIS.length;
        double taxa = VELOCIDADES_DISPONIVEIS[indiceVelocidade];
        if (reproducaoEmbutidaAtiva && motorVlc != null) {
            motorVlc.definirVelocidade((float) taxa);
        }
        botaoVelocidade.setText(String.format(Locale.US, "%.2gx", taxa));
        telaCinema.exibirAviso("Velocidade: " + botaoVelocidade.getText());
    }

    private void aoAtualizarVolume() {
        if (reproducaoEmbutidaAtiva && motorVlc != null) {
            motorVlc.definirVolume(Math.round(controleVolume.obterVolumeEfetivo() * 100f), controleVolume.estaMudo());
        }
        if (controleVolume.estaMudo()) {
            telaCinema.exibirAviso("Áudio silenciado");
        } else {
            telaCinema.exibirAviso("Volume: " + Math.round(controleVolume.obterVolumeEfetivo() * 100) + "%");
        }
    }

    private void exibirMenuEpisodios(Component ancora) {
        if (!(motor.getMidiaEmReproducao() instanceof Serie serie)) {
            return;
        }
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(TemaCineTrinta.FUNDO_SUPERFICIE);
        menu.setBorder(BorderFactory.createLineBorder(new Color(64, 66, 82)));
        JPanel listaItens = new JPanel(new GridLayout(0, 1, 0, 2));
        listaItens.setBackground(TemaCineTrinta.FUNDO_SUPERFICIE);
        listaItens.setBorder(new EmptyBorder(4, 4, 4, 4));

        List<Temporada> temporadas = serie.getTemporadas();
        for (int t = 0; t < temporadas.size(); t++) {
            Temporada temp = temporadas.get(t);
            List<Episodio> episodios = temp.getEpisodios();
            for (int e = 0; e < episodios.size(); e++) {
                Episodio ep = episodios.get(e);
                final int idxT = t;
                final int idxE = e;
                boolean atual = (t == motor.getIndiceTemporadaAtual() && e == motor.getIndiceEpisodioAtual());
                JButton item = new JButton(
                    (atual ? "▶ " : "") + "T" + temp.getNumeroTemporada() + ":E" + ep.getNumeroEpisodio()
                        + " - " + ep.getTitulo() + " (" + ep.getDuracaoMinutos() + "m)"
                );
                Color corNormal = atual ? TemaCineTrinta.VERMELHO_MARCA : TemaCineTrinta.FUNDO_SUPERFICIE;
                Color corHover = atual ? TemaCineTrinta.VERMELHO_MARCA : new Color(52, 54, 68);
                item.setHorizontalAlignment(SwingConstants.LEFT);
                item.setOpaque(true);
                item.setContentAreaFilled(true);
                item.setBorderPainted(false);
                item.setFocusPainted(false);
                item.setBackground(corNormal);
                item.setForeground(Color.WHITE);
                item.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
                item.setBorder(new EmptyBorder(7, 12, 7, 14));
                item.setCursor(new Cursor(Cursor.HAND_CURSOR));
                item.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent ev) {
                        item.setBackground(corHover);
                    }

                    @Override
                    public void mouseExited(MouseEvent ev) {
                        item.setBackground(corNormal);
                    }
                });
                item.addActionListener(ev -> {
                    menu.setVisible(false);
                    motor.selecionarEpisodio(idxT, idxE);
                });
                listaItens.add(item);
            }
        }
        menu.add(listaItens);
        menu.show(ancora, 0, -Math.min(280, menu.getPreferredSize().height));
    }

    private void alternarTelaCheia() {
        telaCheia = !telaCheia;
        if (telaCheia) {
            limitesJanelaNormal = getBounds();
            Rectangle limitesMaximos = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            setBounds(limitesMaximos);
        } else if (limitesJanelaNormal != null) {
            setBounds(limitesJanelaNormal);
        }
        validate();
    }

    private void revelarHud() {
        ultimaAtividadeMs = System.currentTimeMillis();
        if (!hudVisivel) {
            definirHudVisivel(true);
        }
    }

    private void definirHudVisivel(boolean visivel) {
        hudVisivel = visivel;
        barraSuperior.setVisible(visivel);
        pilhaInferior.setVisible(visivel);
        telaCinema.definirSombraHudVisivel(visivel);
    }

    private void sincronizarIconeBotaoPlay() {
        EstadoPlayer estado = motor.getEstadoAtual();
        if (estado == EstadoPlayer.FINALIZADO) {
            botaoReproduzirPausar.definirTipoIcone(TipoIconeHud.REINICIAR);
        } else if (estado == EstadoPlayer.REPRODUZINDO) {
            botaoReproduzirPausar.definirTipoIcone(TipoIconeHud.PAUSAR);
        } else {
            botaoReproduzirPausar.definirTipoIcone(TipoIconeHud.REPRODUZIR);
        }
    }

    private void fecharReprodutor() {
        if (motor.getEstadoAtual() != EstadoPlayer.PARADO) {
            motor.parar();
        }
        dispose();
    }

    @Override
    public void dispose() {
        temporizadorAtualizacao.stop();
        motor.removerListener(this);
        if (motorVlc != null) {
            motorVlc.liberar();
            motorVlc = null;
        }
        super.dispose();
    }

    @Override
    public void onEstadoAlterado(EstadoPlayer novoEstado, Midia midiaAtual) {
        SwingUtilities.invokeLater(() -> {
            sincronizarIconeBotaoPlay();
            if (novoEstado != EstadoPlayer.REPRODUZINDO) {
                revelarHud();
            }
        });
    }

    @Override
    public void onEpisodioAvancado(String nomeProximoEpisodio) {
        SwingUtilities.invokeLater(() -> {
            carregarFonteMidiaAtual();
            telaCinema.exibirAviso("Reproduzindo: " + nomeProximoEpisodio);
        });
    }
}
