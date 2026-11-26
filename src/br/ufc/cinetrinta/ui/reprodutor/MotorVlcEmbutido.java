// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.reprodutor;

import com.sun.jna.NativeLibrary;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.CodeSource;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import uk.co.caprica.vlcj.binding.support.runtime.RuntimeUtil;
import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter;
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer;
import uk.co.caprica.vlcj.player.embedded.videosurface.CallbackVideoSurface;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormat;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormatCallbackAdapter;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.RenderCallbackAdapter;
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.format.RV32BufferFormat;

/**
 * Motor embutido baseado em VLCJ + pacote portátil lib/vlc-lite.zip (sem exigir VLC instalado).
 * Decodifica quadros em memória via CallbackVideoSurface para BufferedImage sem bloquear a EDT.
 */
public final class MotorVlcEmbutido {
    private static final int LARGURA_MAXIMA_QUADRO = 1920;
    private static final int ALTURA_MAXIMA_QUADRO = 1080;

    private static volatile boolean inicializado = false;
    private static volatile boolean disponivel = false;
    private static volatile boolean usandoPacotePortatil = false;

    private final ExecutorService executorVlc;
    private final MediaPlayerFactory fabricaVlc;
    private final EmbeddedMediaPlayer reprodutorVlc;
    private final Object travaQuadro = new Object();
    private final AtomicBoolean liberado = new AtomicBoolean(false);
    private final CountDownLatch travaLiberacao = new CountDownLatch(1);
    private final Thread ganchoEncerramento;
    private final AtomicLong geracaoReproducao = new AtomicLong(0);

    private BufferedImage quadroEscrita;
    private BufferedImage quadroPronto;
    private BufferedImage quadroExibicao;
    private volatile boolean quadroDecodificado = false;
    private volatile boolean possuiNovoQuadro = false;
    private volatile int larguraVideo = 0;
    private volatile int alturaVideo = 0;

    private volatile boolean terminou = false;
    private volatile boolean erro = false;
    private volatile long duracaoMs = -1L;
    private volatile long tempoMs = 0L;
    private volatile long travarAtualizacaoTempoAteNanos = 0L;
    private volatile double fracaoBuscaPendente = -1.0;
    private volatile long tempoBuscaPendenteMs = -1L;
    private volatile float velocidadePendente = 1.0f;
    private volatile int volumePendente = 80;
    private volatile boolean mudoPendente = false;

    public static boolean estaDisponivel() {
        return garantirInicializacao();
    }

    public static boolean estaUsandoPacotePortatil() {
        garantirInicializacao();
        return usandoPacotePortatil;
    }

    private static synchronized boolean garantirInicializacao() {
        if (inicializado) {
            return disponivel;
        }
        String sistema = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String arquitetura = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        boolean ehWindows64 = sistema.contains("win") && arquitetura.contains("64");

        if (ehWindows64) {
            Path diretorioLib = localizarDiretorioLib();
            if (diretorioLib != null) {
                Path arquivoZip = diretorioLib.resolve("vlc-lite.zip");
                Path diretorioExecucao = diretorioLib.resolve(".vlc-runtime");
                try {
                    if (Files.isRegularFile(arquivoZip)) {
                        extrairPacoteSeNecessario(arquivoZip, diretorioExecucao);
                    }
                    Path dllNucleo = diretorioExecucao.resolve("libvlccore.dll");
                    Path dllVlc = diretorioExecucao.resolve("libvlc.dll");
                    if (Files.isRegularFile(dllNucleo) && Files.isRegularFile(dllVlc) && Files.isDirectory(diretorioExecucao.resolve("plugins"))) {
                        String caminhoAbsoluto = diretorioExecucao.toAbsolutePath().toString();
                        System.setProperty("jna.library.path", caminhoAbsoluto);
                        NativeLibrary.addSearchPath(RuntimeUtil.getLibVlcLibraryName(), caminhoAbsoluto);
                        System.load(dllNucleo.toAbsolutePath().toString());
                        System.load(dllVlc.toAbsolutePath().toString());
                        usandoPacotePortatil = true;
                        disponivel = true;
                        inicializado = true;
                        return true;
                    }
                } catch (Throwable ignorado) {
                    usandoPacotePortatil = false;
                }
            }
        }

        try {
            disponivel = new NativeDiscovery().discover();
        } catch (Throwable falha) {
            disponivel = false;
        }
        inicializado = true;
        return disponivel;
    }

