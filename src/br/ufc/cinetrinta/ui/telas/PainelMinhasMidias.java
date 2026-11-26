// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.engajamento.Avaliacao;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.CarregadorImagemAssincrono;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Painel dedicado à área pessoal "Minhas Mídias" (Continuar Assistindo, Favoritos, Histórico RN03 e Importação Local).
 */
class PainelMinhasMidias extends JPanel {

    private final ServicoAvaliacaoEFavoritos servicoEngajamento;
    private final Consumer<Midia> aoAbrirDetalhes;
    private final Consumer<Midia> aoReproduzirDireto;

    PainelMinhasMidias(
        List<Midia> todosItens,
        Perfil perfil,
        RepositorioCatalogo repositorio,
        GerenciadorUsuarios gerenciadorUsuarios,
        ServicoAvaliacaoEFavoritos servicoEngajamento,
        CarregadorImagemAssincrono carregadorImagens,
        Supplier<Perfil> fornecedorPerfil,
        Supplier<Float> fornecedorBrilho,
        Consumer<Midia> aoAlternarMinhaLista,
        Consumer<Midia> aoAbrirDetalhes,
        Consumer<Midia> aoReproduzirDireto,
        List<JComponent> cartoesAtivos,
        JScrollPane rolagemHospedeira,
        Runnable aoSolicitarSalvamento,
        Runnable aoAtualizarCatalogo
    ) {
        this.servicoEngajamento = servicoEngajamento;
        this.aoAbrirDetalhes = aoAbrirDetalhes;
        this.aoReproduzirDireto = aoReproduzirDireto;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(TemaCineTrinta.FUNDO_ESCURO);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        add(construirBannerSuperior(
            perfil, repositorio, gerenciadorUsuarios, servicoEngajamento, aoSolicitarSalvamento, aoAtualizarCatalogo
        ));

        List<Midia> emAndamento = FabricaSecoesCatalogo.obterContinuarAssistindo(todosItens, perfil);
        if (!emAndamento.isEmpty()) {
            add(FabricaSecoesCatalogo.criarSecaoCarrossel(
                "1. Continuar Assistindo (Em Andamento)",
                emAndamento, false, fornecedorPerfil, carregadorImagens, fornecedorBrilho,
                aoAlternarMinhaLista, aoAbrirDetalhes, cartoesAtivos, rolagemHospedeira
            ));
        } else {
            add(criarDicaSecao(
                "1. Continuar Assistindo (Em Andamento)",
                "Nenhum título pausado ou em andamento no momento. Inicie qualquer obra no catálogo."
            ));
        }

        List<Midia> favoritos = FabricaSecoesCatalogo.obterFavoritosVisiveis(perfil, repositorio);
        if (!favoritos.isEmpty()) {
            add(FabricaSecoesCatalogo.criarSecaoCarrossel(
                "2. Minha Lista (Favoritos)",
                favoritos, false, fornecedorPerfil, carregadorImagens, fornecedorBrilho,
                aoAlternarMinhaLista, aoAbrirDetalhes, cartoesAtivos, rolagemHospedeira
            ));
        } else {
            add(criarDicaSecao(
                "2. Minha Lista (Favoritos)",
                "Clique no botão (+) em qualquer obra ou importe um vídeo local para salvá-lo aqui."
            ));
        }

        add(construirSecaoHistoricoEAvaliacoes(todosItens, perfil));
    }

