// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.File;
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
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.FavoritoDuplicadoException;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Diálogos modais padronizados com o tema escuro do CineTrinta e seletor nativo de arquivos.
 */
public final class AlertasInterface {

    private AlertasInterface() {
    }

    public static void exibirErro(Window proprietario, String titulo, String mensagem) {
        exibirDialogo(proprietario, titulo, mensagem, TemaCineTrinta.VERMELHO_MARCA);
    }

    public static void exibirInformacao(Window proprietario, String titulo, String mensagem) {
        exibirDialogo(proprietario, titulo, mensagem, TemaCineTrinta.VERDE_DESTAQUE);
    }

    /**
     * Alterna uma mídia na lista de favoritos do perfil sem duplicar a lógica entre controlador e modais.
     */
    public static boolean alternarFavorito(Window proprietario, Perfil perfil, Midia midia, ServicoAvaliacaoEFavoritos engajamento) {
        if (perfil == null || midia == null || engajamento == null) {
            return false;
        }
        if (perfil.getMinhaListaFavoritos().contains(midia)) {
            engajamento.removerDosFavoritos(perfil, midia);
            return false;
        }
        try {
            engajamento.adicionarAosFavoritos(perfil, midia);
        } catch (FavoritoDuplicadoException ex) {
            exibirErro(proprietario, "Minha Lista", ex.getMessage());
        }
        return perfil.getMinhaListaFavoritos().contains(midia);
    }

    /**
     * Abre o seletor de arquivos nativo do sistema operacional ({@link FileDialog}) com filtro de extensões.
     */
    public static File escolherArquivoLocal(Window proprietario, String titulo, String caminhoInicial, String... extensoes) {
        FileDialog seletor;
        if (proprietario instanceof Dialog dialogo) {
            seletor = new FileDialog(dialogo, titulo, FileDialog.LOAD);
        } else if (proprietario instanceof Frame janela) {
            seletor = new FileDialog(janela, titulo, FileDialog.LOAD);
        } else {
            seletor = new FileDialog((Frame) null, titulo, FileDialog.LOAD);
        }
        try {
            if (caminhoInicial != null && !caminhoInicial.isBlank()) {
                File atual = new File(caminhoInicial.trim());
                if (atual.isDirectory()) {
                    seletor.setDirectory(atual.getAbsolutePath());
                } else if (atual.getParentFile() != null && atual.getParentFile().isDirectory()) {
                    seletor.setDirectory(atual.getParentFile().getAbsolutePath());
                }
            }
            if (extensoes != null && extensoes.length > 0) {
                StringBuilder padrao = new StringBuilder();
                String[] normalizadas = new String[extensoes.length];
                for (int i = 0; i < extensoes.length; i++) {
                    String extensao = extensoes[i] != null ? extensoes[i].trim().toLowerCase(Locale.ROOT) : "";
                    if (extensao.startsWith(".")) {
                        extensao = extensao.substring(1);
                    }
                    normalizadas[i] = extensao;
                    if (!extensao.isEmpty()) {
                        if (padrao.length() > 0) {
                            padrao.append(';');
                        }
                        padrao.append("*.").append(extensao);
                    }
                }
                if (padrao.length() > 0) {
                    seletor.setFile(padrao.toString());
                    seletor.setFilenameFilter((pasta, nome) -> {
                        if (nome == null) {
                            return false;
                        }
                        String minusculo = nome.toLowerCase(Locale.ROOT);
                        for (String extensao : normalizadas) {
                            if (!extensao.isEmpty() && minusculo.endsWith("." + extensao)) {
                                return true;
                            }
                        }
                        return false;
                    });
                }
            }
            seletor.setVisible(true);
            String diretorio = seletor.getDirectory();
            String arquivo = seletor.getFile();
            if (diretorio == null || arquivo == null) {
                return null;
            }
            return new File(diretorio, arquivo);
        } finally {
            seletor.dispose();
        }
    }

    public static boolean confirmarAcao(Window proprietario, String titulo, String mensagem) {
        final boolean[] confirmado = {false};
        JDialog dialogo = new JDialog(proprietario, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setSize(440, 210);
        dialogo.setLocationRelativeTo(proprietario);

        JPanel raiz = criarPainelRaiz(titulo, mensagem, TemaCineTrinta.VERMELHO_MARCA);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setOpaque(false);

        BotaoEstilizado botaoCancelar = new BotaoEstilizado("Cancelar", new Color(56, 58, 70), TemaCineTrinta.TEXTO_BRANCO, BotaoEstilizado.TipoIcone.NENHUM);
        botaoCancelar.addActionListener(evento -> dialogo.dispose());

        BotaoEstilizado botaoConfirmar = new BotaoEstilizado("Confirmar", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.CONFIRMADO);
        botaoConfirmar.addActionListener(evento -> {
            confirmado[0] = true;
            dialogo.dispose();
        });

        acoes.add(botaoCancelar);
        acoes.add(botaoConfirmar);
        raiz.add(acoes, BorderLayout.SOUTH);
        raiz.registerKeyboardAction(
            evento -> dialogo.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialogo.setContentPane(raiz);
        dialogo.setVisible(true);
        return confirmado[0];
    }

    private static void exibirDialogo(Window proprietario, String titulo, String mensagem, Color corDestaque) {
        JDialog dialogo = new JDialog(proprietario, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setSize(470, 235);
        dialogo.setLocationRelativeTo(proprietario);

        JPanel raiz = criarPainelRaiz(titulo, mensagem, corDestaque);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acoes.setOpaque(false);

        BotaoEstilizado botaoEntendi = new BotaoEstilizado("Entendi", corDestaque, Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoEntendi.addActionListener(evento -> dialogo.dispose());
        acoes.add(botaoEntendi);

        raiz.add(acoes, BorderLayout.SOUTH);
        raiz.registerKeyboardAction(
            evento -> dialogo.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        dialogo.setContentPane(raiz);
        dialogo.setVisible(true);
    }

    private static JPanel criarPainelRaiz(String titulo, String mensagem, Color corDestaque) {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(new Color(20, 20, 26));
        raiz.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(corDestaque, 1),
            new EmptyBorder(20, 24, 18, 24)
        ));

        JPanel cabecalho = new JPanel();
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.setOpaque(false);

        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        cabecalho.add(rotuloTitulo);
        cabecalho.add(Box.createVerticalStrut(4));

        JTextArea corpo = new JTextArea(mensagem != null ? mensagem : "");
        corpo.setEditable(false);
        corpo.setFocusable(false);
        corpo.setOpaque(false);
        corpo.setLineWrap(true);
        corpo.setWrapStyleWord(true);
        corpo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        corpo.setForeground(TemaCineTrinta.TEXTO_CINZA);

        JScrollPane rolagem = new JScrollPane(corpo);
        TemaCineTrinta.configurarRolagemVertical(rolagem, new Color(20, 21, 28), 16);
        rolagem.getViewport().setOpaque(false);

        raiz.add(cabecalho, BorderLayout.NORTH);
        raiz.add(rolagem, BorderLayout.CENTER);
        return raiz;
    }
}
