// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.reprodutor;

import java.awt.Component;
import java.awt.Desktop;
import java.awt.Window;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import javax.swing.SwingUtilities;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;

/**
 * Utilitários para resolução de arquivos locais e abertura no player padrão do sistema operacional.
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
        if (minusculo.startsWith("http://") || minusculo.startsWith("https://")) {
            return null;
        }
        try {
            Path caminho = Paths.get(limpo);
            return Files.isRegularFile(caminho) ? caminho : null;
        } catch (Exception ignorado) {
            return null;
        }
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
