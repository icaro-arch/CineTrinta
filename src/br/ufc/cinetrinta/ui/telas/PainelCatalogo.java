// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.engajamento.GeradorRelatorios;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.ui.componentes.CarregadorImagemAssincrono;
import br.ufc.cinetrinta.ui.componentes.PainelDestaque;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta.PainelRolavel;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Tela 3: Vitrine Principal do Catálogo coordenando navegação, busca, carrosséis e área "Minhas Mídias".
 */
public class PainelCatalogo extends JPanel {

    private final RepositorioCatalogo repositorio;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final ServicoAvaliacaoEFavoritos servicoEngajamento;
    private final GeradorRelatorios geradorRelatorios;
    private final CarregadorImagemAssincrono carregadorImagens;

    private final Supplier<Perfil> fornecedorPerfil;
    private final Supplier<Boolean> fornecedorModalAberto;
    private final Consumer<Midia> aoAlternarMinhaLista;
    private final Consumer<Midia> aoAbrirDetalhes;
    private final Consumer<Midia> aoReproduzirDireto;
    private final Runnable aoSolicitarSalvamento;
    private final Runnable aoAbrirAdmin;

    private String abaAtiva = "Início";
    private String termoBusca = "";
    private float faseBrilho = 0.0f;

    private final List<JComponent> cartoesAtivos = new ArrayList<>();
    private final BarraNavegacaoCatalogo barraNavegacao;
    private final PainelRolavel conteudoPrincipal;
    private final JScrollPane rolagemPrincipal;
    private final PainelDestaque painelDestaque;
    private final Timer temporizadorBrilho;

    public PainelCatalogo(
        RepositorioCatalogo repositorio,
        GerenciadorUsuarios gerenciadorUsuarios,
        ServicoAvaliacaoEFavoritos servicoEngajamento,
        GeradorRelatorios geradorRelatorios,
        CarregadorImagemAssincrono carregadorImagens,
        Supplier<Perfil> fornecedorPerfil,
        Supplier<Boolean> fornecedorModalAberto,
        Consumer<Midia> aoAlternarMinhaLista,
        Consumer<Midia> aoAbrirDetalhes,
        Consumer<Midia> aoReproduzirDireto,
        Runnable aoTrocarPerfil,
        Runnable aoSolicitarSalvamento,
        Runnable aoAbrirAdmin
    ) {
        this.repositorio = repositorio;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.servicoEngajamento = servicoEngajamento != null ? servicoEngajamento : new ServicoAvaliacaoEFavoritos();
        this.geradorRelatorios = geradorRelatorios;
        this.carregadorImagens = carregadorImagens;
        this.fornecedorPerfil = fornecedorPerfil;
        this.fornecedorModalAberto = fornecedorModalAberto;
        this.aoAlternarMinhaLista = aoAlternarMinhaLista;
        this.aoAbrirDetalhes = aoAbrirDetalhes;
        this.aoReproduzirDireto = aoReproduzirDireto;
        this.aoSolicitarSalvamento = aoSolicitarSalvamento;
        this.aoAbrirAdmin = aoAbrirAdmin;

        setLayout(new BorderLayout());
        setBackground(TemaCineTrinta.FUNDO_ESCURO);
        setFocusable(true);

        this.barraNavegacao = new BarraNavegacaoCatalogo(
            fornecedorPerfil,
            abaAtiva,
            this::alternarAbaNavegacao,
            consulta -> {
                String normalizado = consulta != null ? consulta.trim() : "";
                if (!normalizado.equals(this.termoBusca)) {
                    this.termoBusca = normalizado;
                    reconstruirSecoesCatalogo();
                }
            },
            () -> {
                pararTemporizadores();
                if (aoTrocarPerfil != null) {
                    aoTrocarPerfil.run();
                }
            }
        );
        add(barraNavegacao, BorderLayout.NORTH);

        conteudoPrincipal = new PainelRolavel();
        conteudoPrincipal.setLayout(new BoxLayout(conteudoPrincipal, BoxLayout.Y_AXIS));
        conteudoPrincipal.setBackground(TemaCineTrinta.FUNDO_ESCURO);

        painelDestaque = new PainelDestaque(
            selecionarDestaques(),
            carregadorImagens,
            fornecedorPerfil,
            fornecedorModalAberto,
            () -> faseBrilho,
            aoReproduzirDireto,
            aoAlternarMinhaLista,
            aoAbrirDetalhes
        );

        rolagemPrincipal = new JScrollPane(conteudoPrincipal);
        TemaCineTrinta.configurarRolagemVertical(rolagemPrincipal, TemaCineTrinta.FUNDO_ESCURO, 24);
        add(rolagemPrincipal, BorderLayout.CENTER);

        temporizadorBrilho = new Timer(28, evento -> {
            boolean modalAberto = this.fornecedorModalAberto != null && Boolean.TRUE.equals(this.fornecedorModalAberto.get());
            if (!isShowing() || modalAberto || this.carregadorImagens == null || !this.carregadorImagens.possuiCarregamentoAtivo()) {
                return;
            }
            faseBrilho = (faseBrilho + 0.018f) % 1.0f;
            for (JComponent cartao : cartoesAtivos) {
                if (cartao.isShowing()) {
                    cartao.repaint();
                }
            }
        });

        reconstruirSecoesCatalogo();
    }

