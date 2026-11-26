// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.reprodutor;

import java.awt.Component;
import java.awt.Desktop;
import java.awt.Window;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import javax.swing.SwingUtilities;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;

/**
 * Utilitários Java puros para resolução de arquivos locais, detecção de duração em MP4 (ISO BMFF)
 * e abertura no reprodutor padrão do sistema operacional.
 */
public final class AuxiliarArquivoMidia {

    private AuxiliarArquivoMidia() {
    }

    public static Path resolverArquivoLocalExistente(String caminhoTexto) {
        if (caminhoTexto == null || caminhoTexto.isBlank()) {
            return null;
        }
        String limpo = caminhoTexto.trim();
        String minusculo = limpo.toLowerCase(Locale.ROOT);
        if (minusculo.startsWith("cinetrinta://") || minusculo.startsWith("http://") || minusculo.startsWith("https://")) {
            return null;
        }
        try {
            Path caminho = Paths.get(limpo);
            return Files.isRegularFile(caminho) ? caminho : null;
        } catch (Exception ignorado) {
            return null;
        }
    }

    public static CompletableFuture<OptionalInt> detectarDuracaoMinutosAssincrono(Path arquivo) {
        return CompletableFuture.supplyAsync(() -> detectarDuracaoMp4Minutos(arquivo));
    }

    public static OptionalInt detectarDuracaoMp4Minutos(Path arquivo) {
        if (arquivo == null || !Files.isRegularFile(arquivo)) {
            return OptionalInt.empty();
        }
        try (FileChannel canal = FileChannel.open(arquivo, StandardOpenOption.READ)) {
            long tamanhoArquivo = canal.size();
            if (tamanhoArquivo < 24) {
                return OptionalInt.empty();
            }
            long[] intervaloMoov = localizarCaixaMp4(canal, 0L, tamanhoArquivo, "moov");
            if (intervaloMoov == null) {
                return OptionalInt.empty();
            }
            long[] intervaloMvhd = localizarCaixaMp4(canal, intervaloMoov[0], intervaloMoov[1], "mvhd");
            if (intervaloMvhd == null) {
                return OptionalInt.empty();
            }
            long tamanhoCarga = intervaloMvhd[1] - intervaloMvhd[0];
            if (tamanhoCarga < 20) {
                return OptionalInt.empty();
            }
            ByteBuffer buffer = ByteBuffer.allocate((int) Math.min(tamanhoCarga, 64));
            canal.position(intervaloMvhd[0]);
            while (buffer.hasRemaining() && canal.read(buffer) > 0) {
                // Lê bytes de cabeçalho mvhd
            }
            buffer.flip();
            if (buffer.remaining() < 20) {
                return OptionalInt.empty();
            }
            int versao = Byte.toUnsignedInt(buffer.get());
            buffer.position(buffer.position() + 3);
            long escalaTempo;
            long duracao;
            if (versao == 0) {
                if (buffer.remaining() < 16) return OptionalInt.empty();
                buffer.position(buffer.position() + 8);
                escalaTempo = Integer.toUnsignedLong(buffer.getInt());
                duracao = Integer.toUnsignedLong(buffer.getInt());
            } else if (versao == 1) {
                if (buffer.remaining() < 28) return OptionalInt.empty();
                buffer.position(buffer.position() + 16);
                escalaTempo = Integer.toUnsignedLong(buffer.getInt());
                duracao = buffer.getLong();
            } else {
                return OptionalInt.empty();
            }
            if (escalaTempo <= 0 || duracao <= 0) {
                return OptionalInt.empty();
            }
            int minutos = Math.max(1, (int) Math.ceil((duracao / (double) escalaTempo) / 60.0));
            return OptionalInt.of(minutos);
        } catch (Exception ignorado) {
            return OptionalInt.empty();
        }
    }

    private static long[] localizarCaixaMp4(FileChannel canal, long inicio, long fim, String tipoAlvo) throws IOException {
        ByteBuffer cabecalho = ByteBuffer.allocate(16);
        long posicao = inicio;
        while (posicao + 8 <= fim) {
            cabecalho.clear();
            cabecalho.limit(8);
            canal.position(posicao);
            if (canal.read(cabecalho) < 8) {
                break;
            }
            cabecalho.flip();
            long tamanhoCaixa = Integer.toUnsignedLong(cabecalho.getInt());
            byte[] bytesTipo = new byte[4];
            cabecalho.get(bytesTipo);
            String tipo = new String(bytesTipo, StandardCharsets.US_ASCII);
            long tamanhoCabecalho = 8;
            if (tamanhoCaixa == 1) {
                cabecalho.clear();
                cabecalho.limit(8);
                if (canal.read(cabecalho) < 8) {
                    break;
                }
                cabecalho.flip();
                tamanhoCaixa = cabecalho.getLong();
                tamanhoCabecalho = 16;
            } else if (tamanhoCaixa == 0) {
                tamanhoCaixa = fim - posicao;
            }
            if (tamanhoCaixa < tamanhoCabecalho || posicao + tamanhoCaixa > fim) {
                break;
            }
            if (tipoAlvo.equals(tipo)) {
                return new long[]{posicao + tamanhoCabecalho, posicao + tamanhoCaixa};
            }
            posicao += tamanhoCaixa;
        }
        return null;
    }

    public static boolean abrirNoReprodutorDoSistema(Component componentePai, Path arquivo) {
        Window proprietario = componentePai instanceof Window janela ? janela : SwingUtilities.getWindowAncestor(componentePai);
        if (arquivo == null || !Files.exists(arquivo)) {
            AlertasInterface.exibirErro(proprietario, "Arquivo não encontrado", "O arquivo de mídia local não existe mais no disco.");
            return false;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(arquivo.toFile());
                return true;
            }
            AlertasInterface.exibirErro(proprietario, "Player do Sistema", "Abertura automática pelo sistema operacional não suportada.");
        } catch (Exception ex) {
            AlertasInterface.exibirErro(proprietario, "Erro ao Abrir Vídeo", "Não foi possível abrir o arquivo:\n" + ex.getMessage());
        }
        return false;
    }
}
