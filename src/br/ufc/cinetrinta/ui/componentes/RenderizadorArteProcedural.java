// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Renderizador procedural Java2D com cache para pôsteres, miniaturas de episódios e avatares vetoriais de perfil.
 */
public final class RenderizadorArteProcedural {

    private static final Map<String, BufferedImage> CACHE_POSTERES = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> CACHE_IMAGENS_LOCAIS = new HashMap<>();
    private static final Set<String> IMAGENS_NAO_ENCONTRADAS = new HashSet<>();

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

    public static void pintarArtePosterEmCache(Graphics2D g2, Midia midia, int x, int y, int largura, int altura) {
        if (largura <= 0 || altura <= 0 || midia == null) {
            return;
        }
        String chave = midia.getId() + "_" + midia.getGenero().name() + "_" + largura + "x" + altura;
        BufferedImage emCache = CACHE_POSTERES.get(chave);
        if (emCache == null) {
            emCache = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
            Graphics2D gc = emCache.createGraphics();
            gc.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pintarArtePosterDireto(gc, midia, 0, 0, largura, altura);
            gc.dispose();
            CACHE_POSTERES.put(chave, emCache);
        }
        g2.drawImage(emCache, x, y, null);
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
        g2.drawImage(imagem, dx, dy, dx + dw, dy + dh, sx1, sy1, sx2, sy2, null);
    }

    public static void pintarArtePosterDireto(Graphics2D g2, Midia midia, int x, int y, int largura, int altura) {
        Color primaria = TemaCineTrinta.obterCorPrimaria(midia);
        Color secundaria = TemaCineTrinta.obterCorSecundaria(midia);
        int variante = TemaCineTrinta.obterVarianteArte(midia);

        LinearGradientPaint fundoGradiente = new LinearGradientPaint(
            x, y, x + largura, y + altura,
            new float[]{0.0f, 0.55f, 1.0f},
            new Color[]{primaria, TemaCineTrinta.misturarCores(primaria, secundaria, 0.55f), secundaria}
        );
        g2.setPaint(fundoGradiente);
        g2.fillRect(x, y, largura, altura);

        RadialGradientPaint brilhoOrb = new RadialGradientPaint(
            x + largura * 0.72f, y + altura * 0.28f, Math.max(80, largura * 0.65f),
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(255, 255, 255, 48), new Color(255, 255, 255, 0)}
        );
        g2.setPaint(brilhoOrb);
        g2.fillRect(x, y, largura, altura);

        switch (variante % 6) {
            case 0:
                g2.setColor(new Color(255, 255, 255, 22));
                g2.setStroke(TemaCineTrinta.TRACO_1_5);
                g2.drawOval(x + largura / 2 - 58, y + altura / 2 - 74, 116, 116);
                g2.drawOval(x + largura / 2 - 86, y + altura / 2 - 102, 172, 172);
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillOval(x + largura - 70, y - 30, 110, 110);
                break;
            case 1:
                Path2D prisma1 = new Path2D.Float();
                prisma1.moveTo(x + largura * 0.2, y + altura * 0.15);
                prisma1.lineTo(x + largura * 0.95, y + altura * 0.42);
                prisma1.lineTo(x + largura * 0.35, y + altura * 0.72);
                prisma1.closePath();
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fill(prisma1);

                Path2D prisma2 = new Path2D.Float();
                prisma2.moveTo(x, y + altura * 0.48);
                prisma2.lineTo(x + largura * 0.68, y + altura * 0.22);
                prisma2.lineTo(x + largura * 0.55, y + altura * 0.85);
                prisma2.closePath();
                g2.setColor(new Color(0, 0, 0, 38));
                g2.fill(prisma2);
                break;
            case 2:
                g2.setColor(new Color(255, 255, 255, 26));
                for (int dx = x + 20; dx < x + largura - 14; dx += 20) {
                    for (int dy = y + 38; dy < y + altura - 75; dy += 20) {
                        g2.fillOval(dx, dy, 3, 3);
                    }
                }
                g2.setColor(new Color(255, 255, 255, 24));
                g2.fillArc(x - 30, y + altura / 2 - 30, largura + 60, 140, 0, 180);
                break;
            case 3:
                Graphics2D rotacionado = (Graphics2D) g2.create();
                rotacionado.rotate(Math.toRadians(-14), x + largura * 0.5, y + altura * 0.42);
                rotacionado.setColor(new Color(255, 255, 255, 24));
                rotacionado.fillRoundRect(x + 28, y + 48, Math.max(20, largura - 56), 86, 14, 14);
                rotacionado.setColor(new Color(255, 255, 255, 42));
                rotacionado.drawRoundRect(x + 28, y + 48, Math.max(20, largura - 56), 86, 14, 14);
                rotacionado.dispose();
                break;
            case 4:
                g2.setColor(new Color(255, 255, 255, 20));
                for (int i = -1; i < 4; i++) {
                    Path2D fita = new Path2D.Float();
                    int desloc = i * 38;
                    fita.moveTo(x + desloc, y);
                    fita.lineTo(x + desloc + 22, y);
                    fita.lineTo(x + desloc + 95, y + altura);
                    fita.lineTo(x + desloc + 73, y + altura);
                    fita.closePath();
                    g2.fill(fita);
                }
                break;
            default:
                int larguraBarra = Math.max(12, largura / 9);
                for (int i = 0; i < 6; i++) {
                    g2.setColor(new Color(255, 255, 255, 14 + (i % 3) * 8));
                    int alturaBarra = 55 + ((i * 29) % 85);
                    g2.fillRoundRect(x + 18 + i * (larguraBarra + 8), y + 48 + (90 - alturaBarra) / 2, larguraBarra, alturaBarra, 6, 6);
                }
                break;
        }
    }

    public static void pintarArteEpisodio(Graphics2D g2, Midia serie, Episodio episodio, int x, int y, int largura, int altura) {
        Color primaria = TemaCineTrinta.obterCorPrimaria(serie);
        Color secundaria = TemaCineTrinta.obterCorSecundaria(serie);
        LinearGradientPaint gradiente = new LinearGradientPaint(
            x, y, x + largura, y + altura,
            new float[]{0.0f, 1.0f},
            new Color[]{primaria, secundaria}
        );
        g2.setPaint(gradiente);
        g2.fillRect(x, y, largura, altura);

        g2.setColor(new Color(255, 255, 255, 26));
        int semente = episodio != null ? episodio.getNumeroEpisodio() : 1;
        int deslocamento = (semente * 19) % 45;
        g2.fillOval(x + largura / 2 - 28 + deslocamento, y - 16, 76, 76);
        g2.setColor(new Color(255, 255, 255, 36));
        g2.drawLine(x, y + altura - 12, x + largura, y + 14);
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