    public void aoAtivar(Perfil perfil) {
        if (barraNavegacao != null) {
            barraNavegacao.definirPerfil(perfil);
        }
        if (painelDestaque != null) {
            painelDestaque.definirItensDestaque(selecionarDestaques());
            painelDestaque.sincronizarBotoesSlideAtual();
        }
        alternarAbaNavegacao("Início");
        if (temporizadorBrilho != null && !temporizadorBrilho.isRunning()) {
            temporizadorBrilho.start();
        }
        rolagemPrincipal.getVerticalScrollBar().setValue(0);
        requestFocusInWindow();
    }

    public void pararTemporizadores() {
        if (painelDestaque != null) {
            painelDestaque.pararTemporizadores();
        }
        if (temporizadorBrilho != null) {
            temporizadorBrilho.stop();
        }
    }

    public void atualizarAposMudancaCatalogo() {
        if (painelDestaque != null) {
            painelDestaque.definirItensDestaque(selecionarDestaques());
            painelDestaque.sincronizarBotoesSlideAtual();
        }
        int posicaoRolagem = rolagemPrincipal != null ? rolagemPrincipal.getVerticalScrollBar().getValue() : 0;
        reconstruirSecoesCatalogo();
        if (rolagemPrincipal != null) {
            SwingUtilities.invokeLater(() -> rolagemPrincipal.getVerticalScrollBar().setValue(posicaoRolagem));
        }
    }

    public void repintarApenasCartoes() {
        if (painelDestaque != null) {
            painelDestaque.sincronizarBotoesSlideAtual();
        }
        for (JComponent cartao : cartoesAtivos) {
            cartao.repaint();
        }
        if ("Início".equals(abaAtiva) || "Minhas Mídias".equals(abaAtiva)) {
            int posicaoRolagem = rolagemPrincipal.getVerticalScrollBar().getValue();
            reconstruirSecoesCatalogo();
            SwingUtilities.invokeLater(() -> rolagemPrincipal.getVerticalScrollBar().setValue(posicaoRolagem));
        }
    }

    private List<Midia> selecionarDestaques() {
        Perfil perfil = fornecedorPerfil != null ? fornecedorPerfil.get() : null;
        List<Midia> acessiveis = new ArrayList<>();
        for (Midia midia : repositorio.listarTodas()) {
            if (perfil == null || perfil.podeAcessarMidia(midia)) {
                acessiveis.add(midia);
            }
        }
        List<Midia> ordenadas = geradorRelatorios.gerarTop10MaisAssistidos(acessiveis);
        List<Midia> escolhidas = new ArrayList<>();
        for (Midia midia : ordenadas) {
            if (escolhidas.size() >= 3) {
                break;
            }
            escolhidas.add(midia);
        }
        return escolhidas;
    }

    private void alternarAbaNavegacao(String aba) {
        abaAtiva = aba;
        if (barraNavegacao != null) {
            barraNavegacao.definirAbaAtiva(aba);
        }
        reconstruirSecoesCatalogo();
        rolagemPrincipal.getVerticalScrollBar().setValue(0);
        requestFocusInWindow();
    }

