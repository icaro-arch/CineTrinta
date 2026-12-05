// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.CatalogoDemonstracao;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.GerenciadorLayoutQuebra;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta.PainelRolavel;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Painel esquerdo do modo administrador responsável pelo CRUD do catálogo
 * (RF01).
 */
final class PainelCrudCatalogoAdmin extends JPanel {
    private final RepositorioCatalogo repositorio;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final Runnable aoAlterarDados;

    private final JComboBox<String> caixaTipo = new JComboBox<>(new String[] { "Filme", "Série", "Documentário" });
    private final JTextField campoTitulo = TemaCineTrinta.criarCampoTexto();
    private final JTextArea areaSinopse = TemaCineTrinta.criarAreaTexto();
    private final JComboBox<Genero> caixaGenero = new JComboBox<>(Genero.values());
    private final JComboBox<ClassificacaoIndicativa> caixaClassificacao = new JComboBox<>(
            ClassificacaoIndicativa.values());
    private final JTextField campoAno = TemaCineTrinta.criarCampoTexto();
    private final JTextField campoDuracaoOuTemps = TemaCineTrinta.criarCampoTexto();
    private final JLabel rotuloCampoEspecifico = TemaCineTrinta.criarRotuloFormulario("Diretor");
    private final JLabel rotuloCampoDuracao = TemaCineTrinta.criarRotuloFormulario("Duração (min)");
    private final JTextField campoEspecifico = TemaCineTrinta.criarCampoTexto();
    private final JTextField campoPoster = TemaCineTrinta.criarCampoTexto();
    private final JTextField campoCaminhoMidia = TemaCineTrinta.criarCampoTexto();
    private final DefaultListModel<Midia> modeloListaCatalogo = new DefaultListModel<>();
    private final JList<Midia> listaCatalogo = new JList<>(modeloListaCatalogo);
    private final BotaoEstilizado botaoGerenciarEpisodios = new BotaoEstilizado("Episódios...", new Color(46, 48, 60),
            Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);

    private String idEmEdicao = null;
    private List<Temporada> rascunhoTemporadas = null;

    PainelCrudCatalogoAdmin(
            RepositorioCatalogo repositorio,
            GerenciadorUsuarios gerenciadorUsuarios,
            Runnable aoAlterarDados) {
        this.repositorio = repositorio;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.aoAlterarDados = aoAlterarDados;

        setLayout(new BorderLayout());
        setOpaque(false);
        add(construirCartao(), BorderLayout.CENTER);

        caixaTipo.addActionListener(evento -> atualizarRotulosDinamicos());
        atualizarRotulosDinamicos();
    }

    void atualizarListaCatalogo() {
        modeloListaCatalogo.clear();
        for (Midia midia : repositorio.listarTodas()) {
            modeloListaCatalogo.addElement(midia);
        }
    }

