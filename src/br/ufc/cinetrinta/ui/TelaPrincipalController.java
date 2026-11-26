// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Objects;
import javax.swing.JFrame;
import javax.swing.JPanel;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.engajamento.GeradorRelatorios;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.ClassificacaoIndicativaException;
import br.ufc.cinetrinta.exceptions.FavoritoDuplicadoException;
import br.ufc.cinetrinta.persistencia.DadosSistemaDTO;
import br.ufc.cinetrinta.persistencia.PersistenciaService;
import br.ufc.cinetrinta.player.EstadoPlayer;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.CarregadorImagemAssincrono;
import br.ufc.cinetrinta.ui.reprodutor.DialogoReprodutorCineTrinta;
import br.ufc.cinetrinta.ui.telas.DialogoDetalhesMidia;
import br.ufc.cinetrinta.ui.telas.PainelAbertura;
import br.ufc.cinetrinta.ui.telas.PainelAdministracao;
import br.ufc.cinetrinta.ui.telas.PainelAutenticacao;
import br.ufc.cinetrinta.ui.telas.PainelCatalogo;
import br.ufc.cinetrinta.ui.telas.PainelSelecaoPerfil;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Controlador Principal da Interface Gráfica (RF05).
 * Orquestra Abertura -> Autenticação -> Perfis -> Catálogo -> Reprodutor / Administração,
 * garantindo persistência automática (RF04) e respeito integral às regras RN01, RN02 e RN03.
 */
public class TelaPrincipalController extends JFrame {

    private static final String CARTAO_ABERTURA = "ABERTURA";
    private static final String CARTAO_AUTENTICACAO = "AUTENTICACAO";
    private static final String CARTAO_PERFIS = "PERFIS";
    private static final String CARTAO_CATALOGO = "CATALOGO";
    private static final String CARTAO_ADMINISTRACAO = "ADMINISTRACAO";

    private final RepositorioCatalogo repositorioCatalogo;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final ServicoAvaliacaoEFavoritos servicoEngajamento;
    private final GeradorRelatorios geradorRelatorios;
    private final PersistenciaService persistenciaService;
    private final String diretorioDados;
    private final MotorReproducao motorReproducao;
    private final CarregadorImagemAssincrono carregadorImagens = new CarregadorImagemAssincrono();

    private final CardLayout cartoesPrincipais = new CardLayout();
    private final JPanel conteinerPrincipal = new JPanel(cartoesPrincipais);

    private ContaAssinante contaAtiva;
    private Perfil perfilAtivo;
    private boolean dialogoModalAberto = false;
    private String cartaoAnteriorAdmin = CARTAO_AUTENTICACAO;

    private PainelAbertura painelAbertura;
    private PainelAutenticacao painelAutenticacao;
    private PainelSelecaoPerfil painelSelecaoPerfil;
    private PainelCatalogo painelCatalogo;
    private PainelAdministracao painelAdministracao;

    public TelaPrincipalController(
        RepositorioCatalogo repositorioCatalogo,
        GerenciadorUsuarios gerenciadorUsuarios,
        ServicoAvaliacaoEFavoritos servicoEngajamento,
        GeradorRelatorios geradorRelatorios,
        PersistenciaService persistenciaService,
        String diretorioDados,
        MotorReproducao motorReproducao
    ) {
        this.repositorioCatalogo = Objects.requireNonNull(repositorioCatalogo);
        this.gerenciadorUsuarios = Objects.requireNonNull(gerenciadorUsuarios);
        this.servicoEngajamento = Objects.requireNonNull(servicoEngajamento);
        this.geradorRelatorios = Objects.requireNonNull(geradorRelatorios);
        this.persistenciaService = Objects.requireNonNull(persistenciaService);
        this.diretorioDados = diretorioDados != null ? diretorioDados : "dados";
        this.motorReproducao = Objects.requireNonNull(motorReproducao);

        setTitle("CineTrinta — Streaming & Gestão Audiovisual");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaCineTrinta.FUNDO_ESCURO);

