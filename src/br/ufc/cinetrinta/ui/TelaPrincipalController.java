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
import br.ufc.cinetrinta.persistencia.DadosSistemaDTO;
import br.ufc.cinetrinta.persistencia.PersistenciaService;
import br.ufc.cinetrinta.player.EstadoPlayer;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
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

// controlador principal da interface grafica
// orquestra abertura -> autenticacaoo -> perfis -> catalogo -> reprodutor / administracao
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

    // painel que organiza as telas empilhadas
    private final CardLayout cartoesPrincipais = new CardLayout();
    private final JPanel conteinerPrincipal = new JPanel(cartoesPrincipais);

    private ContaAssinante contaLogada;
    private Perfil perfilAtivo;
    private boolean dialogoModalAberto = false;
    // armazena a ultima tela antes de abrir o painel de administracao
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
        // caso nulo assume a pasta dados como padrao
        this.diretorioDados = diretorioDados != null ? diretorioDados : "dados";
        this.motorReproducao = Objects.requireNonNull(motorReproducao);

        setTitle("CineTrinta — Streaming & Gestão Audiovisual");
        // nao fecha bruscamente ao clicar no X
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaCineTrinta.FUNDO_ESCURO);

        inicializarTelas();
        setContentPane(conteinerPrincipal);

        // tratamento do fechamento repentino da janela, salva os dados antes de fechar
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                encerrarAplicacao();
            }
        });

        // inicia com a tela de abertura
        cartoesPrincipais.show(conteinerPrincipal, CARTAO_ABERTURA);
    }

    private void inicializarTelas() {
        conteinerPrincipal.setBackground(TemaCineTrinta.FUNDO_ESCURO);

        // mostra a tela de abertura e ao acabar troca para a tela de autenticacao
        painelAbertura = new PainelAbertura(() -> cartoesPrincipais.show(conteinerPrincipal, CARTAO_AUTENTICACAO));

        painelAutenticacao = new PainelAutenticacao(
            gerenciadorUsuarios,
            // se logar com sucesso mostra a tela de selecao de perfis
            conta -> {
                this.contaLogada = conta;
                this.perfilAtivo = null; // zera perfil anteriormente ativo
                painelSelecaoPerfil.definirConta(conta);
                salvarDadosSilenciosamente();
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_PERFIS);
            },
            () -> abrirModoAdministracao(CARTAO_AUTENTICACAO) // anota que veio da autenticacao em um runnable
        );

        painelSelecaoPerfil = new PainelSelecaoPerfil(
            perfil -> {
                this.perfilAtivo = perfil;
                painelCatalogo.aoAtivar(perfil); // carrega daquele perfil logado
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_CATALOGO);
            },
            () -> { // runnable chamado pelo botao sair do perfil
                this.contaLogada = null;
                this.perfilAtivo = null;
                painelAutenticacao.limparCampos();
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_AUTENTICACAO);
            },
            () -> abrirModoAdministracao(CARTAO_PERFIS), // anota que veio da selecao de perfis em um runnable
            contaExcluida -> {
                if (contaExcluida != null) {
                    gerenciadorUsuarios.removerConta(contaExcluida.getEmail());
                }
                this.contaLogada = null;
                this.perfilAtivo = null;
                salvarDadosSilenciosamente();
                painelAutenticacao.limparCampos();
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_AUTENTICACAO);
            },
            this::salvarDadosSilenciosamente
        );

        painelCatalogo = new PainelCatalogo(
            repositorioCatalogo,
            servicoEngajamento,
            geradorRelatorios,
            () -> perfilAtivo, // devolve perfil do momento para checar algo
            () -> dialogoModalAberto,
            this::alternarNaMinhaLista,
            this::abrirModalDetalhes,
            midia -> iniciarReproducaoNaInterface(midia, -1, -1), // -1, -1 porque nenhum ep foi escolhido
            () -> {
                painelSelecaoPerfil.reconstruirCartoes();
                cartoesPrincipais.show(conteinerPrincipal, CARTAO_PERFIS);
            },
            () -> abrirModoAdministracao(CARTAO_CATALOGO)
        );

        painelAdministracao = new PainelAdministracao(
            repositorioCatalogo,
            gerenciadorUsuarios,
            geradorRelatorios,
            () -> {
                painelCatalogo.atualizarAposMudancaCatalogo(); // salva quando admin fizer alteracao no catalogo
                salvarDadosSilenciosamente();
            },
            this::salvarDadosSilenciosamente,
            contaRemovida -> {
                if (contaLogada != null && contaRemovida != null
                        && contaLogada.getEmail().equalsIgnoreCase(contaRemovida.getEmail())) {
                    this.contaLogada = null;
                    this.perfilAtivo = null;
                    painelSelecaoPerfil.definirConta(null);
                    painelAutenticacao.limparCampos();
                    this.cartaoAnteriorAdmin = CARTAO_AUTENTICACAO;
                }
                salvarDadosSilenciosamente();
            },
            this::salvarDadosComRetorno, // botao salvar no painel admin
            () -> {
                if (contaLogada == null && !CARTAO_AUTENTICACAO.equals(cartaoAnteriorAdmin)) {
                    cartaoAnteriorAdmin = CARTAO_AUTENTICACAO;
                } else if (CARTAO_PERFIS.equals(cartaoAnteriorAdmin) && contaLogada != null) {
                    painelSelecaoPerfil.reconstruirCartoes();
                }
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

    private void alternarNaMinhaLista(Midia midia) {
        if (perfilAtivo == null || midia == null) {
            return;
        }
        AlertasInterface.alternarFavorito(this, perfilAtivo, midia, servicoEngajamento);
        painelCatalogo.repintarApenasCartoes(); // para nao precisar recarregar o catalogo todo
        salvarDadosSilenciosamente();
    }

    private void abrirModalDetalhes(Midia midia) {
        if (midia == null || perfilAtivo == null) {
            return;
        }
        try {
            gerenciadorUsuarios.validarAcessoEtario(perfilAtivo, midia);
        } catch (ClassificacaoIndicativaException ex) {
            AlertasInterface.exibirErro(this, "Bloqueio Parental", ex.getMessage()); // janela de erro bloqueio perfil kids
            return;
        }

        dialogoModalAberto = true; // janela de detalhes esta aberta
        DialogoDetalhesMidia dialogo = new DialogoDetalhesMidia(
            this,
            midia,
            perfilAtivo,
            servicoEngajamento,
            this::iniciarReproducaoNaInterface, // se o usuario clicar em assistir dentro de detalhes
            () -> {
                painelCatalogo.atualizarAposMudancaCatalogo(); // caso usuario tenha avaliado/favoritado dentro da janela
                salvarDadosSilenciosamente();
            }
        );
        dialogo.setVisible(true);
        dialogoModalAberto = false; // janela de detalhes fechada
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
            AlertasInterface.exibirErro(this, "Bloqueio Parental", ex.getMessage());
            return;
        }

        dialogoModalAberto = true; // player aberto
        DialogoReprodutorCineTrinta dialogoReprodutor = new DialogoReprodutorCineTrinta(this, motorReproducao);
        dialogoReprodutor.setVisible(true);
        dialogoModalAberto = false; // player fechado
        painelCatalogo.atualizarAposMudancaCatalogo(); // usuario assistiu dentro da janela
        salvarDadosSilenciosamente();
    }

    private void salvarDadosSilenciosamente() {
        try {
            salvarSistema();
        } catch (IOException ex) {
            AlertasInterface.exibirErro(this, "Erro ao Salvar", "Não foi possível salvar os arquivos: " + ex.getMessage());
        }
    }

    // botao salvar do painel admin
    private void salvarDadosComRetorno() {
        try {
            salvarSistema();
            AlertasInterface.exibirInformacao(this, "Dados Salvos", "Dados salvos com sucesso em \"" + diretorioDados + "\".");
        } catch (IOException ex) {
            AlertasInterface.exibirErro(this, "Erro ao Salvar", "Não foi possível salvar os arquivos: " + ex.getMessage());
        }
    }

    // junta as tres listas que podem ter sido alteradas, salva tudo e manda para diretorio
    private void salvarSistema() throws IOException {
        DadosSistemaDTO dados = new DadosSistemaDTO(
            repositorioCatalogo.listarTodas(),
            gerenciadorUsuarios.listarTodasContas(),
            servicoEngajamento.listarTodasAvaliacoes()
        );
        persistenciaService.salvarDados(dados, diretorioDados);
    }

    // desligamento limpo da aplicacao
    // evita que continuem rodando em segundo plano
    private void encerrarAplicacao() {
        if (motorReproducao.getEstadoAtual() != EstadoPlayer.PARADO) {
            motorReproducao.parar();
        }
        try {
            salvarSistema();
        } catch (IOException ex) {
            AlertasInterface.exibirErro(this, "Erro ao Salvar", "Falha ao gravar dados no encerramento: " + ex.getMessage());
        }
        dispose();
        System.exit(0);
    }

    @Override
    public void dispose() { // para o teste funcionar, ja que ele chama dispose() para fechar
        if (painelAbertura != null) {
            painelAbertura.pararAnimacao();
        }
        if (painelCatalogo != null) {
            painelCatalogo.pararTemporizadores();
        }
        super.dispose();
    }
}