    private static Path localizarDiretorioLib() {
        Path libAtual = Paths.get("lib").toAbsolutePath().normalize();
        if (Files.isRegularFile(libAtual.resolve("vlc-lite.zip")) || Files.isDirectory(libAtual.resolve(".vlc-runtime"))) {
            return libAtual;
        }
        try {
            CodeSource origemCodigo = MotorVlcEmbutido.class.getProtectionDomain().getCodeSource();
            if (origemCodigo != null && origemCodigo.getLocation() != null) {
                URI uri = origemCodigo.getLocation().toURI();
                Path local = Paths.get(uri).toAbsolutePath().normalize();
                Path base = Files.isRegularFile(local) ? local.getParent() : local;
                if (base != null) {
                    if (Files.isRegularFile(base.resolve("vlc-lite.zip"))) {
                        return base;
                    }
                    Path libDireta = base.resolve("lib");
                    if (Files.isRegularFile(libDireta.resolve("vlc-lite.zip"))) {
                        return libDireta;
                    }
                    if (base.getParent() != null) {
                        Path libPai = base.getParent().resolve("lib");
                        if (Files.isRegularFile(libPai.resolve("vlc-lite.zip"))) {
                            return libPai;
                        }
                    }
                }
            }
        } catch (Exception ignorado) {
        }
        return Files.isDirectory(libAtual) ? libAtual : null;
    }

    private static void extrairPacoteSeNecessario(Path arquivoZip, Path diretorioExecucao) throws IOException {
        String carimboEsperado = Files.size(arquivoZip) + "-" + Files.getLastModifiedTime(arquivoZip).toMillis();
        Path arquivoCarimbo = diretorioExecucao.resolve(".stamp");
        boolean pronto = Files.isRegularFile(diretorioExecucao.resolve("libvlc.dll"))
            && Files.isRegularFile(diretorioExecucao.resolve("libvlccore.dll"))
            && Files.isDirectory(diretorioExecucao.resolve("plugins"))
            && Files.isRegularFile(arquivoCarimbo)
            && carimboEsperado.equals(Files.readString(arquivoCarimbo).trim());
        if (pronto) {
            return;
        }

        Files.createDirectories(diretorioExecucao);
        Path raizNormalizada = diretorioExecucao.toAbsolutePath().normalize();
        try (InputStream fluxoEntrada = Files.newInputStream(arquivoZip);
             ZipInputStream fluxoZip = new ZipInputStream(fluxoEntrada)) {
            ZipEntry entrada;
            while ((entrada = fluxoZip.getNextEntry()) != null) {
                Path destino = raizNormalizada.resolve(entrada.getName()).normalize();
                if (!destino.startsWith(raizNormalizada)) {
                    throw new IOException("Entrada ZIP inválida: " + entrada.getName());
                }
                if (entrada.isDirectory()) {
                    Files.createDirectories(destino);
                } else {
                    if (destino.getParent() != null) {
                        Files.createDirectories(destino.getParent());
                    }
                    Files.copy(fluxoZip, destino, StandardCopyOption.REPLACE_EXISTING);
                    if (entrada.getLastModifiedTime() != null) {
                        Files.setLastModifiedTime(destino, entrada.getLastModifiedTime());
                    }
                }
                fluxoZip.closeEntry();
            }
        }
        Files.writeString(arquivoCarimbo, carimboEsperado);
    }