    private JPanel construirBannerSuperior(
        Perfil perfil,
        RepositorioCatalogo repositorio,
        GerenciadorUsuarios gerenciadorUsuarios,
        ServicoAvaliacaoEFavoritos engajamento,
        Runnable aoSolicitarSalvamento,
        Runnable aoAtualizarCatalogo
    ) {
        JPanel bannerSuperior = new JPanel(new BorderLayout(16, 0));
        bannerSuperior.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        bannerSuperior.setBorder(new EmptyBorder(22, 48, 12, 48));
        bannerSuperior.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel colunaTitulo = new JPanel();
        colunaTitulo.setLayout(new BoxLayout(colunaTitulo, BoxLayout.Y_AXIS));
        colunaTitulo.setOpaque(false);
        colunaTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        colunaTitulo.setMinimumSize(new Dimension(100, 44));

        JLabel rotuloTitulo = new JLabel("Minhas Mídias (" + (perfil != null ? perfil.getNome() : "Perfil") + ")");
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloSub = new JLabel("Títulos em andamento, favoritos, histórico (RN03) e vídeos locais.");
        rotuloSub.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        rotuloSub.setForeground(TemaCineTrinta.TEXTO_CINZA);
        rotuloSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        colunaTitulo.add(rotuloTitulo);
        colunaTitulo.add(Box.createVerticalStrut(4));
        colunaTitulo.add(rotuloSub);

        BotaoEstilizado botaoImportar = new BotaoEstilizado("Importar Vídeo Local", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
        botaoImportar.addActionListener(evento -> {
            if (perfil == null) {
                AlertasInterface.exibirErro(SwingUtilities.getWindowAncestor(this), "Perfil não selecionado", "Selecione um perfil antes de importar vídeos.");
                return;
            }
            DialogoImportarVideoLocal.exibir(
                SwingUtilities.getWindowAncestor(this),
                perfil, repositorio, gerenciadorUsuarios, engajamento, aoSolicitarSalvamento, aoAtualizarCatalogo
            );
        });
        JPanel envoltorioBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        envoltorioBotao.setOpaque(false);
        envoltorioBotao.add(botaoImportar);

        bannerSuperior.add(colunaTitulo, BorderLayout.CENTER);
        bannerSuperior.add(envoltorioBotao, BorderLayout.EAST);
        return bannerSuperior;
    }

    private JPanel construirSecaoHistoricoEAvaliacoes(List<Midia> todosItens, Perfil perfil) {
        JPanel secao = new JPanel();
        secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
        secao.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        secao.setBorder(new EmptyBorder(14, 48, 16, 48));
        secao.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel("3. Histórico & Avaliações (RN03)");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        secao.add(titulo);
        secao.add(Box.createRigidArea(new Dimension(0, 10)));

        if (perfil == null) {
            return secao;
        }

        List<Midia> consumidos = new ArrayList<>();
        for (Midia midia : todosItens) {
            int assistido = perfil.getMinutosAssistidos(midia.getId());
            Avaliacao avPerfil = encontrarAvaliacaoPerfil(perfil.getNome(), midia.getId());
            if (assistido > 0 || avPerfil != null) {
                consumidos.add(midia);
            }
        }

        if (consumidos.isEmpty()) {
            JLabel vazio = new JLabel("Você ainda não assistiu ou avaliou nenhum título neste perfil.");
            vazio.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
            vazio.setForeground(TemaCineTrinta.TEXTO_SUAVE);
            vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
            secao.add(vazio);
            return secao;
        }

        for (Midia midia : consumidos) {
            secao.add(criarLinhaHistorico(midia, perfil));
            secao.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        return secao;
    }

    private JPanel criarLinhaHistorico(Midia midia, Perfil perfil) {
        JPanel linha = new JPanel(new BorderLayout(14, 0));
        linha.setBackground(new Color(24, 25, 32));
        linha.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 50, 62), 1),
            new EmptyBorder(12, 16, 12, 16)
        ));
        linha.setMinimumSize(new Dimension(320, 88));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);

        int durTotal = Math.max(1, midia.getDuracaoTotalMinutos());
        int assistido = perfil.getMinutosAssistidos(midia.getId());
        double percentual = Math.min(100.0, (assistido * 100.0) / durTotal);
        boolean concluido = midia.getDuracaoTotalMinutos() > 0 && assistido >= durTotal;
        boolean rn03Liberado = midia.getDuracaoTotalMinutos() > 0 && assistido * 5 >= durTotal;
        int faltaMin = Math.max(0, (int) Math.ceil(durTotal * 0.20) - assistido);
        Avaliacao avaliacao = encontrarAvaliacaoPerfil(perfil.getNome(), midia.getId());

        JPanel infoEsquerda = new JPanel(new GridLayout(3, 1, 0, 3));
        infoEsquerda.setOpaque(false);
        infoEsquerda.setMinimumSize(new Dimension(120, 44));

        String rotulo = midia.getClassificacao() != null ? midia.getClassificacao().getRotulo() : "L";
        JLabel rotuloTitulo = new JLabel(midia.getTitulo() + "   [" + midia.getTipoMidia() + " • " + rotulo + "]");
        rotuloTitulo.setFont(TemaCineTrinta.FONTE_CARTAO_TITULO);
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        String textoSituacao = String.format(
            Locale.US,
            "Progresso: %d/%d min (%.0f%%) — %s  •  %s",
            assistido, durTotal, percentual,
            concluido ? "Concluído (100%)" : "Em andamento",
            rn03Liberado ? "RN03: Avaliação liberada (>=20%)" : "RN03: Faltam " + faltaMin + " min (<20%)"
        );
        JLabel rotuloSituacao = new JLabel(textoSituacao);
        rotuloSituacao.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        rotuloSituacao.setForeground(rn03Liberado ? TemaCineTrinta.VERDE_DESTAQUE : TemaCineTrinta.DOURADO_ESTRELA);

        String textoAvaliacao = avaliacao != null
            ? ("Sua nota: " + "★".repeat(avaliacao.getEstrelas()) + "☆".repeat(5 - avaliacao.getEstrelas()) + " — \"" + avaliacao.getComentario() + "\"")
            : "Ainda não avaliado por este perfil.";
        JLabel rotuloAvaliacao = new JLabel(textoAvaliacao);
        rotuloAvaliacao.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        rotuloAvaliacao.setForeground(avaliacao != null ? TemaCineTrinta.TEXTO_BRANCO : TemaCineTrinta.TEXTO_SUAVE);

        infoEsquerda.add(rotuloTitulo);
        infoEsquerda.add(rotuloSituacao);
        infoEsquerda.add(rotuloAvaliacao);

        JPanel botoesDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botoesDireita.setOpaque(false);

        BotaoEstilizado botaoAssistir = new BotaoEstilizado("Assistir", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.REPRODUZIR);
        botaoAssistir.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoAssistir.setBorder(new EmptyBorder(7, 28, 7, 12));
        botaoAssistir.addActionListener(evento -> {
            if (aoReproduzirDireto != null) {
                aoReproduzirDireto.accept(midia);
            }
        });

        BotaoEstilizado botaoDetalhes = new BotaoEstilizado("Detalhes / Avaliar", new Color(48, 50, 62), Color.WHITE, BotaoEstilizado.TipoIcone.INFORMACAO);
        botaoDetalhes.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        botaoDetalhes.setBorder(new EmptyBorder(7, 30, 7, 12));
        botaoDetalhes.addActionListener(evento -> {
            if (aoAbrirDetalhes != null) {
                aoAbrirDetalhes.accept(midia);
            }
        });

        botoesDireita.add(botaoAssistir);
        botoesDireita.add(botaoDetalhes);

        linha.add(infoEsquerda, BorderLayout.CENTER);
        linha.add(botoesDireita, BorderLayout.EAST);
        return linha;
    }

    private Avaliacao encontrarAvaliacaoPerfil(String nomePerfil, String idMidia) {
        for (Avaliacao av : servicoEngajamento.listarAvaliacoesDaMidia(idMidia)) {
            if (av.getNomePerfilAutor().equalsIgnoreCase(nomePerfil)) {
                return av;
            }
        }
        return null;
    }

    private static JPanel criarDicaSecao(String titulo, String subtitulo) {
        JPanel painel = new JPanel() {
            @Override
            public Dimension getMaximumSize() {
                Dimension pref = getPreferredSize();
                return new Dimension(Integer.MAX_VALUE, pref != null ? pref.height : 96);
            }
        };
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        painel.setBorder(new EmptyBorder(10, 48, 12, 48));
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloSub = new JLabel(subtitulo);
        rotuloSub.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        rotuloSub.setForeground(TemaCineTrinta.TEXTO_SUAVE);
        rotuloSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        rotuloSub.setMinimumSize(new Dimension(100, 18));

        painel.add(rotuloTitulo);
        painel.add(Box.createVerticalStrut(4));
        painel.add(rotuloSub);
        return painel;
    }
}
