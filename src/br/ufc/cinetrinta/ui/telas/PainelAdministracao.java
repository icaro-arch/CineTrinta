// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.engajamento.GeradorRelatorios;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.GerenciadorGradeResponsiva;
import br.ufc.cinetrinta.ui.componentes.GerenciadorLayoutQuebra;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta.PainelRolavel;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Painel Administrativo consolidado (RF01 — CRUD do Catálogo + RF03 — Top 10, Consumo por Gênero e Faturamento).
 */
public class PainelAdministracao extends JPanel {
    private static final Locale PORTUGUES_BR = Locale.forLanguageTag("pt-BR");

    private final RepositorioCatalogo repositorio;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final GeradorRelatorios geradorRelatorios;
    private final Runnable aoAlterarContas;
    private final Consumer<ContaAssinante> aoRemoverConta;
    private final Runnable aoSolicitarSalvamento;
    private final Runnable aoVoltar;

    private final PainelCrudCatalogoAdmin painelCrud;
    private JScrollPane rolagemRelatorios;
    private final PainelRolavel painelTop10 = new PainelRolavel();
    private boolean exibirTop10PorNota = false;
    private JButton botaoTopAssistidos;
    private JButton botaoTopAvaliados;
    private final GraficoConsumoGenero graficoGenero = new GraficoConsumoGenero();
    private final JPanel secaoFinanceira = new JPanel();
    private final JLabel rotuloValorFaturamento = new JLabel("R$ 0,00");
    private final JLabel rotuloTotalContas = new JLabel("0");
    private final JPanel gradeCartoesPlanos = new JPanel(new GerenciadorGradeResponsiva(3, 1, 460, 10, 8, 0.34));
    private final JPanel secaoContas = new JPanel();
    private final JPanel painelListaContas = new PainelRolavel();
    private final JLabel rotuloResumoContas = new JLabel("0 contas");

    public PainelAdministracao(
        RepositorioCatalogo repositorio,
        GerenciadorUsuarios gerenciadorUsuarios,
        GeradorRelatorios geradorRelatorios,
        Runnable aoAlterarCatalogo,
        Runnable aoSolicitarSalvamento,
        Runnable aoVoltar
    ) {
        this(
            repositorio,
            gerenciadorUsuarios,
            geradorRelatorios,
            aoAlterarCatalogo,
            () -> {},
            conta -> {},
            aoSolicitarSalvamento,
            aoVoltar
        );
    }

    public PainelAdministracao(
        RepositorioCatalogo repositorio,
        GerenciadorUsuarios gerenciadorUsuarios,
        GeradorRelatorios geradorRelatorios,
        Runnable aoAlterarCatalogo,
        Runnable aoAlterarContas,
        Consumer<ContaAssinante> aoRemoverConta,
        Runnable aoSolicitarSalvamento,
        Runnable aoVoltar
    ) {
        this.repositorio = repositorio;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.geradorRelatorios = geradorRelatorios;
        this.aoAlterarContas = aoAlterarContas != null ? aoAlterarContas : () -> {};
        this.aoRemoverConta = aoRemoverConta != null ? aoRemoverConta : conta -> {};
        this.aoSolicitarSalvamento = aoSolicitarSalvamento;
        this.aoVoltar = aoVoltar;

        setLayout(new BorderLayout(0, 14));
        setBackground(TemaCineTrinta.FUNDO_ESCURO);
        setBorder(new EmptyBorder(16, 28, 20, 28));

        this.painelCrud = new PainelCrudCatalogoAdmin(repositorio, gerenciadorUsuarios, () -> {
            atualizarMetricas(repositorio.listarTodas());
            if (aoAlterarCatalogo != null) {
                aoAlterarCatalogo.run();
            }
        });

        add(construirCabecalho(), BorderLayout.NORTH);

        JPanel gradeCorpo = new JPanel(new GerenciadorGradeResponsiva(2, 1, 740, 18, 16, 0.47));
        gradeCorpo.setOpaque(false);
        gradeCorpo.add(painelCrud);
        gradeCorpo.add(construirCartaoMetricas());
        add(gradeCorpo, BorderLayout.CENTER);

        atualizarTudo();
    }

