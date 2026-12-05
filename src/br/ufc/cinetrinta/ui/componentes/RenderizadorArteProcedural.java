// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Utilitário de carregamento de imagens locais (pôsteres, backdrops e capa padrão)
 * e desenho de partículas do reprodutor e avatares de perfil.
 */
public final class RenderizadorArteProcedural {

    public static final String CAMINHO_CAPA_PADRAO = "Capas/capa_padrao.png";
    public static final String CAMINHO_BACKDROP_PADRAO = "Capas/capa_padrao_backdrop.png";
    private static final String[] EXTENSOES_IMAGEM = {".jpg", ".jpeg", ".png"};

    private static final Map<String, BufferedImage> CACHE_IMAGENS_LOCAIS = new ConcurrentHashMap<>();
    private static final Set<String> IMAGENS_NAO_ENCONTRADAS = ConcurrentHashMap.newKeySet();

    private RenderizadorArteProcedural() {
    }

    public static BufferedImage carregarImagemLocal(String caminhoOuUri) {
        if (caminhoOuUri == null || caminhoOuUri.isBlank()) {
            return null;
        }
        String chave = caminhoOuUri.trim();
        if (CACHE_IMAGENS_LOCAIS.containsKey(chave)) {
            return CACHE_IMAGENS_LOCAIS.get(chave);
        }
        if (IMAGENS_NAO_ENCONTRADAS.contains(chave)) {
            return null;
        }
        BufferedImage imagem = null;
        try {
            if (chave.startsWith("file:/")) {
                try (InputStream fluxo = URI.create(chave).toURL().openStream()) {
                    imagem = ImageIO.read(fluxo);
                }
            } else {
                Path caminhoLocal = Paths.get(chave);
                if (Files.isRegularFile(caminhoLocal)) {
                    imagem = ImageIO.read(caminhoLocal.toFile());
                }
            }
        } catch (Exception ignorado) {
            imagem = null;
        }
        if (imagem != null) {
            CACHE_IMAGENS_LOCAIS.put(chave, imagem);
        } else {
            IMAGENS_NAO_ENCONTRADAS.add(chave);
        }
        return imagem;
    }