    public MotorVlcEmbutido() {
        if (!garantirInicializacao()) {
            throw new IllegalStateException("LibVLC indisponível nesta máquina.");
        }
        this.executorVlc = Executors.newSingleThreadExecutor(tarefa -> {
            Thread linhaExecucao = new Thread(tarefa, "CineTrinta-TrabalhadorVlc");
            linhaExecucao.setDaemon(true);
            return linhaExecucao;
        });
        this.fabricaVlc = new MediaPlayerFactory("--no-video-title-show", "--quiet");
        this.reprodutorVlc = fabricaVlc.mediaPlayers().newEmbeddedMediaPlayer();

        RenderCallbackAdapter retornoRenderizacao = new RenderCallbackAdapter() {
            @Override
            protected void onDisplay(MediaPlayer reprodutor, int[] bufferNativo) {
                if (liberado.get() || bufferNativo == null || larguraVideo <= 0 || alturaVideo <= 0) {
                    return;
                }
                synchronized (travaQuadro) {
                    if (quadroEscrita == null
                        || quadroEscrita.getWidth() != larguraVideo
                        || quadroEscrita.getHeight() != alturaVideo) {
                        quadroEscrita = new BufferedImage(larguraVideo, alturaVideo, BufferedImage.TYPE_INT_RGB);
                    }
                    int[] destino = ((DataBufferInt) quadroEscrita.getRaster().getDataBuffer()).getData();
                    System.arraycopy(bufferNativo, 0, destino, 0, Math.min(bufferNativo.length, destino.length));

                    BufferedImage prontoAnterior = quadroPronto;
                    quadroPronto = quadroEscrita;
                    quadroEscrita = prontoAnterior;
                    quadroDecodificado = true;
                    possuiNovoQuadro = true;
                }
            }
        };

        BufferFormatCallbackAdapter retornoFormato = new BufferFormatCallbackAdapter() {
            @Override
            public BufferFormat getBufferFormat(int larguraOrigem, int alturaOrigem) {
                int lOrigem = Math.max(2, larguraOrigem);
                int aOrigem = Math.max(2, alturaOrigem);
                double escala = Math.min(1.0, Math.min(LARGURA_MAXIMA_QUADRO / (double) lOrigem, ALTURA_MAXIMA_QUADRO / (double) aOrigem));
                int largura = Math.max(2, ((int) Math.round(lOrigem * escala)) & ~1);
                int altura = Math.max(2, ((int) Math.round(aOrigem * escala)) & ~1);
                retornoRenderizacao.setBuffer(new int[largura * altura]);
                synchronized (travaQuadro) {
                    larguraVideo = largura;
                    alturaVideo = altura;
                    possuiNovoQuadro = false;
                }
                return new RV32BufferFormat(largura, altura);
            }
        };

        CallbackVideoSurface superficie = fabricaVlc.videoSurfaces().newVideoSurface(retornoFormato, retornoRenderizacao, true);
        this.reprodutorVlc.videoSurface().set(superficie);
        registrarOuvintes();

        this.ganchoEncerramento = new Thread(() -> {
            if (!liberado.get()) {
                liberar();
            }
            try {
                travaLiberacao.await(1500, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignorado) {
                Thread.currentThread().interrupt();
            }
        }, "CineTrinta-GanchoEncerramentoVlc");
        try {
            Runtime.getRuntime().addShutdownHook(this.ganchoEncerramento);
        } catch (IllegalStateException ignorado) {
        }
    }

    private void registrarOuvintes() {
        reprodutorVlc.events().addMediaPlayerEventListener(new MediaPlayerEventAdapter() {
            @Override
            public void opening(MediaPlayer reprodutor) {
                erro = false;
                terminou = false;
            }

            @Override
            public void playing(MediaPlayer reprodutor) {
                terminou = false;
                erro = false;
                long geracao = geracaoReproducao.get();
                enviarTarefa(() -> aplicarControlesPendentes(geracao));
            }

            @Override
            public void mediaPlayerReady(MediaPlayer reprodutor) {
                long geracao = geracaoReproducao.get();
                enviarTarefa(() -> aplicarControlesPendentes(geracao));
            }

            @Override
            public void finished(MediaPlayer reprodutor) {
                terminou = true;
                if (duracaoMs > 0) {
                    tempoMs = duracaoMs;
                }
            }

            @Override
            public void lengthChanged(MediaPlayer reprodutor, long novaDuracao) {
                if (novaDuracao > 0) {
                    duracaoMs = novaDuracao;
                    if (fracaoBuscaPendente > 0.0 && tempoBuscaPendenteMs <= 0) {
                        tempoBuscaPendenteMs = Math.round(fracaoBuscaPendente * novaDuracao);
                        fracaoBuscaPendente = -1.0;
                        long geracao = geracaoReproducao.get();
                        enviarTarefa(() -> aplicarControlesPendentes(geracao));
                    }
                }
            }

            @Override
            public void timeChanged(MediaPlayer reprodutor, long novoTempo) {
                if (novoTempo >= 0 && System.nanoTime() >= travarAtualizacaoTempoAteNanos) {
                    tempoMs = novoTempo;
                }
                if (tempoBuscaPendenteMs > 0 || (fracaoBuscaPendente > 0.0 && duracaoMs > 0)) {
                    long geracao = geracaoReproducao.get();
                    enviarTarefa(() -> aplicarControlesPendentes(geracao));
                }
            }

            @Override
            public void error(MediaPlayer reprodutor) {
                erro = true;
            }
        });
    }

    private void enviarTarefa(Runnable tarefa) {
        if (liberado.get() || executorVlc.isShutdown()) {
            return;
        }
        try {
            executorVlc.submit(() -> {
                if (!liberado.get()) {
                    try {
                        tarefa.run();
                    } catch (Throwable ignorado) {
                    }
                }
            });
        } catch (Exception ignorado) {
        }
    }

    private void aplicarControlesPendentes(long geracao) {
        if (liberado.get() || geracao != geracaoReproducao.get()) {
            return;
        }
        reprodutorVlc.audio().setMute(mudoPendente);
        reprodutorVlc.audio().setVolume(mudoPendente ? 0 : volumePendente);
        if (Math.abs(velocidadePendente - 1.0f) > 0.01f) {
            reprodutorVlc.controls().setRate(velocidadePendente);
        }
        long duracaoAtual = reprodutorVlc.status().length();
        if (duracaoAtual > 0) {
            duracaoMs = duracaoAtual;
        }
        if (fracaoBuscaPendente > 0.0 && duracaoMs > 0) {
            tempoBuscaPendenteMs = Math.round(fracaoBuscaPendente * duracaoMs);
            fracaoBuscaPendente = -1.0;
        }
        long alvoBusca = tempoBuscaPendenteMs;
        if (alvoBusca > 0 && reprodutorVlc.status().isSeekable()) {
            tempoBuscaPendenteMs = -1L;
            reprodutorVlc.controls().setTime(alvoBusca);
        }
    }

    public void reproduzirArquivo(Path arquivo, double fracaoInicial, float velocidade, int volumePercentual, boolean mudo) {
        if (liberado.get() || arquivo == null) {
            return;
        }
        long geracao = geracaoReproducao.incrementAndGet();
        String caminhoAbsoluto = arquivo.toAbsolutePath().toString();

        terminou = false;
        erro = false;
        synchronized (travaQuadro) {
            quadroDecodificado = false;
            possuiNovoQuadro = false;
            quadroPronto = null;
            quadroExibicao = null;
        }
        duracaoMs = -1L;
        tempoMs = 0L;
        tempoBuscaPendenteMs = -1L;
        fracaoBuscaPendente = (fracaoInicial > 0.0 && fracaoInicial < 0.99) ? fracaoInicial : -1.0;
        travarAtualizacaoTempoAteNanos = 0L;
        velocidadePendente = Math.max(0.25f, Math.min(4.0f, velocidade));
        volumePendente = Math.max(0, Math.min(100, volumePercentual));
        mudoPendente = mudo;

        enviarTarefa(() -> {
            if (geracao == geracaoReproducao.get() && !liberado.get()) {
                reprodutorVlc.media().play(caminhoAbsoluto);
            }
        });
    }

    public void pausar() {
        if (liberado.get()) return;
        enviarTarefa(() -> reprodutorVlc.controls().setPause(true));
    }

    public void retomar() {
        if (liberado.get()) return;
        enviarTarefa(() -> reprodutorVlc.controls().setPause(false));
    }

    public void parar() {
        if (liberado.get()) return;
        geracaoReproducao.incrementAndGet();
        synchronized (travaQuadro) {
            quadroDecodificado = false;
            possuiNovoQuadro = false;
            quadroPronto = null;
            quadroExibicao = null;
        }
        enviarTarefa(() -> reprodutorVlc.controls().stop());
    }

    public void buscarPosicao(long milissegundos) {
        if (liberado.get()) return;
        long limitado = Math.max(0L, milissegundos);
        if (duracaoMs > 0) {
            limitado = Math.min(duracaoMs, limitado);
        }
        if (duracaoMs > 0 || quadroDecodificado) {
            tempoMs = limitado;
        }
        tempoBuscaPendenteMs = limitado;
        fracaoBuscaPendente = -1.0;
        travarAtualizacaoTempoAteNanos = System.nanoTime() + 1_200_000_000L;
        final long alvo = limitado;
        enviarTarefa(() -> {
            long duracaoAtual = reprodutorVlc.status().length();
            if (duracaoAtual > 0) {
                duracaoMs = duracaoAtual;
            }
            if (reprodutorVlc.status().isSeekable()) {
                reprodutorVlc.controls().setTime(alvo);
                tempoBuscaPendenteMs = -1L;
            }
        });
    }

    public void definirVelocidade(float velocidade) {
        if (liberado.get()) return;
        velocidadePendente = Math.max(0.25f, Math.min(4.0f, velocidade));
        final float alvo = velocidadePendente;
        enviarTarefa(() -> reprodutorVlc.controls().setRate(alvo));
    }

    public void definirVolume(int volumePercentual, boolean mudo) {
        if (liberado.get()) return;
        int limitado = Math.max(0, Math.min(100, volumePercentual));
        mudoPendente = mudo || limitado == 0;
        if (limitado > 0) {
            volumePendente = limitado;
        }
        final boolean mudoAgora = mudoPendente;
        final int volAgora = mudoAgora ? 0 : volumePendente;
        enviarTarefa(() -> {
            reprodutorVlc.audio().setMute(mudoAgora);
            reprodutorVlc.audio().setVolume(volAgora);
        });
    }

    public BufferedImage obterQuadroAtual() {
        if (!quadroDecodificado) {
            return null;
        }
        synchronized (travaQuadro) {
            if (possuiNovoQuadro && quadroPronto != null) {
                BufferedImage anterior = quadroExibicao;
                quadroExibicao = quadroPronto;
                quadroPronto = anterior;
                possuiNovoQuadro = false;
            }
            return quadroExibicao;
        }
    }

    public boolean possuiQuadroDecodificado() {
        return quadroDecodificado;
    }

    public boolean terminou() {
        return terminou;
    }

    public boolean possuiErro() {
        return erro;
    }

    public long obterDuracaoMs() {
        return duracaoMs;
    }

    public long obterTempoMs() {
        return tempoMs;
    }

    public void liberar() {
        if (liberado.compareAndSet(false, true)) {
            geracaoReproducao.incrementAndGet();
            try {
                executorVlc.submit(() -> {
                    try {
                        try {
                            reprodutorVlc.controls().stop();
                        } catch (Exception ignorado) {
                        }
                        try {
                            reprodutorVlc.release();
                        } catch (Exception ignorado) {
                        }
                        try {
                            fabricaVlc.release();
                        } catch (Exception ignorado) {
                        }
                    } finally {
                        travaLiberacao.countDown();
                        try {
                            Runtime.getRuntime().removeShutdownHook(ganchoEncerramento);
                        } catch (IllegalStateException | SecurityException ignorado) {
                        }
                    }
                });
            } catch (Exception ex) {
                travaLiberacao.countDown();
            }
            executorVlc.shutdown();
        }
    }
}