    public void reconstruirSecoesCatalogo() {
        cartoesAtivos.clear();
        conteudoPrincipal.removeAll();

        List<Midia> todosItens = repositorio.listarTodas();
        Perfil perfil = fornecedorPerfil != null ? fornecedorPerfil.get() : null;
        boolean buscando = !termoBusca.isEmpty();

        if (painelDestaque != null) {
            if (!buscando && "Início".equals(abaAtiva) && !selecionarDestaques().isEmpty()) {
                painelDestaque.iniciarTemporizadoresSeNecessario();
                painelDestaque.sincronizarBotoesSlideAtual();
            } else {
                painelDestaque.pararTemporizadores();
            }
        }

        if (buscando) {
            construirResultadosBusca(todosItens);
        } else {
            switch (abaAtiva) {
                case "Início" -> construirVisaoInicio(todosItens, perfil);
                case "Séries" -> construirVisaoPorTipo(todosItens, Serie.class, "Séries no Catálogo",
                    "Nenhuma série cadastrada",
                    "Cadastre séries no Modo Administrador ou gerencie seus vídeos em Minhas Mídias.");
                case "Filmes" -> construirVisaoPorTipo(todosItens, Filme.class, "Filmes no Catálogo",
                    "Nenhum filme cadastrado",
                    "Importe um vídeo local em Minhas Mídias ou adicione filmes no Modo Administrador.");
                case "Documentários" -> construirVisaoPorTipo(todosItens, Documentario.class, "Documentários no Catálogo",
                    "Nenhum documentário cadastrado",
                    "Importe vídeos em Minhas Mídias ou adicione documentários no Modo Administrador.");
                case "Minhas Mídias" -> conteudoPrincipal.add(new PainelMinhasMidias(
                    todosItens, perfil, repositorio, gerenciadorUsuarios, servicoEngajamento,
                    carregadorImagens, fornecedorPerfil, () -> faseBrilho,
                    aoAlternarMinhaLista, aoAbrirDetalhes, aoReproduzirDireto, cartoesAtivos, rolagemPrincipal,
                    aoSolicitarSalvamento, this::atualizarAposMudancaCatalogo
                ));
                default -> { }
            }
        }

        conteudoPrincipal.add(FabricaSecoesCatalogo.criarEspacoVertical(44));
        conteudoPrincipal.revalidate();
        conteudoPrincipal.repaint();
    }

    private void construirResultadosBusca(List<Midia> todosItens) {
        JPanel cabecalhoBusca = new JPanel(new BorderLayout());
        cabecalhoBusca.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        cabecalhoBusca.setBorder(new EmptyBorder(24, 48, 8, 48));
        cabecalhoBusca.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalhoBusca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel rotuloResultado = new JLabel("Resultados para \"" + termoBusca + "\"");
        rotuloResultado.setFont(new Font("SansSerif", Font.BOLD, 22));
        rotuloResultado.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        cabecalhoBusca.add(rotuloResultado, BorderLayout.WEST);
        conteudoPrincipal.add(cabecalhoBusca);

        List<Midia> encontrados = FabricaSecoesCatalogo.filtrarPorBusca(todosItens, termoBusca);
        if (encontrados.isEmpty()) {
            conteudoPrincipal.add(FabricaSecoesCatalogo.criarEstadoVazio(
                "Nenhum título encontrado para \"" + termoBusca + "\"",
                "Tente buscar por outro título, gênero, ano ou direção.",
                "Limpar busca",
                () -> {
                    if (barraNavegacao != null) {
                        barraNavegacao.limparBusca();
                    }
                }
            ));
        } else {
            adicionarCarrossel("Encontrados no Acervo", encontrados, false);
        }
    }

