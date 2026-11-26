// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.ClassificacaoIndicativaException;
import br.ufc.cinetrinta.exceptions.FavoritoDuplicadoException;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.reprodutor.AuxiliarArquivoMidia;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Diálogo modal para importação de vídeo local (.mp4/.mkv/.avi/.mov) diretamente pelo usuário,
 * usando o explorador nativo do sistema operacional e detecção automática de duração em MP4.
 */
final class DialogoImportarVideoLocal {

    private DialogoImportarVideoLocal() {
    }

    static void exibir(
        Window proprietario,
        Perfil perfil,
        RepositorioCatalogo repositorio,
        GerenciadorUsuarios gerenciadorUsuarios,
        ServicoAvaliacaoEFavoritos servicoEngajamento,
        Runnable aoSolicitarSalvamento,
        Runnable aoAtualizarCatalogo
    ) {
        if (perfil == null) {
            return;
        }
        JDialog dialogo = new JDialog(proprietario, "Importar Vídeo Local", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setSize(540, 455);
        dialogo.setLocationRelativeTo(proprietario);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(new Color(20, 21, 28));
        raiz.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(74, 76, 90), 1),
            new EmptyBorder(20, 24, 18, 24)
        ));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JLabel rotuloTitulo = new JLabel("Importar Vídeo Local do PC");
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        cabecalho.add(rotuloTitulo, BorderLayout.WEST);
        cabecalho.add(TemaCineTrinta.criarPainelBotaoFechar(dialogo::dispose), BorderLayout.EAST);

        JTextField campoVideo = TemaCineTrinta.criarCampoTexto();
        JTextField campoPoster = TemaCineTrinta.criarCampoTexto();
        JTextField campoTitulo = TemaCineTrinta.criarCampoTexto();
        JTextField campoDiretor = TemaCineTrinta.criarCampoTexto();
        JTextField campoAno = TemaCineTrinta.criarCampoTexto();
        campoAno.setText("2026");

        JComboBox<String> caixaTipo = new JComboBox<>(new String[]{"Filme", "Documentário"});
        JComboBox<Genero> caixaGenero = new JComboBox<>(Genero.values());
        JComboBox<ClassificacaoIndicativa> caixaClassificacao = new JComboBox<>(ClassificacaoIndicativa.values());
        TemaCineTrinta.estilizarCaixaSelecao(caixaTipo);
        TemaCineTrinta.estilizarCaixaSelecao(caixaGenero);
        TemaCineTrinta.estilizarCaixaSelecao(caixaClassificacao);

        AtomicInteger duracaoDetectadaMin = new AtomicInteger(-1);
        AtomicReference<String> caminhoAnalisadoRef = new AtomicReference<>("");
        AtomicInteger fichaAnalise = new AtomicInteger(0);

        JLabel rotuloInfoDuracao = new JLabel("Duração: detectada automaticamente em arquivos MP4");
        rotuloInfoDuracao.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        rotuloInfoDuracao.setForeground(TemaCineTrinta.TEXTO_SUAVE);
        rotuloInfoDuracao.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);

        BotaoEstilizado botaoProcurarVideo = new BotaoEstilizado("Procurar...", new Color(52, 54, 66), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoProcurarVideo.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoProcurarVideo.setBorder(new EmptyBorder(6, 10, 6, 10));
        botaoProcurarVideo.addActionListener(evento -> {
            File escolhido = AlertasInterface.escolherArquivoLocal(
                dialogo,
                "Selecionar Arquivo de Vídeo",
                campoVideo.getText(),
                "mp4", "m4v", "mkv", "avi", "mov"
            );
            if (escolhido != null) {
                String caminhoAbsoluto = escolhido.getAbsolutePath();
                campoVideo.setText(caminhoAbsoluto);
                if (campoTitulo.getText().trim().isEmpty()) {
                    String nome = escolhido.getName();
                    int ponto = nome.lastIndexOf('.');
                    campoTitulo.setText(ponto > 0 ? nome.substring(0, ponto) : nome);
                }
                duracaoDetectadaMin.set(-1);
                caminhoAnalisadoRef.set(caminhoAbsoluto);
                int token = fichaAnalise.incrementAndGet();
                rotuloInfoDuracao.setText("Duração: analisando metadados do arquivo...");
                rotuloInfoDuracao.setForeground(TemaCineTrinta.TEXTO_CINZA);

                AuxiliarArquivoMidia.detectarDuracaoMinutosAssincrono(escolhido.toPath()).thenAccept(optMin ->
                    SwingUtilities.invokeLater(() -> {
                        if (token != fichaAnalise.get() || !dialogo.isDisplayable()) {
                            return;
                        }
                        if (optMin.isPresent()) {
                            int mins = optMin.getAsInt();
                            duracaoDetectadaMin.set(mins);
                            rotuloInfoDuracao.setText("Duração detectada automaticamente: " + mins + " min");
                            rotuloInfoDuracao.setForeground(TemaCineTrinta.VERDE_DESTAQUE);
                        } else {
                            duracaoDetectadaMin.set(1);
                            rotuloInfoDuracao.setText("Duração padrão: 1 min (metadado MP4 não encontrado)");
                            rotuloInfoDuracao.setForeground(TemaCineTrinta.TEXTO_SUAVE);
                        }
                    })
                );
            }
        });

        BotaoEstilizado botaoProcurarPoster = new BotaoEstilizado("Procurar...", new Color(52, 54, 66), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoProcurarPoster.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoProcurarPoster.setBorder(new EmptyBorder(6, 10, 6, 10));
        botaoProcurarPoster.addActionListener(evento -> {
            File escolhido = AlertasInterface.escolherArquivoLocal(
                dialogo,
                "Selecionar Pôster (Opcional)",
                campoPoster.getText(),
                "png", "jpg", "jpeg", "webp"
            );
            if (escolhido != null) {
                campoPoster.setText(escolhido.getAbsolutePath());
            }
        });

        formulario.add(envolverComProcurar("Arquivo de Vídeo (.mp4, .mkv, .avi, .mov) *", campoVideo, botaoProcurarVideo));
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(envolverComProcurar("Imagem de Pôster (opcional)", campoPoster, botaoProcurarPoster));
        formulario.add(Box.createVerticalStrut(8));

        JPanel grade = new JPanel(new GridLayout(0, 2, 10, 8));
        grade.setOpaque(false);
        grade.add(TemaCineTrinta.envolverCampoComRotulo("Título *", campoTitulo));
        grade.add(TemaCineTrinta.envolverCampoComRotulo("Tipo", caixaTipo));
        grade.add(TemaCineTrinta.envolverCampoComRotulo("Gênero", caixaGenero));
        grade.add(TemaCineTrinta.envolverCampoComRotulo("Classificação (RN02)", caixaClassificacao));
        grade.add(TemaCineTrinta.envolverCampoComRotulo("Ano", campoAno));
        grade.add(TemaCineTrinta.envolverCampoComRotulo("Diretor / Tema", campoDiretor));
        formulario.add(grade);
        formulario.add(Box.createVerticalStrut(10));
        formulario.add(rotuloInfoDuracao);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rodape.setOpaque(false);
        BotaoEstilizado botaoCancelar = new BotaoEstilizado("Cancelar", new Color(52, 54, 66), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoCancelar.addActionListener(evento -> dialogo.dispose());

        BotaoEstilizado botaoConfirmar = new BotaoEstilizado("Importar e Salvar", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.CONFIRMADO);
        botaoConfirmar.addActionListener(evento -> {
            String caminhoVideo = campoVideo.getText().trim();
            if (caminhoVideo.isEmpty()) {
                AlertasInterface.exibirErro(dialogo, "Arquivo obrigatório", "Selecione um arquivo de vídeo no seu computador.");
                return;
            }
            Path arquivoVideo;
            try {
                arquivoVideo = Paths.get(caminhoVideo);
            } catch (Exception ex) {
                AlertasInterface.exibirErro(dialogo, "Caminho inválido", "O caminho do vídeo informado é inválido.");
                return;
            }
            if (!Files.isRegularFile(arquivoVideo)) {
                AlertasInterface.exibirErro(dialogo, "Arquivo não encontrado", "O arquivo selecionado não existe no disco:\n" + caminhoVideo);
                return;
            }
            String titulo = campoTitulo.getText().trim();
            if (titulo.isEmpty()) {
                AlertasInterface.exibirErro(dialogo, "Título obrigatório", "Informe o título para a mídia importada.");
                return;
            }
            int ano;
            try {
                ano = Integer.parseInt(campoAno.getText().trim());
                if (ano < 1888 || ano > 2100) {
                    throw new NumberFormatException("Intervalo inválido");
                }
            } catch (NumberFormatException ex) {
                AlertasInterface.exibirErro(dialogo, "Ano inválido", "Informe um Ano válido entre 1888 e 2100.");
                return;
            }

            int duracao = duracaoDetectadaMin.get();
            if (duracao <= 0 || !caminhoVideo.equals(caminhoAnalisadoRef.get())) {
                OptionalInt leituraRapida = AuxiliarArquivoMidia.detectarDuracaoMp4Minutos(arquivoVideo);
                duracao = leituraRapida.orElse(1);
            }

            String id = "LOC-" + (System.currentTimeMillis() % 1000000);
            String poster = campoPoster.getText().trim();
            String extra = campoDiretor.getText().trim();
            Genero genero = (Genero) caixaGenero.getSelectedItem();
            ClassificacaoIndicativa classificacao = (ClassificacaoIndicativa) caixaClassificacao.getSelectedItem();

            Midia nova = "Documentário".equals(caixaTipo.getSelectedItem())
                ? new Documentario(id, titulo, "Vídeo local importado pelo usuário (" + arquivoVideo.getFileName() + ").",
                    genero != null ? genero : Genero.DOCUMENTARIO, classificacao, ano, poster, caminhoVideo,
                    extra.isEmpty() ? "Arquivo Local" : extra, duracao)
                : new Filme(id, titulo, "Vídeo local importado pelo usuário (" + arquivoVideo.getFileName() + ").",
                    genero, classificacao, ano, poster, caminhoVideo,
                    extra.isEmpty() ? "Arquivo Local" : extra, duracao);

            try {
                gerenciadorUsuarios.validarAcessoEtario(perfil, nova);
            } catch (ClassificacaoIndicativaException ex) {
                AlertasInterface.exibirErro(dialogo, "Bloqueio Parental (RN02)", ex.getMessage());
                return;
            }

            repositorio.cadastrarMidia(nova);
            try {
                servicoEngajamento.adicionarAosFavoritos(perfil, nova);
            } catch (FavoritoDuplicadoException ignorado) {
            }
            if (aoSolicitarSalvamento != null) {
                aoSolicitarSalvamento.run();
            }
            dialogo.dispose();
            if (aoAtualizarCatalogo != null) {
                aoAtualizarCatalogo.run();
            }
            AlertasInterface.exibirInformacao(
                proprietario,
                "Vídeo Local Importado",
                "\"" + titulo + "\" foi adicionado ao catálogo e à sua lista.\nClique em Assistir para reproduzi-lo."
            );
        });

        rodape.add(botaoCancelar);
        rodape.add(botaoConfirmar);

        raiz.add(cabecalho, BorderLayout.NORTH);
        raiz.add(formulario, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        raiz.registerKeyboardAction(
            evento -> dialogo.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialogo.setContentPane(raiz);
        dialogo.setVisible(true);
    }

    private static JPanel envolverComProcurar(String rotulo, JTextField campo, BotaoEstilizado botao) {
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.add(campo, BorderLayout.CENTER);
        linha.add(botao, BorderLayout.EAST);
        return TemaCineTrinta.envolverCampoComRotulo(rotulo, linha);
    }
}