    public void atualizarTudo() {
        painelCrud.atualizarListaCatalogo();
        atualizarMetricas(repositorio.listarTodas());
    }

    private JPanel construirCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout(16, 0));
        cabecalho.setOpaque(false);

        JPanel areaEsquerda = new JPanel(new BorderLayout(16, 0));
        areaEsquerda.setOpaque(false);
        if (aoVoltar != null) {
            BotaoEstilizado botaoVoltar = new BotaoEstilizado("← Voltar", new Color(40, 42, 52), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
            botaoVoltar.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
            botaoVoltar.setBorder(new EmptyBorder(8, 14, 8, 14));
            botaoVoltar.addActionListener(evento -> aoVoltar.run());
            JPanel envoltorioVoltar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
            envoltorioVoltar.setOpaque(false);
            envoltorioVoltar.add(botaoVoltar);
            areaEsquerda.add(envoltorioVoltar, BorderLayout.WEST);
        }

        JPanel titulos = new JPanel(new BorderLayout(0, 2));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("Painel Administrativo");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 19));
        titulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        JLabel subtitulo = new JLabel("Gerencie o acervo e acompanhe indicadores de audiência e assinaturas");
        subtitulo.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        subtitulo.setForeground(TemaCineTrinta.TEXTO_CINZA);
        titulos.add(titulo, BorderLayout.NORTH);
        titulos.add(subtitulo, BorderLayout.CENTER);
        areaEsquerda.add(titulos, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        acoes.setOpaque(false);

        BotaoEstilizado botaoAtualizar = new BotaoEstilizado("Atualizar Relatórios", new Color(42, 44, 56), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoAtualizar.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        botaoAtualizar.setBorder(new EmptyBorder(8, 13, 8, 13));
        botaoAtualizar.addActionListener(evento -> atualizarTudo());

        BotaoEstilizado botaoSalvar = new BotaoEstilizado("Salvar Dados", new Color(34, 158, 82), Color.WHITE, BotaoEstilizado.TipoIcone.CONFIRMADO);
        botaoSalvar.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        botaoSalvar.setBorder(new EmptyBorder(8, 32, 8, 14));
        botaoSalvar.addActionListener(evento -> {
            if (aoSolicitarSalvamento != null) {
                aoSolicitarSalvamento.run();
            }
        });

        acoes.add(botaoAtualizar);
        acoes.add(botaoSalvar);

        cabecalho.add(areaEsquerda, BorderLayout.CENTER);
        cabecalho.add(acoes, BorderLayout.EAST);
        return cabecalho;
    }

    private JPanel construirCartaoMetricas() {
        JPanel cartao = TemaCineTrinta.criarCartaoSuperficie("Relatórios e Indicadores");

        PainelRolavel conteudo = new PainelRolavel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setOpaque(false);

        Font fonteSubTitulo = new Font("SansSerif", Font.BOLD, 13);

        JPanel caixaTop10 = new JPanel(new BorderLayout(0, 8));
        caixaTop10.setOpaque(false);
        JPanel cabecalhoTop10 = new JPanel(new GerenciadorLayoutQuebra(FlowLayout.LEFT, 8, 4));
        cabecalhoTop10.setOpaque(false);

        JLabel tituloTop10 = new JLabel("Top 10");
        tituloTop10.setFont(fonteSubTitulo);
        tituloTop10.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        JPanel pilulaToggleTop10 = TemaCineTrinta.criarCaixaArredondada(new Color(17, 18, 24), new Color(48, 50, 62), 8);
        pilulaToggleTop10.setLayout(new FlowLayout(FlowLayout.LEFT, 2, 2));
        pilulaToggleTop10.setBorder(new EmptyBorder(2, 2, 2, 2));
        botaoTopAssistidos = criarBotaoToggleTop10("Mais Assistidos", !exibirTop10PorNota, () -> alternarModoTop10(false));
        botaoTopAvaliados = criarBotaoToggleTop10("Mais Bem Avaliados", exibirTop10PorNota, () -> alternarModoTop10(true));
        pilulaToggleTop10.add(botaoTopAssistidos);
        pilulaToggleTop10.add(botaoTopAvaliados);

        cabecalhoTop10.add(tituloTop10);
        cabecalhoTop10.add(pilulaToggleTop10);

        painelTop10.setLayout(new BoxLayout(painelTop10, BoxLayout.Y_AXIS));
        painelTop10.setOpaque(false);
        JScrollPane rolagemTop10 = new JScrollPane(painelTop10);
        TemaCineTrinta.configurarRolagemVertical(rolagemTop10, null, 16);
        rolagemTop10.setPreferredSize(new Dimension(240, 240));
        caixaTop10.add(cabecalhoTop10, BorderLayout.NORTH);
        caixaTop10.add(rolagemTop10, BorderLayout.CENTER);

        JPanel caixaGenero = new JPanel(new BorderLayout(0, 8));
        caixaGenero.setOpaque(false);
        JLabel tituloGenero = new JLabel("Consumo por Gênero");
        tituloGenero.setFont(fonteSubTitulo);
        tituloGenero.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        graficoGenero.setPreferredSize(new Dimension(220, 240));
        caixaGenero.add(tituloGenero, BorderLayout.NORTH);
        caixaGenero.add(graficoGenero, BorderLayout.CENTER);

        JPanel gradeRelatoriosTopo = new JPanel(new GerenciadorGradeResponsiva(2, 1, 470, 14, 14, 0.53));
        gradeRelatoriosTopo.setOpaque(false);
        gradeRelatoriosTopo.setAlignmentX(Component.LEFT_ALIGNMENT);
        gradeRelatoriosTopo.add(caixaTop10);
        gradeRelatoriosTopo.add(caixaGenero);

        configurarSecaoFinanceira(fonteSubTitulo);
        configurarSecaoContas(fonteSubTitulo);

        conteudo.add(gradeRelatoriosTopo);
        conteudo.add(Box.createVerticalStrut(14));
        conteudo.add(secaoFinanceira);
        conteudo.add(Box.createVerticalStrut(14));
        conteudo.add(secaoContas);

        rolagemRelatorios = new JScrollPane(conteudo);
        TemaCineTrinta.configurarRolagemVertical(rolagemRelatorios, null, 18);
        rolagemRelatorios.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evento) {
                conteudo.revalidate();
                conteudo.repaint();
            }
        });

        cartao.add(rolagemRelatorios, BorderLayout.CENTER);
        return cartao;
    }

    private void configurarSecaoFinanceira(Font fonteSubTitulo) {
        secaoFinanceira.setLayout(new BorderLayout(0, 10));
        secaoFinanceira.setOpaque(false);
        secaoFinanceira.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tituloFin = new JLabel("Assinaturas e Faturamento");
        tituloFin.setFont(fonteSubTitulo);
        tituloFin.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        JPanel linhaIndicadores = new JPanel(new GerenciadorGradeResponsiva(2, 1, 320, 12, 10, 0.50));
        linhaIndicadores.setOpaque(false);

        linhaIndicadores.add(criarCartaoIndicador(
            new Color(18, 36, 28),
            new Color(48, 118, 72),
            "Faturamento Mensal Estimado",
            rotuloValorFaturamento,
            TemaCineTrinta.VERDE_DESTAQUE
        ));
        linhaIndicadores.add(criarCartaoIndicador(
            new Color(20, 21, 28),
            new Color(54, 56, 68),
            "Total de Contas Ativas",
            rotuloTotalContas,
            TemaCineTrinta.TEXTO_BRANCO
        ));

        gradeCartoesPlanos.setOpaque(false);

        JPanel corpoFin = new JPanel(new BorderLayout(0, 10));
        corpoFin.setOpaque(false);
        corpoFin.add(linhaIndicadores, BorderLayout.NORTH);
        corpoFin.add(gradeCartoesPlanos, BorderLayout.CENTER);

        secaoFinanceira.add(tituloFin, BorderLayout.NORTH);
        secaoFinanceira.add(corpoFin, BorderLayout.CENTER);
    }

    private void configurarSecaoContas(Font fonteSubTitulo) {
        secaoContas.setLayout(new BorderLayout(0, 8));
        secaoContas.setOpaque(false);
        secaoContas.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cabecalhoContas = new JPanel(new BorderLayout(8, 0));
        cabecalhoContas.setOpaque(false);

        JLabel tituloContas = new JLabel("Contas Cadastradas");
        tituloContas.setFont(fonteSubTitulo);
        tituloContas.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        rotuloResumoContas.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        rotuloResumoContas.setForeground(TemaCineTrinta.TEXTO_CINZA);

        cabecalhoContas.add(tituloContas, BorderLayout.WEST);
        cabecalhoContas.add(rotuloResumoContas, BorderLayout.EAST);

        painelListaContas.setLayout(new BoxLayout(painelListaContas, BoxLayout.Y_AXIS));
        painelListaContas.setOpaque(false);
        painelListaContas.setAlignmentX(Component.LEFT_ALIGNMENT);

        secaoContas.add(cabecalhoContas, BorderLayout.NORTH);
        secaoContas.add(painelListaContas, BorderLayout.CENTER);
    }

    private JButton criarBotaoToggleTop10(String texto, boolean ativoInicial, Runnable acao) {
        JButton botao = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics graficos) {
                if (Boolean.TRUE.equals(getClientProperty("ativo"))) {
                    Graphics2D g2 = (Graphics2D) graficos.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g2.dispose();
                }
                super.paintComponent(graficos);
            }
        };
        botao.putClientProperty("ativo", ativoInicial);
        botao.setFont(new Font("SansSerif", Font.BOLD, 10));
        botao.setForeground(ativoInicial ? Color.WHITE : TemaCineTrinta.TEXTO_CINZA);
        botao.setBorder(new EmptyBorder(3, 8, 3, 8));
        botao.setContentAreaFilled(false);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setOpaque(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.addActionListener(evento -> acao.run());
        return botao;
    }

    private void alternarModoTop10(boolean porNota) {
        if (this.exibirTop10PorNota == porNota) {
            return;
        }
        this.exibirTop10PorNota = porNota;
        estilizarBotoesTop10();
        atualizarListaTop10(repositorio.listarTodas());
    }

    private void estilizarBotoesTop10() {
        if (botaoTopAssistidos != null) {
            botaoTopAssistidos.putClientProperty("ativo", !exibirTop10PorNota);
            botaoTopAssistidos.setForeground(!exibirTop10PorNota ? Color.WHITE : TemaCineTrinta.TEXTO_CINZA);
            botaoTopAssistidos.repaint();
        }
        if (botaoTopAvaliados != null) {
            botaoTopAvaliados.putClientProperty("ativo", exibirTop10PorNota);
            botaoTopAvaliados.setForeground(exibirTop10PorNota ? Color.WHITE : TemaCineTrinta.TEXTO_CINZA);
            botaoTopAvaliados.repaint();
        }
    }

    private void atualizarMetricas(List<Midia> todas) {
        atualizarListaTop10(todas);
        graficoGenero.definirDados(geradorRelatorios.gerarConsumoPorGenero(todas));
        atualizarSecaoFinanceiraEContas();

        if (rolagemRelatorios != null) {
            rolagemRelatorios.getVerticalScrollBar().setValue(0);
            SwingUtilities.invokeLater(() -> rolagemRelatorios.getVerticalScrollBar().setValue(0));
        }
    }

    private void atualizarListaTop10(List<Midia> todas) {
        painelTop10.removeAll();
        List<Midia> top10 = exibirTop10PorNota
            ? geradorRelatorios.gerarTop10MaisBemAvaliados(todas)
            : geradorRelatorios.gerarTop10MaisAssistidos(todas);
        int posicao = 1;
        for (Midia midia : top10) {
            painelTop10.add(criarLinhaTop10(posicao++, midia));
            painelTop10.add(Box.createVerticalStrut(5));
        }
        painelTop10.revalidate();
        painelTop10.repaint();
    }

    private void atualizarSecaoFinanceiraEContas() {
        List<ContaAssinante> contas = gerenciadorUsuarios.listarTodasContas();
        GeradorRelatorios.ResumoFinanceiro resumo = geradorRelatorios.calcularResumoFinanceiro(contas);

        rotuloValorFaturamento.setText(String.format(PORTUGUES_BR, "R$ %.2f", resumo.faturamentoTotal()));
        rotuloTotalContas.setText(String.valueOf(resumo.totalContas()));
        rotuloResumoContas.setText(resumo.totalContas() + (resumo.totalContas() == 1 ? " conta" : " contas"));

        gradeCartoesPlanos.removeAll();
        for (TipoPlano plano : TipoPlano.values()) {
            gradeCartoesPlanos.add(criarCartaoPlano(plano, resumo.contasPorPlano().getOrDefault(plano, 0)));
        }
        gradeCartoesPlanos.revalidate();
        gradeCartoesPlanos.repaint();

        painelListaContas.removeAll();
        if (contas.isEmpty()) {
            JPanel vazio = TemaCineTrinta.criarCaixaArredondada(new Color(23, 24, 31), new Color(40, 42, 54), 10);
            vazio.setLayout(new BorderLayout());
            vazio.setBorder(new EmptyBorder(10, 12, 10, 12));
            vazio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel rotuloVazio = new JLabel("Nenhuma conta cadastrada.");
            rotuloVazio.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
            rotuloVazio.setForeground(TemaCineTrinta.TEXTO_CINZA);
            vazio.add(rotuloVazio, BorderLayout.CENTER);
            painelListaContas.add(vazio);
        } else {
            List<ContaAssinante> ordenadas = new ArrayList<>(contas);
            ordenadas.sort(
                Comparator.comparing(ContaAssinante::getNomeTitular, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(ContaAssinante::getEmail, String.CASE_INSENSITIVE_ORDER)
            );
            for (ContaAssinante conta : ordenadas) {
                painelListaContas.add(criarLinhaConta(conta));
                painelListaContas.add(Box.createVerticalStrut(6));
            }
        }
        painelListaContas.revalidate();
        painelListaContas.repaint();
        secaoContas.revalidate();
        secaoContas.repaint();
    }

    private JPanel criarCartaoIndicador(Color fundo, Color borda, String textoRotulo, JLabel rotuloValor, Color corValor) {
        JPanel cartao = TemaCineTrinta.criarCaixaArredondada(fundo, borda, 12);
        cartao.setLayout(new BorderLayout(0, 4));
        cartao.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel rotuloTitulo = new JLabel(textoRotulo);
        rotuloTitulo.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_CINZA);
        rotuloValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        rotuloValor.setForeground(corValor);
        cartao.add(rotuloTitulo, BorderLayout.NORTH);
        cartao.add(rotuloValor, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel criarLinhaTop10(int posicao, Midia midia) {
        JPanel linha = TemaCineTrinta.criarCaixaArredondada(new Color(23, 24, 31), new Color(40, 42, 54), 10);
        linha.setLayout(new BorderLayout(8, 0));
        linha.setBorder(new EmptyBorder(6, 8, 6, 8));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);

        Color fundoSelo = posicao == 1
            ? new Color(62, 54, 24)
            : (posicao <= 3 ? new Color(24, 56, 40) : new Color(36, 38, 48));
        Color textoSelo = posicao == 1
            ? TemaCineTrinta.DOURADO_ESTRELA
            : (posicao <= 3 ? TemaCineTrinta.VERDE_DESTAQUE : TemaCineTrinta.TEXTO_CINZA);

        JLabel seloPosicao = new JLabel(String.format("%02d", posicao), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fundoSelo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(graficos);
            }
        };
        seloPosicao.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        seloPosicao.setForeground(textoSelo);
        seloPosicao.setPreferredSize(new Dimension(26, 26));
        seloPosicao.setOpaque(false);

        JPanel envoltorioSelo = new JPanel(new BorderLayout());
        envoltorioSelo.setOpaque(false);
        envoltorioSelo.add(seloPosicao, BorderLayout.CENTER);

        JPanel colunaTitulo = new JPanel(new BorderLayout(0, 1));
        colunaTitulo.setOpaque(false);
        JLabel rotuloTitulo = new JLabel(midia.getTitulo());
        rotuloTitulo.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        JLabel rotuloTipo = new JLabel(midia.getTipoMidia());
        rotuloTipo.setFont(new Font("SansSerif", Font.PLAIN, 10));
        rotuloTipo.setForeground(TemaCineTrinta.TEXTO_SUAVE);
        colunaTitulo.add(rotuloTitulo, BorderLayout.NORTH);
        colunaTitulo.add(rotuloTipo, BorderLayout.SOUTH);

        JPanel metricas = new JPanel(new BorderLayout(5, 0));
        metricas.setOpaque(false);
        metricas.setBorder(new EmptyBorder(4, 2, 4, 2));
        JLabel rotuloVisualizacoes = new JLabel(midia.getTotalVisualizacoes() + " views") {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width += 4;
                return d;
            }
        };
        rotuloVisualizacoes.setFont(TemaCineTrinta.FONTE_CARTAO_IDADE);
        rotuloVisualizacoes.setForeground(TemaCineTrinta.VERDE_DESTAQUE);

        JLabel rotuloNota = new JLabel(String.format(Locale.US, "★ %.1f", midia.getMediaAvaliacoes())) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width += 3;
                return d;
            }
        };
        rotuloNota.setFont(TemaCineTrinta.FONTE_CARTAO_IDADE);
        rotuloNota.setForeground(TemaCineTrinta.DOURADO_ESTRELA);

        if (exibirTop10PorNota) {
            metricas.add(rotuloNota, BorderLayout.CENTER);
            metricas.add(rotuloVisualizacoes, BorderLayout.EAST);
        } else {
            metricas.add(rotuloVisualizacoes, BorderLayout.CENTER);
            metricas.add(rotuloNota, BorderLayout.EAST);
        }

        linha.add(envoltorioSelo, BorderLayout.WEST);
        linha.add(colunaTitulo, BorderLayout.CENTER);
        linha.add(metricas, BorderLayout.EAST);
        return linha;
    }

    private JPanel criarLinhaConta(ContaAssinante conta) {
        JPanel linha = TemaCineTrinta.criarCaixaArredondada(new Color(23, 24, 31), new Color(40, 42, 54), 10);
        linha.setLayout(new BorderLayout(10, 4));
        linha.setBorder(new EmptyBorder(8, 10, 8, 10));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel colunaInfo = new JPanel();
        colunaInfo.setLayout(new BoxLayout(colunaInfo, BoxLayout.Y_AXIS));
        colunaInfo.setOpaque(false);

        int qtdPerfis = conta.getPerfis().size();
        int limitePerfis = conta.getPlano().getLimiteMaximoPerfis();
        JLabel rotuloTitular = new JLabel(
            conta.getNomeTitular() + "  •  " + qtdPerfis + "/" + limitePerfis + " perfis"
        );
        rotuloTitular.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        rotuloTitular.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTitular.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloEmail = new JLabel(conta.getEmail());
        rotuloEmail.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        rotuloEmail.setForeground(TemaCineTrinta.TEXTO_SUAVE);
        rotuloEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        colunaInfo.add(rotuloTitular);
        colunaInfo.add(Box.createVerticalStrut(2));
        colunaInfo.add(rotuloEmail);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acoes.setOpaque(false);

        JComboBox<TipoPlano> comboPlano = new JComboBox<>(TipoPlano.values());
        TemaCineTrinta.estilizarCaixaSelecao(comboPlano);
        comboPlano.setSelectedItem(conta.getPlano());
        comboPlano.setPreferredSize(new Dimension(132, 28));

        boolean[] atualizandoCombo = {false};
        comboPlano.addActionListener(evento -> {
            if (atualizandoCombo[0]) {
                return;
            }
            TipoPlano novoPlano = (TipoPlano) comboPlano.getSelectedItem();
            if (novoPlano == null || novoPlano == conta.getPlano()) {
                return;
            }
            try {
                conta.alterarPlano(novoPlano);
                aoAlterarContas.run();
                atualizarSecaoFinanceiraEContas();
            } catch (LimitePerfisExcedidoException ex) {
                atualizandoCombo[0] = true;
                comboPlano.setSelectedItem(conta.getPlano());
                atualizandoCombo[0] = false;
                Window proprietario = SwingUtilities.getWindowAncestor(this);
                AlertasInterface.exibirErro(proprietario, "Limite de Perfis (RN01)", ex.getMessage());
            }
        });

        BotaoEstilizado botaoRemover = new BotaoEstilizado(
            "Remover",
            new Color(115, 28, 34),
            Color.WHITE,
            BotaoEstilizado.TipoIcone.NENHUM
        );
        botaoRemover.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoRemover.setBorder(new EmptyBorder(5, 10, 5, 10));
        botaoRemover.addActionListener(evento -> {
            Window proprietario = SwingUtilities.getWindowAncestor(this);
            boolean confirmar = AlertasInterface.confirmarAcao(
                proprietario,
                "Remover Conta",
                "Deseja realmente remover a conta de \"" + conta.getNomeTitular() + "\" (" + conta.getEmail() + ")?\n"
                    + "Todos os perfis, favoritos e histórico desta conta serão apagados."
            );
            if (confirmar) {
                gerenciadorUsuarios.removerConta(conta.getEmail());
                aoRemoverConta.accept(conta);
                atualizarSecaoFinanceiraEContas();
            }
        });

        acoes.add(comboPlano);
        acoes.add(botaoRemover);

        linha.add(colunaInfo, BorderLayout.CENTER);
        linha.add(acoes, BorderLayout.EAST);
        return linha;
    }

    private JPanel criarCartaoPlano(TipoPlano plano, int quantidade) {
        JPanel cartao = TemaCineTrinta.criarCaixaArredondada(new Color(20, 21, 28), new Color(50, 52, 64), 12);
        cartao.setLayout(new BorderLayout(0, 6));
        cartao.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel linhaTopo = new JPanel(new BorderLayout(6, 0));
        linhaTopo.setOpaque(false);
        JLabel rotuloNome = new JLabel(plano.getNome());
        rotuloNome.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        rotuloNome.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        String textoContagem = quantidade + (quantidade == 1 ? " conta" : " contas");
        JLabel seloContagem = new JLabel(textoContagem, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g2 = (Graphics2D) graficos.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(40, 42, 54));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(graficos);
            }
        };
        seloContagem.setFont(new Font("SansSerif", Font.BOLD, 10));
        seloContagem.setForeground(TemaCineTrinta.TEXTO_CINZA);
        seloContagem.setBorder(new EmptyBorder(2, 8, 2, 8));
        seloContagem.setOpaque(false);
        linhaTopo.add(rotuloNome, BorderLayout.CENTER);
        linhaTopo.add(seloContagem, BorderLayout.EAST);

        JPanel linhaPreco = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 2));
        linhaPreco.setOpaque(false);
        JLabel valorPreco = new JLabel(String.format(PORTUGUES_BR, "R$ %.2f", plano.getValorMensalidade()));
        valorPreco.setFont(new Font("SansSerif", Font.BOLD, 16));
        valorPreco.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        JLabel unidadePreco = new JLabel("/mês");
        unidadePreco.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        unidadePreco.setForeground(TemaCineTrinta.TEXTO_CINZA);
        linhaPreco.add(valorPreco);
        linhaPreco.add(unidadePreco);

        JPanel linhaSubtotal = new JPanel(new BorderLayout(4, 0));
        linhaSubtotal.setOpaque(false);
        JLabel rotuloSub = new JLabel("Subtotal");
        rotuloSub.setFont(TemaCineTrinta.FONTE_CARTAO_META);
        rotuloSub.setForeground(TemaCineTrinta.TEXTO_SUAVE);
        double subtotal = quantidade * plano.getValorMensalidade();
        JLabel valorSub = new JLabel(String.format(PORTUGUES_BR, "R$ %.2f", subtotal));
        valorSub.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        valorSub.setForeground(TemaCineTrinta.TEXTO_CINZA);
        linhaSubtotal.add(rotuloSub, BorderLayout.WEST);
        linhaSubtotal.add(valorSub, BorderLayout.EAST);

        cartao.add(linhaTopo, BorderLayout.NORTH);
        cartao.add(linhaPreco, BorderLayout.CENTER);
        cartao.add(linhaSubtotal, BorderLayout.SOUTH);
        return cartao;
    }

    private static final class GraficoConsumoGenero extends JPanel {
        private Map<Genero, Integer> dados;

        GraficoConsumoGenero() {
            setOpaque(false);
        }

        void definirDados(Map<Genero, Integer> dados) {
            this.dados = dados;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            super.paintComponent(graficos);
            if (dados == null || dados.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int maximo = 1;
            for (Integer valor : dados.values()) {
                maximo = Math.max(maximo, valor);
            }

            int quantidade = dados.size();
            int topo = 2;
            int espaco = 7;
            int alturaDisponivel = Math.max(120, getHeight() - topo * 2);
            int alturaBarra = Math.min(28, Math.max(20, (alturaDisponivel - espaco * (quantidade - 1)) / Math.max(1, quantidade)));
            int larguraTrilha = Math.max(80, getWidth() - 4);
            int y = topo;

            for (Map.Entry<Genero, Integer> entrada : dados.entrySet()) {
                int valor = entrada.getValue();
                RoundRectangle2D.Float formaTrilha = new RoundRectangle2D.Float(0, y, larguraTrilha, alturaBarra, alturaBarra, alturaBarra);
                g2.setColor(new Color(31, 33, 42));
                g2.fill(formaTrilha);

                if (valor > 0) {
                    int larguraPreenchida = Math.max(alturaBarra, Math.round((valor / (float) maximo) * larguraTrilha));
                    Shape recorteAnterior = g2.getClip();
                    g2.clip(formaTrilha);
                    g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                    g2.fillRoundRect(0, y, larguraPreenchida, alturaBarra, alturaBarra, alturaBarra);
                    g2.setClip(recorteAnterior);
                }

                g2.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
                FontMetrics fm = g2.getFontMetrics();
                int textoY = y + (alturaBarra + fm.getAscent() - fm.getDescent()) / 2;
                String textoValor = String.valueOf(valor);
                int larguraValor = fm.stringWidth(textoValor);
                String rotulo = TemaCineTrinta.truncarTexto(
                    entrada.getKey().getDescricao(),
                    fm,
                    Math.max(30, larguraTrilha - larguraValor - 28)
                );
                g2.setColor(TemaCineTrinta.TEXTO_BRANCO);
                g2.drawString(rotulo, 12, textoY);
                g2.drawString(textoValor, larguraTrilha - larguraValor - 12, textoY);

                y += alturaBarra + espaco;
            }
            g2.dispose();
        }
    }
}