    private void construirVisaoInicio(List<Midia> todosItens, Perfil perfil) {
        if (!selecionarDestaques().isEmpty()) {
            conteudoPrincipal.add(painelDestaque);
            conteudoPrincipal.add(FabricaSecoesCatalogo.criarEspacoVertical(14));
        }

        List<Midia> favoritosInicio = FabricaSecoesCatalogo.obterFavoritosVisiveis(perfil, repositorio);
        if (!favoritosInicio.isEmpty() && perfil != null) {
            adicionarCarrossel("Minha Lista (" + perfil.getNome() + ")", favoritosInicio, false);
        }

        List<Midia> continuarAssistindo = FabricaSecoesCatalogo.obterContinuarAssistindo(todosItens, perfil);
        if (!continuarAssistindo.isEmpty()) {
            adicionarCarrossel("Continuar Assistindo", continuarAssistindo, false);
        }

        List<Midia> top10 = geradorRelatorios.gerarTop10MaisAssistidos(todosItens);
        if (!top10.isEmpty()) {
            adicionarCarrossel("Top 10 Mais Assistidos (RF03)", top10, true);
        }

        List<Midia> filmes = FabricaSecoesCatalogo.filtrarPorTipo(todosItens, Filme.class);
        if (!filmes.isEmpty()) {
            adicionarCarrossel("Filmes em Destaque", filmes, false);
        }

        List<Midia> series = FabricaSecoesCatalogo.filtrarPorTipo(todosItens, Serie.class);
        if (!series.isEmpty()) {
            adicionarCarrossel("Séries no Catálogo", series, false);
        }

        List<Midia> docs = FabricaSecoesCatalogo.filtrarPorTipo(todosItens, Documentario.class);
        if (!docs.isEmpty()) {
            adicionarCarrossel("Documentários & Especiais", docs, false);
        }

        Map<Genero, List<Midia>> porGenero = FabricaSecoesCatalogo.agruparPorGenero(todosItens);
        for (Map.Entry<Genero, List<Midia>> entrada : porGenero.entrySet()) {
            if (!entrada.getValue().isEmpty()) {
                adicionarCarrossel(entrada.getKey().getDescricao(), entrada.getValue(), false);
            }
        }

        if (todosItens.isEmpty()) {
            conteudoPrincipal.add(FabricaSecoesCatalogo.criarEspacoVertical(26));
            conteudoPrincipal.add(criarEstadoVazioAtalhos(
                "Nenhum título no catálogo local",
                "Importe vídeos locais em Minhas Mídias ou cadastre títulos no Modo Administrador."
            ));
        } else if (selecionarDestaques().isEmpty() && top10.isEmpty() && filmes.isEmpty() && series.isEmpty() && docs.isEmpty()) {
            conteudoPrincipal.add(FabricaSecoesCatalogo.criarEspacoVertical(26));
            conteudoPrincipal.add(criarEstadoVazioAtalhos(
                "Nenhum título disponível para este perfil",
                "A classificação indicativa ocultou os títulos atuais. Importe ou cadastre mídias adequadas ao perfil."
            ));
        }
    }

    private void construirVisaoPorTipo(
        List<Midia> todosItens,
        Class<?> classeTipo,
        String tituloSecao,
        String tituloVazio,
        String mensagemVazia
    ) {
        conteudoPrincipal.add(FabricaSecoesCatalogo.criarEspacoVertical(18));
        List<Midia> filtrados = FabricaSecoesCatalogo.filtrarPorTipo(todosItens, classeTipo);
        if (filtrados.isEmpty()) {
            conteudoPrincipal.add(criarEstadoVazioAtalhos(tituloVazio, mensagemVazia));
        } else {
            adicionarCarrossel(tituloSecao, filtrados, false);
        }
    }

    private void adicionarCarrossel(String titulo, List<Midia> itens, boolean modoTop10) {
        conteudoPrincipal.add(FabricaSecoesCatalogo.criarSecaoCarrossel(
            titulo,
            itens,
            modoTop10,
            fornecedorPerfil,
            carregadorImagens,
            () -> faseBrilho,
            aoAlternarMinhaLista,
            aoAbrirDetalhes,
            cartoesAtivos,
            rolagemPrincipal
        ));
    }

    private JPanel criarEstadoVazioAtalhos(String titulo, String mensagem) {
        return FabricaSecoesCatalogo.criarEstadoVazio(
            titulo,
            mensagem,
            "Ir para Minhas Mídias (+ Importar Vídeo)",
            () -> alternarAbaNavegacao("Minhas Mídias"),
            aoAbrirAdmin != null ? "Abrir Modo Administrador" : null,
            aoAbrirAdmin
        );
    }
}