    private JPanel construirCartao() {
        JPanel cartao = TemaCineTrinta.criarCartaoSuperficie("Catálogo de Mídias");

        TemaCineTrinta.estilizarCaixaSelecao(caixaTipo);
        TemaCineTrinta.estilizarCaixaSelecao(caixaGenero);
        TemaCineTrinta.estilizarCaixaSelecao(caixaClassificacao);

        campoAno.setText("2026");
        campoDuracaoOuTemps.setText("115");

        JPanel formularioTopo = new JPanel();
        formularioTopo.setLayout(new BoxLayout(formularioTopo, BoxLayout.Y_AXIS));
        formularioTopo.setOpaque(false);
        formularioTopo.add(construirLinhasFormulario());
        formularioTopo.add(construirBotoesFormulario());

        PainelRolavel interno = new PainelRolavel() {
            @Override
            public boolean getScrollableTracksViewportHeight() {
                return getParent() instanceof JViewport viewport
                        && viewport.getHeight() > getPreferredSize().height;
            }
        };
        interno.setLayout(new BorderLayout(0, 8));
        interno.setOpaque(false);
        interno.add(formularioTopo, BorderLayout.NORTH);
        interno.add(construirSecaoListaCatalogo(), BorderLayout.CENTER);

        JScrollPane rolagemCrud = new JScrollPane(interno);
        TemaCineTrinta.configurarRolagemVertical(rolagemCrud, null, 18);

        cartao.add(rolagemCrud, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel construirLinhasFormulario() {
        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);

        JPanel linha1 = TemaCineTrinta.envolverCampoComRotulo("Tipo da Mídia", caixaTipo);
        JPanel linha2 = criarLinhaDuasColunas(
                TemaCineTrinta.envolverCampoComRotulo("Título", campoTitulo),
                TemaCineTrinta.envolverCampoComRotulo("Ano de Lançamento", campoAno));
        JPanel linha3 = criarLinhaDuasColunas(
                TemaCineTrinta.envolverCampoComRotulo("Gênero", caixaGenero),
                TemaCineTrinta.envolverCampoComRotulo("Classificação Indicativa", caixaClassificacao));
        JPanel linha4 = criarLinhaDuasColunas(
                TemaCineTrinta.envolverCampoComRotulo(rotuloCampoEspecifico, campoEspecifico),
                TemaCineTrinta.envolverCampoComRotulo(rotuloCampoDuracao, campoDuracaoOuTemps));

        JScrollPane rolagemSinopse = new JScrollPane(areaSinopse);
        TemaCineTrinta.configurarRolagemVertical(rolagemSinopse, new Color(14, 14, 19), 0);
        rolagemSinopse.setPreferredSize(new Dimension(180, 62));

        JPanel caixaSinopse = TemaCineTrinta.criarCaixaArredondada(new Color(14, 14, 19), new Color(56, 58, 72), 8);
        caixaSinopse.setLayout(new BorderLayout());
        caixaSinopse.setBorder(new EmptyBorder(3, 4, 3, 4));
        caixaSinopse.add(rolagemSinopse, BorderLayout.CENTER);

        JPanel linha5 = criarLinhaDuasColunas(
                TemaCineTrinta.envolverCampoComRotulo("Sinopse", caixaSinopse),
                TemaCineTrinta.envolverCampoComRotulo("Pôster (caminho local)",
                        criarLinhaProcurar(campoPoster, "Selecionar Imagem de Pôster", "png", "jpg", "jpeg", "webp")));

        JPanel linhaCaminhoMidia = criarLinhaProcurar(campoCaminhoMidia, "Selecionar Vídeo Local", "mp4", "m4v", "mkv",
                "avi", "mov");

        formulario.add(linha1);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(linha2);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(linha3);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(linha4);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(linha5);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(TemaCineTrinta.envolverCampoComRotulo("Caminho do Vídeo Local (opcional)", linhaCaminhoMidia));
        return formulario;
    }

    private static JPanel criarLinhaDuasColunas(JPanel esquerda, JPanel direita) {
        JPanel linha = new JPanel(new GridLayout(1, 2, 10, 0));
        linha.setOpaque(false);
        linha.add(esquerda);
        linha.add(direita);
        return linha;
    }

    private JPanel criarLinhaProcurar(
            JTextField campoAlvo,
            String tituloDialogo,
            String... extensoes) {
        JPanel linha = new JPanel(new BorderLayout(6, 0));
        linha.setOpaque(false);
        BotaoEstilizado botaoProcurar = new BotaoEstilizado("Procurar...", new Color(46, 48, 60), Color.WHITE,
                BotaoEstilizado.TipoIcone.NENHUM);
        botaoProcurar.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoProcurar.setBorder(new EmptyBorder(6, 12, 6, 12));
        botaoProcurar.addActionListener(evento -> escolherArquivo(tituloDialogo, campoAlvo, extensoes));
        linha.add(campoAlvo, BorderLayout.CENTER);
        linha.add(botaoProcurar, BorderLayout.EAST);
        return linha;
    }

    private JPanel construirBotoesFormulario() {
        JPanel botoesFormulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        botoesFormulario.setOpaque(false);
        BotaoEstilizado botaoSalvar = new BotaoEstilizado("Cadastrar / Salvar", TemaCineTrinta.VERMELHO_MARCA,
                Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
        botaoSalvar.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        botaoSalvar.addActionListener(evento -> salvarMidiaFormulario());

        botaoGerenciarEpisodios.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        botaoGerenciarEpisodios.setBorder(new EmptyBorder(10, 14, 10, 14));
        botaoGerenciarEpisodios.addActionListener(evento -> abrirDialogoGerenciarEpisodios());

        BotaoEstilizado botaoLimpar = new BotaoEstilizado("Limpar", new Color(48, 50, 62), Color.WHITE,
                BotaoEstilizado.TipoIcone.NENHUM);
        botaoLimpar.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        botaoLimpar.setBorder(new EmptyBorder(10, 16, 10, 16));
        botaoLimpar.addActionListener(evento -> limparFormulario());

        botoesFormulario.add(botaoSalvar);
        botoesFormulario.add(botaoGerenciarEpisodios);
        botoesFormulario.add(botaoLimpar);
        return botoesFormulario;
    }

    private JPanel construirSecaoListaCatalogo() {
        listaCatalogo.setBackground(new Color(17, 18, 24));
        listaCatalogo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        listaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCatalogo.setFixedCellHeight(38);
        listaCatalogo.setBorder(null);
        listaCatalogo.setCellRenderer(new RenderizadorListaCatalogo());

        JScrollPane rolagemLista = new JScrollPane(listaCatalogo);
        TemaCineTrinta.configurarRolagemVertical(rolagemLista, new Color(17, 18, 24), 0);

        JPanel caixaLista = TemaCineTrinta.criarCaixaArredondada(new Color(17, 18, 24), new Color(50, 52, 64), 10);
        caixaLista.setLayout(new BorderLayout());
        caixaLista.setBorder(new EmptyBorder(3, 3, 3, 3));
        caixaLista.setPreferredSize(new Dimension(200, 185));
        caixaLista.setMinimumSize(new Dimension(200, 140));
        caixaLista.add(rolagemLista, BorderLayout.CENTER);

        JPanel acoesLista = new JPanel(new GerenciadorLayoutQuebra(FlowLayout.RIGHT, 8, 6));
        acoesLista.setOpaque(false);
        BotaoEstilizado botaoPopularDemo = new BotaoEstilizado("Adicionar Catálogo Demo", new Color(46, 86, 58),
                Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
        botaoPopularDemo.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoPopularDemo.setBorder(new EmptyBorder(7, 28, 7, 12));
        botaoPopularDemo.addActionListener(evento -> popularCatalogoDemonstracao());

        BotaoEstilizado botaoEditar = new BotaoEstilizado("Editar Selecionada", new Color(44, 46, 58), Color.WHITE,
                BotaoEstilizado.TipoIcone.NENHUM);
        botaoEditar.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoEditar.setBorder(new EmptyBorder(7, 14, 7, 14));
        botaoEditar.addActionListener(evento -> carregarSelecionadaParaEdicao());

        BotaoEstilizado botaoRemover = new BotaoEstilizado("Remover", new Color(115, 28, 34), Color.WHITE,
                BotaoEstilizado.TipoIcone.NENHUM);
        botaoRemover.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoRemover.setBorder(new EmptyBorder(7, 14, 7, 14));
        botaoRemover.addActionListener(evento -> removerSelecionada());

        acoesLista.add(botaoPopularDemo);
        acoesLista.add(botaoEditar);
        acoesLista.add(botaoRemover);

        JPanel baseLista = new JPanel(new BorderLayout(0, 4));
        baseLista.setOpaque(false);
        baseLista.setPreferredSize(new Dimension(200, 236));
        JLabel rotuloLista = new JLabel("Acervo Atual");
        rotuloLista.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        rotuloLista.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloLista.setBorder(new EmptyBorder(4, 0, 4, 0));
        baseLista.add(rotuloLista, BorderLayout.NORTH);
        baseLista.add(caixaLista, BorderLayout.CENTER);
        baseLista.add(acoesLista, BorderLayout.SOUTH);
        return baseLista;
    }

    private void atualizarRotulosDinamicos() {
        String tipo = (String) caixaTipo.getSelectedItem();
        boolean ehSerie = "Série".equals(tipo);
        botaoGerenciarEpisodios.setVisible(ehSerie);
        boolean serieComEstrutura = ehSerie && ((rascunhoTemporadas != null && !rascunhoTemporadas.isEmpty())
                || (idEmEdicao != null && repositorio.buscarPorId(idEmEdicao) instanceof Serie antiga
                        && !antiga.getTemporadas().isEmpty()));
        campoDuracaoOuTemps.setEditable(!serieComEstrutura);
        if (ehSerie) {
            rotuloCampoEspecifico.setText("Criador / Showrunner");
            rotuloCampoDuracao.setText("Qtd Temporadas");
            if (idEmEdicao == null) {
                campoDuracaoOuTemps.setText("1");
            }
        } else if ("Documentário".equals(tipo)) {
            rotuloCampoEspecifico.setText("Tema Abordado");
            rotuloCampoDuracao.setText("Duração (min)");
            if (idEmEdicao == null) {
                campoDuracaoOuTemps.setText("85");
            }
        } else {
            rotuloCampoEspecifico.setText("Diretor");
            rotuloCampoDuracao.setText("Duração (min)");
            if (idEmEdicao == null) {
                campoDuracaoOuTemps.setText("115");
            }
        }
    }

    private void salvarMidiaFormulario() {
        String titulo = campoTitulo.getText().trim();
        if (titulo.isEmpty()) {
            AlertasInterface.exibirErro(SwingUtilities.getWindowAncestor(this), "Dados obrigatórios",
                    "Informe o título da obra.");
            return;
        }
        String sinopse = areaSinopse.getText().trim();
        if (sinopse.isEmpty()) {
            sinopse = "Produção cadastrada no catálogo do CineTrinta.";
        }
        int ano;
        int valorNumerico;
        try {
            ano = Integer.parseInt(campoAno.getText().trim());
            valorNumerico = Integer.parseInt(campoDuracaoOuTemps.getText().trim());
            if (ano < 1888 || ano > 2100 || valorNumerico <= 0) {
                throw new NumberFormatException("Intervalo inválido");
            }
        } catch (NumberFormatException ex) {
            AlertasInterface.exibirErro(
                    SwingUtilities.getWindowAncestor(this),
                    "Valores numéricos inválidos",
                    "Informe um Ano válido (1888-2100) e Duração/Temporadas maior que zero.");
            return;
        }

        String id = idEmEdicao != null ? idEmEdicao : gerarIdUnico();

        Midia nova = construirMidiaFormulario(id, titulo, sinopse, ano, valorNumerico);

        if (idEmEdicao != null) {
            repositorio.atualizarMidia(idEmEdicao, nova);
            sincronizarFavoritosContas(idEmEdicao, nova);
        } else {
            repositorio.cadastrarMidia(nova);
        }

        limparFormulario();
        notificarAlteracaoDados();
    }

    private String gerarIdUnico() {
        long base = System.currentTimeMillis() % 100000;
        String candidato = "MID-" + base;
        int sufixo = 1;
        while (repositorio.buscarPorId(candidato) != null) {
            candidato = "MID-" + base + "-" + sufixo++;
        }
        return candidato;
    }

    private Midia construirMidiaFormulario(String id, String titulo, String sinopse, int ano, int valorNumerico) {
        String extra = campoEspecifico.getText().trim();
        String poster = campoPoster.getText().trim();
        String caminhoMidia = campoCaminhoMidia.getText().trim();
        Genero genero = (Genero) caixaGenero.getSelectedItem();
        ClassificacaoIndicativa classificacao = (ClassificacaoIndicativa) caixaClassificacao.getSelectedItem();
        String tipo = (String) caixaTipo.getSelectedItem();

        if ("Série".equals(tipo)) {
            Serie serie = new Serie(
                    id, titulo, sinopse, genero, classificacao, ano, poster, caminhoMidia,
                    extra.isEmpty() ? "Não informado" : extra);
            if (rascunhoTemporadas != null && !rascunhoTemporadas.isEmpty()) {
                serie.setTemporadas(rascunhoTemporadas);
            } else if (idEmEdicao != null && repositorio.buscarPorId(idEmEdicao) instanceof Serie antiga
                    && !antiga.getTemporadas().isEmpty()) {
                serie.setTemporadas(antiga.getTemporadas());
            } else {
                int numTemps = Math.min(8, Math.max(1, valorNumerico));
                for (int t = 1; t <= numTemps; t++) {
                    Temporada temp = new Temporada(t);
                    temp.adicionarEpisodio(new Episodio(
                            1,
                            "Episódio 1",
                            "Episódio de estreia da temporada " + t + " de " + titulo + ".",
                            45,
                            caminhoMidia));
                    serie.adicionarTemporada(temp);
                }
            }
            return serie;
        }
        if ("Documentário".equals(tipo)) {
            return new Documentario(
                    id, titulo, sinopse,
                    genero != null ? genero : Genero.DOCUMENTARIO,
                    classificacao, ano, poster, caminhoMidia,
                    extra.isEmpty() ? "Documental" : extra,
                    valorNumerico);
        }
        return new Filme(
                id, titulo, sinopse, genero, classificacao, ano, poster, caminhoMidia,
                extra.isEmpty() ? "Não informado" : extra,
                valorNumerico);
    }

    private void abrirDialogoGerenciarEpisodios() {
        Window proprietario = SwingUtilities.getWindowAncestor(this);
        if (rascunhoTemporadas == null) {
            rascunhoTemporadas = new ArrayList<>();
            if (idEmEdicao != null && repositorio.buscarPorId(idEmEdicao) instanceof Serie antiga) {
                for (Temporada temp : antiga.getTemporadas()) {
                    Temporada copia = new Temporada(temp.getNumeroTemporada());
                    for (Episodio ep : temp.getEpisodios()) {
                        copia.adicionarEpisodio(new Episodio(ep.getNumeroEpisodio(), ep.getTitulo(), ep.getResumo(),
                                ep.getDuracaoMinutos(), ep.getCaminhoMidia()));
                    }
                    rascunhoTemporadas.add(copia);
                }
            } else {
                Temporada temp1 = new Temporada(1);
                temp1.adicionarEpisodio(
                        new Episodio(1, "Episódio 1", "Primeiro episódio.", 45, campoCaminhoMidia.getText().trim()));
                rascunhoTemporadas.add(temp1);
            }
        }

        JDialog dialogo = new JDialog(proprietario, "Gerenciar Episódios", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setSize(580, 440);
        dialogo.setLocationRelativeTo(this);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(TemaCineTrinta.FUNDO_SUPERFICIE);
        raiz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(62, 64, 78), 1),
                new EmptyBorder(16, 18, 16, 18)));
        raiz.registerKeyboardAction(
                evento -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        DefaultListModel<String> modeloListaEp = new DefaultListModel<>();
        JList<String> listaEp = new JList<>(modeloListaEp);
        listaEp.setBackground(new Color(17, 18, 24));
        listaEp.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        listaEp.setSelectionBackground(TemaCineTrinta.VERMELHO_MARCA);
        listaEp.setSelectionForeground(Color.WHITE);
        listaEp.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        listaEp.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                JLabel item = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, false);
                item.setBorder(new EmptyBorder(6, 10, 6, 10));
                item.setOpaque(true);
                item.setBackground(isSelected ? TemaCineTrinta.VERMELHO_MARCA
                        : (index % 2 == 0 ? new Color(17, 18, 24) : new Color(22, 24, 32)));
                item.setForeground(isSelected ? Color.WHITE : TemaCineTrinta.TEXTO_BRANCO);
                return item;
            }
        });

        Runnable recarregarLista = () -> {
            modeloListaEp.clear();
            for (Temporada temp : rascunhoTemporadas) {
                for (Episodio ep : temp.getEpisodios()) {
                    modeloListaEp.addElement("T" + temp.getNumeroTemporada() + ":E" + ep.getNumeroEpisodio()
                            + " - " + ep.getTitulo() + " (" + ep.getDuracaoMinutos() + " min)");
                }
            }
            campoDuracaoOuTemps.setText(String.valueOf(Math.max(1, rascunhoTemporadas.size())));
            campoDuracaoOuTemps.setEditable(false);
        };
        recarregarLista.run();

        JTextField campoNumTemp = TemaCineTrinta.criarCampoTexto();
        campoNumTemp.setText(String.valueOf(Math.max(1, rascunhoTemporadas.size())));
        JTextField campoTituloEp = TemaCineTrinta.criarCampoTexto();
        JTextField campoDurEp = TemaCineTrinta.criarCampoTexto();
        campoDurEp.setText("45");
        JTextField campoCaminhoEp = TemaCineTrinta.criarCampoTexto();

        JPanel gradeAdicionar = new JPanel(new GridLayout(2, 2, 8, 8));
        gradeAdicionar.setOpaque(false);
        gradeAdicionar.add(TemaCineTrinta.envolverCampoComRotulo("Temporada Nº", campoNumTemp));
        gradeAdicionar.add(TemaCineTrinta.envolverCampoComRotulo("Título do Episódio", campoTituloEp));
        gradeAdicionar.add(TemaCineTrinta.envolverCampoComRotulo("Duração (min)", campoDurEp));
        gradeAdicionar.add(TemaCineTrinta.envolverCampoComRotulo("Arquivo Local (opcional)", campoCaminhoEp));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        botoes.setOpaque(false);

        BotaoEstilizado botaoAdicionar = new BotaoEstilizado("Adicionar Episódio", TemaCineTrinta.VERMELHO_MARCA,
                Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
        botaoAdicionar.addActionListener(evento -> {
            try {
                int numTemp = Math.max(1, Integer.parseInt(campoNumTemp.getText().trim()));
                int duracao = Math.max(1, Integer.parseInt(campoDurEp.getText().trim()));
                String tituloEp = campoTituloEp.getText().trim();
                if (tituloEp.isEmpty()) {
                    tituloEp = "Episódio";
                }
                Temporada alvo = null;
                for (Temporada temp : rascunhoTemporadas) {
                    if (temp.getNumeroTemporada() == numTemp) {
                        alvo = temp;
                        break;
                    }
                }
                if (alvo == null) {
                    alvo = new Temporada(numTemp);
                    rascunhoTemporadas.add(alvo);
                }
                int proximoNum = alvo.getEpisodios().size() + 1;
                alvo.adicionarEpisodio(new Episodio(proximoNum, tituloEp, tituloEp + " (T" + numTemp + ").", duracao,
                        campoCaminhoEp.getText().trim()));
                campoTituloEp.setText("");
                campoCaminhoEp.setText("");
                recarregarLista.run();
            } catch (NumberFormatException ex) {
                AlertasInterface.exibirErro(dialogo, "Dados inválidos",
                        "Informe números válidos para Temporada e Duração.");
            }
        });

        BotaoEstilizado botaoRemoverEp = new BotaoEstilizado("Remover Selecionado", new Color(115, 28, 34), Color.WHITE,
                BotaoEstilizado.TipoIcone.NENHUM);
        botaoRemoverEp.addActionListener(evento -> {
            int selecionado = listaEp.getSelectedIndex();
            if (selecionado < 0)
                return;
            int indice = 0;
            for (Temporada temp : rascunhoTemporadas) {
                for (int i = 0; i < temp.getEpisodios().size(); i++) {
                    if (indice == selecionado) {
                        temp.getEpisodios().remove(i);
                        recarregarLista.run();
                        return;
                    }
                    indice++;
                }
            }
        });

        BotaoEstilizado botaoConcluir = new BotaoEstilizado("Concluir", new Color(46, 48, 60), Color.WHITE,
                BotaoEstilizado.TipoIcone.CONFIRMADO);
        botaoConcluir.addActionListener(evento -> dialogo.dispose());

        botoes.add(botaoRemoverEp);
        botoes.add(botaoAdicionar);
        botoes.add(botaoConcluir);

        JPanel rodape = new JPanel(new BorderLayout(0, 8));
        rodape.setOpaque(false);
        rodape.add(gradeAdicionar, BorderLayout.CENTER);
        rodape.add(botoes, BorderLayout.SOUTH);

        JScrollPane rolagemListaEp = new JScrollPane(listaEp);
        TemaCineTrinta.configurarRolagemVertical(rolagemListaEp, new Color(17, 18, 24), 16);
        rolagemListaEp.setBorder(BorderFactory.createLineBorder(new Color(52, 54, 66)));

        JPanel topoDialogo = new JPanel(new BorderLayout());
        topoDialogo.setOpaque(false);
        JLabel cabecalho = new JLabel("Episódios da Série");
        cabecalho.setFont(new Font("SansSerif", Font.BOLD, 16));
        cabecalho.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        topoDialogo.add(cabecalho, BorderLayout.WEST);
        topoDialogo.add(TemaCineTrinta.criarPainelBotaoFechar(dialogo::dispose), BorderLayout.EAST);

        raiz.add(topoDialogo, BorderLayout.NORTH);
        raiz.add(rolagemListaEp, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        dialogo.setContentPane(raiz);
        dialogo.setVisible(true);
    }

    private void carregarSelecionadaParaEdicao() {
        Midia selecionada = listaCatalogo.getSelectedValue();
        if (selecionada == null) {
            return;
        }
        idEmEdicao = selecionada.getId();
        rascunhoTemporadas = null;
        campoTitulo.setText(selecionada.getTitulo());
        areaSinopse.setText(selecionada.getSinopse());
        areaSinopse.setCaretPosition(0);
        caixaGenero.setSelectedItem(selecionada.getGenero());
        caixaClassificacao.setSelectedItem(selecionada.getClassificacao());
        campoAno.setText(String.valueOf(selecionada.getAnoLancamento()));
        campoPoster.setText(selecionada.getCaminhoPoster());
        campoCaminhoMidia.setText(selecionada.getCaminhoMidia());

        if (selecionada instanceof Filme filme) {
            caixaTipo.setSelectedItem("Filme");
            campoEspecifico.setText(filme.getDiretor());
            campoDuracaoOuTemps.setText(String.valueOf(filme.getDuracaoMinutos()));
        } else if (selecionada instanceof Documentario doc) {
            caixaTipo.setSelectedItem("Documentário");
            campoEspecifico.setText(doc.getTemaAbordado());
            campoDuracaoOuTemps.setText(String.valueOf(doc.getDuracaoMinutos()));
        } else if (selecionada instanceof Serie serie) {
            caixaTipo.setSelectedItem("Série");
            campoEspecifico.setText(serie.getCriador());
            campoDuracaoOuTemps.setText(String.valueOf(Math.max(1, serie.getTemporadas().size())));
            campoDuracaoOuTemps.setEditable(serie.getTemporadas().isEmpty());
        }
    }

    private void popularCatalogoDemonstracao() {
        int adicionados = CatalogoDemonstracao.popular(repositorio);
        notificarAlteracaoDados();
        Window proprietario = SwingUtilities.getWindowAncestor(this);
        if (adicionados > 0) {
            AlertasInterface.exibirInformacao(proprietario, "Catálogo Demo Carregado",
                    adicionados + " títulos temáticos do Trinta foram adicionados ao catálogo!");
        } else {
            AlertasInterface.exibirInformacao(proprietario, "Catálogo Demo",
                    "Todos os títulos de demonstração já estão cadastrados no catálogo.");
        }
    }

    private void removerSelecionada() {
        Midia selecionada = listaCatalogo.getSelectedValue();
        if (selecionada == null) {
            return;
        }
        if (AlertasInterface.confirmarAcao(
                SwingUtilities.getWindowAncestor(this),
                "Remover Mídia",
                "Remover \"" + selecionada.getTitulo() + "\" do acervo?")) {
            repositorio.removerMidia(selecionada.getId());
            sincronizarFavoritosContas(selecionada.getId(), null);
            if (selecionada.getId().equals(idEmEdicao)) {
                limparFormulario();
            }
            notificarAlteracaoDados();
        }
    }

    private void notificarAlteracaoDados() {
        atualizarListaCatalogo();
        if (aoAlterarDados != null) {
            aoAlterarDados.run();
        }
    }

    private void sincronizarFavoritosContas(String idMidia, Midia substituta) {
        for (ContaAssinante conta : gerenciadorUsuarios.listarTodasContas()) {
            for (Perfil perfil : conta.getPerfis()) {
                Midia existente = null;
                for (Midia m : perfil.getMinhaListaFavoritos()) {
                    if (m.getId().equalsIgnoreCase(idMidia)) {
                        existente = m;
                        break;
                    }
                }
                if (existente != null) {
                    perfil.removerFavorito(existente);
                    if (substituta != null) {
                        perfil.adicionarFavorito(substituta);
                    }
                }
            }
        }
    }

    private void limparFormulario() {
        idEmEdicao = null;
        rascunhoTemporadas = null;
        campoTitulo.setText("");
        areaSinopse.setText("");
        campoEspecifico.setText("");
        campoPoster.setText("");
        campoCaminhoMidia.setText("");
        campoAno.setText("2026");
        atualizarRotulosDinamicos();
    }

    private void escolherArquivo(
            String tituloDialogo,
            JTextField campoAlvo,
            String... extensoes) {
        File escolhido = AlertasInterface.escolherArquivoLocal(
                SwingUtilities.getWindowAncestor(this),
                tituloDialogo,
                campoAlvo.getText(),
                extensoes);
        if (escolhido != null) {
            campoAlvo.setText(escolhido.getAbsolutePath());
        }
    }

    private static final class RenderizadorListaCatalogo implements ListCellRenderer<Midia> {
        private final JPanel linha = new JPanel(new BorderLayout(10, 0));
        private final JLabel rotuloTitulo = new JLabel();
        private final JLabel seloTipo = new JLabel("", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(graficos);
            }
        };

        RenderizadorListaCatalogo() {
            linha.setBorder(new EmptyBorder(6, 10, 6, 10));
            rotuloTitulo.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
            seloTipo.setFont(new Font("SansSerif", Font.BOLD, 10));
            seloTipo.setOpaque(false);
            seloTipo.setBorder(new EmptyBorder(3, 10, 3, 10));
            linha.add(rotuloTitulo, BorderLayout.CENTER);
            linha.add(seloTipo, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Midia> lista,
                Midia midia,
                int indice,
                boolean selecionada,
                boolean celulaComFoco) {
            linha.setBackground(selecionada ? new Color(42, 44, 58) : new Color(19, 20, 27));
            if (midia != null) {
                rotuloTitulo.setText(midia.getTitulo() + " (" + midia.getAnoLancamento() + ")");
                rotuloTitulo.setForeground(selecionada ? Color.WHITE : TemaCineTrinta.TEXTO_BRANCO);
                seloTipo.setText(midia.getTipoMidia());
                if (midia instanceof Serie) {
                    seloTipo.setBackground(new Color(128, 30, 38));
                    seloTipo.setForeground(new Color(255, 224, 224));
                } else if (midia instanceof Documentario) {
                    seloTipo.setBackground(new Color(32, 74, 122));
                    seloTipo.setForeground(new Color(214, 234, 255));
                } else {
                    seloTipo.setBackground(new Color(24, 92, 60));
                    seloTipo.setForeground(new Color(212, 252, 226));
                }
            }
            linha.setBorder(selecionada
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 3, 0, 0, TemaCineTrinta.VERMELHO_MARCA),
                            new EmptyBorder(6, 7, 6, 10))
                    : BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 32, 40)),
                            new EmptyBorder(6, 10, 5, 10)));
            return linha;
        }
    }
}