    public static BufferedImage carregarBackdropLocal(Midia midia) {
        if (midia == null) {
            return null;
        }
        String caminhoPoster = midia.getCaminhoPoster();
        if (caminhoPoster != null && !caminhoPoster.isBlank()) {
            String limpo = caminhoPoster.trim();
            int ponto = limpo.lastIndexOf('.');
            String base = ponto > 0 ? limpo.substring(0, ponto) : limpo;
            if (base.toLowerCase(Locale.ROOT).endsWith("_backdrop")) {
                BufferedImage direto = carregarImagemLocal(limpo);
                if (direto != null) {
                    return direto;
                }
            } else {
                for (String ext : EXTENSOES_IMAGEM) {
                    BufferedImage encontrado = carregarImagemLocal(base + "_backdrop" + ext);
                    if (encontrado != null) {
                        return encontrado;
                    }
                }
            }
        }
        String slug = normalizarSlug(midia.getTitulo());
        if (!slug.isEmpty()) {
            for (String ext : EXTENSOES_IMAGEM) {
                BufferedImage encontrado = carregarImagemLocal("Capas/" + slug + "_backdrop" + ext);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private static String normalizarSlug(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
    }

    public static BufferedImage carregarCapaPadrao() {
        return carregarImagemLocal(CAMINHO_CAPA_PADRAO);
    }

    public static BufferedImage carregarBackdropPadrao() {
        BufferedImage backdrop = carregarImagemLocal(CAMINHO_BACKDROP_PADRAO);
        return backdrop != null ? backdrop : carregarCapaPadrao();
    }

    public static void desenharCapaPadrao(Graphics2D g2, int x, int y, int largura, int altura) {
        if (largura <= 0 || altura <= 0) {
            return;
        }
        BufferedImage capaPadrao = carregarCapaPadrao();
        if (capaPadrao != null) {
            desenharImagemPreenchida(g2, capaPadrao, x, y, largura, altura);
            return;
        }
        g2.setColor(new Color(22, 22, 29));
        g2.fillRect(x, y, largura, altura);
        g2.setColor(new Color(229, 9, 20, 140));
        g2.fillRect(x, y, largura, 3);
    }

    public static void desenharBackdropPadrao(Graphics2D g2, int x, int y, int largura, int altura) {
        if (largura <= 0 || altura <= 0) {
            return;
        }
        BufferedImage backdropPadrao = carregarBackdropPadrao();
        if (backdropPadrao != null) {
            desenharImagemPreenchida(g2, backdropPadrao, x, y, largura, altura);
            return;
        }
        g2.setColor(TemaCineTrinta.FUNDO_ESCURO);
        g2.fillRect(x, y, largura, altura);
    }

    public static class Particula {
        public float x;
        public float y;
        public final float velocidadeX;
        public final float velocidadeY;
        public final float tamanho;
        public final int opacidade;

        public Particula(float x, float y, float velocidadeX, float velocidadeY, float tamanho, int opacidade) {
            this.x = x;
            this.y = y;
            this.velocidadeX = velocidadeX;
            this.velocidadeY = velocidadeY;
            this.tamanho = tamanho;
            this.opacidade = opacidade;
        }
    }

    public static Particula[] criarParticulas(int quantidade) {
        Particula[] lista = new Particula[quantidade];
        for (int i = 0; i < quantidade; i++) {
            float x = ((i * 37) % 100) / 100.0f;
            float y = ((i * 61 + 17) % 100) / 100.0f;
            float vx = ((i % 2 == 0) ? 1 : -1) * (0.008f + (i % 5) * 0.004f);
            float vy = -0.006f - (i % 4) * 0.003f;
            float tamanho = 2.0f + (i % 5) * 1.4f;
            int opacidade = 16 + (i % 4) * 9;
            lista[i] = new Particula(x, y, vx, vy, tamanho, opacidade);
        }
        return lista;
    }

    public static void desenharImagemPreenchida(Graphics2D g2, BufferedImage imagem, int dx, int dy, int dw, int dh) {
        if (imagem == null || dw <= 0 || dh <= 0) {
            return;
        }
        int iw = imagem.getWidth();
        int ih = imagem.getHeight();
        if (iw <= 0 || ih <= 0) {
            return;
        }
        double proporcaoAlvo = dw / (double) dh;
        double proporcaoImg = iw / (double) ih;
        int sx1, sy1, sx2, sy2;
        if (proporcaoImg > proporcaoAlvo) {
            int corteL = Math.max(1, (int) Math.round(ih * proporcaoAlvo));
            sx1 = Math.max(0, (iw - corteL) / 2);
            sx2 = Math.min(iw, sx1 + corteL);
            sy1 = 0;
            sy2 = ih;
        } else {
            int corteA = Math.max(1, (int) Math.round(iw / proporcaoAlvo));
            sx1 = 0;
            sx2 = iw;
            sy1 = Math.max(0, (ih - corteA) / 4);
            sy2 = Math.min(ih, sy1 + corteA);
        }
        Object interpolacaoAnterior = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(imagem, dx, dy, dx + dw, dy + dh, sx1, sy1, sx2, sy2, null);
        if (interpolacaoAnterior != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolacaoAnterior);
        }
    }

    public static void pintarAvatarPerfil(Graphics2D g2, Perfil perfil, int x, int y, int largura, int altura, int arco) {
        Color corPrimaria = TemaCineTrinta.obterCorPrimariaPerfil(perfil);
        Color corDestaque = TemaCineTrinta.obterCorDestaquePerfil(perfil);
        int estiloAvatar = TemaCineTrinta.obterEstiloAvatarPerfil(perfil);

        LinearGradientPaint fundo = new LinearGradientPaint(
            x, y, x + largura, y + altura,
            new float[]{0.0f, 1.0f},
            new Color[]{corPrimaria, corDestaque}
        );
        g2.setPaint(fundo);
        g2.fillRoundRect(x, y, largura, altura, arco, arco);

        GradientPaint reflexo = new GradientPaint(
            x, y, new Color(255, 255, 255, 46),
            x, y + altura * 0.55f, new Color(255, 255, 255, 0)
        );
        g2.setPaint(reflexo);
        g2.fillRoundRect(x, y, largura, altura / 2, arco, arco);

        float escala = largura / 100.0f;
        g2.setColor(Color.WHITE);

        switch (estiloAvatar) {
            case 0:
                g2.fillOval(Math.round(x + 25 * escala), Math.round(y + 28 * escala), Math.round(14 * escala), Math.round(14 * escala));
                g2.fillOval(Math.round(x + 61 * escala), Math.round(y + 28 * escala), Math.round(14 * escala), Math.round(14 * escala));
                g2.setStroke(new BasicStroke(Math.max(2f, 5.5f * escala), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(Math.round(x + 24 * escala), Math.round(y + 42 * escala), Math.round(52 * escala), Math.round(30 * escala), 195, 150);
                break;
            case 1:
                g2.setStroke(new BasicStroke(Math.max(1.8f, 4.0f * escala), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(Math.round(x + 17 * escala), Math.round(y + 28 * escala), Math.round(28 * escala), Math.round(19 * escala), 8, 8);
                g2.drawRoundRect(Math.round(x + 55 * escala), Math.round(y + 28 * escala), Math.round(28 * escala), Math.round(19 * escala), 8, 8);
                g2.drawLine(Math.round(x + 45 * escala), Math.round(y + 36 * escala), Math.round(x + 55 * escala), Math.round(y + 36 * escala));
                g2.drawArc(Math.round(x + 30 * escala), Math.round(y + 54 * escala), Math.round(40 * escala), Math.round(20 * escala), 195, 150);
                break;
            case 2:
                g2.fillOval(Math.round(x + 27 * escala), Math.round(y + 40 * escala), Math.round(12 * escala), Math.round(12 * escala));
                g2.fillOval(Math.round(x + 61 * escala), Math.round(y + 40 * escala), Math.round(12 * escala), Math.round(12 * escala));
                Path2D coroa = new Path2D.Float();
                coroa.moveTo(x + 26 * escala, y + 30 * escala);
                coroa.lineTo(x + 34 * escala, y + 14 * escala);
                coroa.lineTo(x + 50 * escala, y + 25 * escala);
                coroa.lineTo(x + 66 * escala, y + 14 * escala);
                coroa.lineTo(x + 74 * escala, y + 30 * escala);
                coroa.closePath();
                g2.fill(coroa);
                g2.setStroke(new BasicStroke(Math.max(1.8f, 4.5f * escala), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(Math.round(x + 30 * escala), Math.round(y + 54 * escala), Math.round(40 * escala), Math.round(22 * escala), 195, 150);
                break;
            default:
                g2.fillRoundRect(Math.round(x + 20 * escala), Math.round(y + 28 * escala), Math.round(60 * escala), Math.round(22 * escala), Math.round(14 * escala), Math.round(14 * escala));
                g2.setColor(corDestaque);
                g2.fillOval(Math.round(x + 32 * escala), Math.round(y + 34 * escala), Math.round(10 * escala), Math.round(10 * escala));
                g2.fillOval(Math.round(x + 58 * escala), Math.round(y + 34 * escala), Math.round(10 * escala), Math.round(10 * escala));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(Math.max(1.8f, 4.5f * escala), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(Math.round(x + 32 * escala), Math.round(y + 54 * escala), Math.round(36 * escala), Math.round(20 * escala), 195, 150);
                break;
        }
    }
}
