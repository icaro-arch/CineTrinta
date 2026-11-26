// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/**
 * Carregador assíncrono de imagens locais com cache em memória e efeito brilho deslizante.
 */
public class CarregadorImagemAssincrono {

    private enum Estado {
        CARREGANDO, PRONTO, FALHOU
    }

    private static final class EntradaCache {
        final Estado estado;
        final BufferedImage imagem;

        EntradaCache(Estado estado, BufferedImage imagem) {
            this.estado = estado;
            this.imagem = imagem;
        }
    }

    private final ConcurrentHashMap<String, EntradaCache> cache = new ConcurrentHashMap<>();

    public BufferedImage obterSePronta(String caminhoOuUri) {
        if (caminhoOuUri == null || caminhoOuUri.isBlank()) {
            return null;
        }
        EntradaCache entrada = cache.get(caminhoOuUri.trim());
        return (entrada != null && entrada.estado == Estado.PRONTO) ? entrada.imagem : null;
    }

    public boolean estaCarregando(String caminhoOuUri) {
        if (caminhoOuUri == null || caminhoOuUri.isBlank()) {
            return false;
        }
        EntradaCache entrada = cache.get(caminhoOuUri.trim());
        return entrada != null && entrada.estado == Estado.CARREGANDO;
    }

    public boolean possuiCarregamentoAtivo() {
        for (EntradaCache entrada : cache.values()) {
            if (entrada.estado == Estado.CARREGANDO) {
                return true;
            }
        }
        return false;
    }

    public void solicitarImagem(String caminhoOuUri, Runnable aoConcluir) {
        if (caminhoOuUri == null || caminhoOuUri.isBlank()) {
            return;
        }
        String chave = caminhoOuUri.trim();
        if (cache.containsKey(chave)) {
            return;
        }
        cache.computeIfAbsent(chave, destino -> {
            CompletableFuture.supplyAsync(() -> carregarImagemLocal(destino)).thenAccept(imagem -> {
                if (imagem != null) {
                    cache.put(destino, new EntradaCache(Estado.PRONTO, imagem));
                    if (aoConcluir != null) {
                        SwingUtilities.invokeLater(aoConcluir);
                    }
                } else {
                    cache.put(destino, new EntradaCache(Estado.FALHOU, null));
                }
            });
            return new EntradaCache(Estado.CARREGANDO, null);
        });
    }

    private BufferedImage carregarImagemLocal(String origem) {
        try {
            if (origem.startsWith("file:/")) {
                try (InputStream fluxo = URI.create(origem).toURL().openStream()) {
                    return ImageIO.read(fluxo);
                }
            }
            Path caminhoLocal = Paths.get(origem);
            if (Files.isRegularFile(caminhoLocal)) {
                return ImageIO.read(caminhoLocal.toFile());
            }
        } catch (Exception ignorado) {
            // Fallback silencioso para arte procedural Java2D
        }
        return null;
    }

    public static void pintarBrilhoDeslizante(Graphics2D g2, int x, int y, int largura, int altura, float fase, int alfaMaximo) {
        if (largura <= 0 || altura <= 0) {
            return;
        }
        float varreduraX = x - largura * 0.4f + (largura * 1.8f) * fase;
        float faixa = Math.max(40f, largura * 0.45f);
        LinearGradientPaint brilho = new LinearGradientPaint(
            varreduraX, y, varreduraX + faixa, y + altura * 0.25f,
            new float[]{0.0f, 0.5f, 1.0f},
            new Color[]{
                new Color(255, 255, 255, 0),
                new Color(255, 255, 255, alfaMaximo),
                new Color(255, 255, 255, 0)
            }
        );
        g2.setPaint(brilho);
        g2.fillRect(x, y, largura, altura);
    }
}