        inicializarTelas();
        setContentPane(conteinerPrincipal);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                encerrarAplicacao();
            }
        });

        cartoesPrincipais.show(conteinerPrincipal, CARTAO_ABERTURA);
    }

    private void inicializarTelas() {
        conteinerPrincipal.setBackground(TemaCineTrinta.FUNDO_ESCURO);

        painelAbertura = new PainelAbertura(() -> cartoesPrincipais.show(conteinerPrincipal, CARTAO_AUTENTICACAO));

        painelAutenticacao = new PainelAutenticacao(
            gerenciadorUsuarios,
            conta -> {
                this.contaAtiva = conta;
                this.perfilAtivo = null;
                painelSelecaoPerfil.definirConta(conta);
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_PERFIS);
            },
            () -> abrirModoAdministracao(CARTAO_AUTENTICACAO)
        );

        painelSelecaoPerfil = new PainelSelecaoPerfil(
            perfil -> {
                this.perfilAtivo = perfil;
                painelCatalogo.aoAtivar(perfil);
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_CATALOGO);
            },
            () -> {
                this.contaAtiva = null;
                this.perfilAtivo = null;
                painelAutenticacao.limparCampos();
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_AUTENTICACAO);
            },
            () -> abrirModoAdministracao(CARTAO_PERFIS)
        );

        painelCatalogo = new PainelCatalogo(
            repositorioCatalogo,
            gerenciadorUsuarios,
            servicoEngajamento,
            geradorRelatorios,
            carregadorImagens,
            () -> perfilAtivo,
            () -> dialogoModalAberto,
            this::alternarNaMinhaLista,
            this::abrirModalDetalhes,
            midia -> iniciarReproducaoNaInterface(midia, -1, -1),
            () -> {
                painelSelecaoPerfil.reconstruirCartoes();
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_PERFIS);
            },
            this::salvarDadosSilenciosamente,
            () -> abrirModoAdministracao(CARTAO_CATALOGO)
        );

        painelAdministracao = new PainelAdministracao(
            repositorioCatalogo,
            gerenciadorUsuarios,
            geradorRelatorios,
            () -> painelCatalogo.atualizarAposMudancaCatalogo(),
            this::salvarDadosComRetorno,
            () -> {
                painelCatalogo.atualizarAposMudancaCatalogo();
                painelSelecaoPerfil.reconstruirCartoes();
                cartoesPrincipais.show(conteinerPrincipal, cartaoAnteriorAdmin);
            }
        );

        conteinerPrincipal.add(painelAbertura, CARTAO_ABERTURA);
        conteinerPrincipal.add(painelAutenticacao, CARTAO_AUTENTICACAO);
        conteinerPrincipal.add(painelSelecaoPerfil, CARTAO_PERFIS);
        conteinerPrincipal.add(painelCatalogo, CARTAO_CATALOGO);
        conteinerPrincipal.add(painelAdministracao, CARTAO_ADMINISTRACAO);
    }

    private void abrirModoAdministracao(String cartaoOrigem) {
        this.cartaoAnteriorAdmin = cartaoOrigem != null ? cartaoOrigem : CARTAO_AUTENTICACAO;
        painelAdministracao.atualizarTudo();
        cartoesPrincipais.show(conteinerPrincipal, CARTAO_ADMINISTRACAO);
    }

    private void alternarNaMinhaLista(Midia item) {
        if (perfilAtivo == null || item == null) {
            return;
        }
        if (perfilAtivo.getMinhaListaFavoritos().contains(item)) {
            servicoEngajamento.removerDosFavoritos(perfilAtivo, item);
        } else {
            try {
                servicoEngajamento.adicionarAosFavoritos(perfilAtivo, item);
            } catch (FavoritoDuplicadoException ex) {
                AlertasInterface.exibirErro(this, "Minha Lista (RN03)", ex.getMessage());
            }
        }
        painelCatalogo.repintarApenasCartoes();
    }

    private void abrirModalDetalhes(Midia item) {
        if (item == null || perfilAtivo == null) {
            return;
        }
        try {
            gerenciadorUsuarios.validarAcessoEtario(perfilAtivo, item);
        } catch (ClassificacaoIndicativaException ex) {
            AlertasInterface.exibirErro(this, "Bloqueio Parental (RN02)", ex.getMessage());
            return;
        }

        dialogoModalAberto = true;
        DialogoDetalhesMidia dialogo = new DialogoDetalhesMidia(
            this,
            item,
            perfilAtivo,
            servicoEngajamento,
            carregadorImagens,
            this::iniciarReproducaoNaInterface,
            () -> painelCatalogo.repintarApenasCartoes()
        );
        dialogo.setVisible(true);
        dialogoModalAberto = false;
        painelCatalogo.atualizarAposMudancaCatalogo();
    }

    private void iniciarReproducaoNaInterface(Midia midia, int indiceTemporada, int indiceEpisodio) {
        if (midia == null || perfilAtivo == null) {
            return;
        }
        try {
            if (midia instanceof Serie && indiceTemporada >= 0 && indiceEpisodio >= 0) {
                motorReproducao.iniciarReproducao(perfilAtivo, midia, indiceTemporada, indiceEpisodio);
            } else {
                motorReproducao.iniciarReproducao(perfilAtivo, midia);
            }
        } catch (ClassificacaoIndicativaException ex) {
            AlertasInterface.exibirErro(this, "Bloqueio Parental (RN02)", ex.getMessage());
            return;
        }

        dialogoModalAberto = true;
        DialogoReprodutorCineTrinta dialogoReprodutor = new DialogoReprodutorCineTrinta(this, motorReproducao);
        dialogoReprodutor.setVisible(true);
        dialogoModalAberto = false;
        painelCatalogo.atualizarAposMudancaCatalogo();
    }

    private void salvarDadosSilenciosamente() {
        try {
            salvarSistema();
        } catch (IOException ex) {
            AlertasInterface.exibirErro(this, "Erro ao Salvar (RF04)", "Não foi possível salvar os arquivos: " + ex.getMessage());
        }
    }

    private void salvarDadosComRetorno() {
        try {
            salvarSistema();
            AlertasInterface.exibirInformacao(this, "Persistência (RF04)", "Dados salvos com sucesso em \"" + diretorioDados + "\".");
        } catch (IOException ex) {
            AlertasInterface.exibirErro(this, "Erro ao Salvar (RF04)", "Não foi possível salvar os arquivos: " + ex.getMessage());
        }
    }

    private void salvarSistema() throws IOException {
        DadosSistemaDTO dados = new DadosSistemaDTO(
            repositorioCatalogo.listarTodas(),
            gerenciadorUsuarios.listarTodasContas(),
            servicoEngajamento.listarTodasAvaliacoes()
        );
        persistenciaService.salvarDados(dados, diretorioDados);
    }

    private void encerrarAplicacao() {
        if (painelAbertura != null) {
            painelAbertura.pararAnimacao();
        }
        if (painelCatalogo != null) {
            painelCatalogo.pararTemporizadores();
        }
        if (motorReproducao.getEstadoAtual() != EstadoPlayer.PARADO) {
            motorReproducao.parar();
        }
        try {
            salvarSistema();
        } catch (IOException ex) {
            AlertasInterface.exibirErro(this, "Erro ao Salvar (RF04)", "Falha ao gravar dados no encerramento: " + ex.getMessage());
        }
        dispose();
        System.exit(0);
    }

    @Override
    public void dispose() {
        if (painelAbertura != null) {
            painelAbertura.pararAnimacao();
        }
        if (painelCatalogo != null) {
            painelCatalogo.pararTemporizadores();
        }
        super.dispose();
    }
}
