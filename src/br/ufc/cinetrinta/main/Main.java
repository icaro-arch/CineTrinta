// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.main;

import java.io.IOException;
import java.util.List;
import javax.swing.SwingUtilities;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.engajamento.GeradorRelatorios;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.persistencia.DadosSistemaDTO;
import br.ufc.cinetrinta.persistencia.PersistenciaArquivoTexto;
import br.ufc.cinetrinta.persistencia.PersistenciaService;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.ui.TelaPrincipalController;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.PerfilAdulto;
import br.ufc.cinetrinta.usuarios.PerfilInfantil;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Ponto de entrada principal da aplicação CineTrinta.
 * Carrega dados via PersistenciaService (RF04), semeia apenas contas padrão se vazio e inicia a UI (RF05).
 */
public class Main {

    private static final String DIRETORIO_DADOS = "dados";

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        PersistenciaService persistencia = new PersistenciaArquivoTexto();
        RepositorioCatalogo repositorio = new RepositorioCatalogo();
        GerenciadorUsuarios usuarios = new GerenciadorUsuarios();
        ServicoAvaliacaoEFavoritos engajamento = new ServicoAvaliacaoEFavoritos();
        GeradorRelatorios relatorios = new GeradorRelatorios();
        MotorReproducao motor = new MotorReproducao();

        DadosSistemaDTO dados;
        String erroCarga = null;
        try {
            dados = persistencia.carregarDados(DIRETORIO_DADOS);
        } catch (IOException ex) {
            dados = new DadosSistemaDTO();
            erroCarga = ex.getMessage();
        }

        for (Midia m : dados.getCatalogo()) {
            if (m != null) {
                repositorio.cadastrarMidia(m);
            }
        }
        for (ContaAssinante c : dados.getContas()) {
            usuarios.cadastrarConta(c);
        }
        engajamento.carregarAvaliacoes(dados.getAvaliacoes());

        if (usuarios.listarTodasContas().isEmpty()) {
            popularContasIniciais(usuarios);
        }

        final String erroFinal = erroCarga;
        SwingUtilities.invokeLater(() -> {
            TelaPrincipalController janelaPrincipal = new TelaPrincipalController(
                repositorio,
                usuarios,
                engajamento,
                relatorios,
                persistencia,
                DIRETORIO_DADOS,
                motor
            );
            janelaPrincipal.setVisible(true);
            if (erroFinal != null) {
                AlertasInterface.exibirErro(janelaPrincipal, "Aviso na Carga Inicial (RF04)",
                    "Não foi possível ler os arquivos salvos. Iniciando com estado padrão.\n" + erroFinal);
            }
        });
    }

    /**
     * Popula títulos de demonstração com trocadilhos de "Trinta" sob demanda no Painel Admin.
     *
     * @return quantidade de novos títulos adicionados
     */
    public static int popularCatalogoDemonstracao(RepositorioCatalogo repositorio) {
        if (repositorio == null) {
            return 0;
        }
        Serie breakingTrinta = new Serie(
            "TRINTA-S1", "Breaking Trinta",
            "Um professor de POO descobre que precisa entregar trinta trabalhos finais em uma única semana.",
            Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2025, "", "", "Vince Trintigan"
        );
        Temporada btT1 = new Temporada(1);
        btT1.adicionarEpisodio(new Episodio(1, "Trinta Linhas de Código", "O primeiro commit antes da meia-noite.", 45, ""));
        btT1.adicionarEpisodio(new Episodio(2, "Eu Sou o Trinta", "A defesa do projeto começa sem bugs.", 48, ""));
        Temporada btT2 = new Temporada(2);
        btT2.adicionarEpisodio(new Episodio(1, "Trinta Por Cento", "A regra RN03 entra em ação na última hora.", 50, ""));
        breakingTrinta.adicionarTemporada(btT1);
        breakingTrinta.adicionarTemporada(btT2);

        Serie strangerTrinta = new Serie(
            "TRINTA-S2", "Stranger Trinta",
            "Jovens descobrem um laboratório secreto onde todos os relógios param exatamente aos trinta minutos.",
            Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.DOZE_ANOS, 2026, "", "", "Irmãos Trinter"
        );
        Temporada stT1 = new Temporada(1);
        stT1.adicionarEpisodio(new Episodio(1, "O Portal dos Trinta", "Sinais estranhos surgem no bloco da computação.", 42, ""));
        stT1.adicionarEpisodio(new Episodio(2, "Mundo Trinvertido", "A equipe encontra a sala oculta no subsolo.", 44, ""));
        strangerTrinta.adicionarTemporada(stT1);

        List<Midia> midiasDemonstracao = List.of(
            new Filme(
                "TRINTA-F1", "O Poderoso Trintão",
                "Uma oferta que você não pode recusar: o patriarca da família Trinta comanda o império do cinema.",
                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024, "", "", "Francis Trintolla", 135
            ),
            new Filme(
                "TRINTA-F2", "Clube do Trinta",
                "A primeira regra do Clube do Trinta é nunca falar sobre códigos sem orientação a objetos.",
                Genero.ACAO, ClassificacaoIndicativa.DEZOITO_ANOS, 2025, "", "", "David Trintcher", 122
            ),
            new Filme(
                "TRINTA-F3", "De Volta para os Trinta",
                "Um estudante aciona um DeLorean em Java e volta trinta anos no tempo para corrigir seu diagrama UML.",
                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.LIVRE, 2025, "", "", "Robert Zetrinta", 116
            ),
            new Filme(
                "TRINTA-F4", "O Senhor dos Trintas",
                "Uma sociedade improváveis de heróis parte em jornada épica para destruir o Bug Supremo no Monte Trinta.",
                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024, "", "", "Peter Trintson", 148
            ),
            new Filme(
                "TRINTA-F5", "Trintanic",
                "Um romance inesquecível a bordo do maior transatlântico já compilado em trinta classes.",
                Genero.DRAMA, ClassificacaoIndicativa.DOZE_ANOS, 2023, "", "", "James Trinteron", 130
            ),
            new Filme(
                "TRINTA-F6", "Divertida Trinta",
                "Dentro da mente de um calouro, cinco emoções disputam o controle a trinta segundos do prazo final.",
                Genero.ANIMACAO, ClassificacaoIndicativa.LIVRE, 2026, "", "", "Pete Trintner", 95
            ),
            breakingTrinta,
            strangerTrinta,
            new Documentario(
                "TRINTA-D1", "Planeta Trinta",
                "Uma expedição por ecossistemas fascinantes filmada inteiramente a trinta quadros por segundo.",
                Genero.DOCUMENTARIO, ClassificacaoIndicativa.LIVRE, 2025, "", "", "Natureza em 30 FPS", 78
            )
        );

        int adicionados = 0;
        for (Midia midia : midiasDemonstracao) {
            if (repositorio.buscarPorId(midia.getId()) == null) {
                repositorio.cadastrarMidia(midia);
                adicionados++;
            }
        }
        return adicionados;
    }

    private static void popularContasIniciais(GerenciadorUsuarios usuarios) {
        ContaAssinante contaPremium = new ContaAssinante("icaro@cinetrinta.com", "123456", "Paulo Ícaro", TipoPlano.PREMIUM);
        try {
            contaPremium.adicionarPerfil(new PerfilAdulto("Ícaro"));
            contaPremium.adicionarPerfil(new PerfilInfantil("Kids"));
            contaPremium.adicionarPerfil(new PerfilAdulto("Convidado"));
        } catch (LimitePerfisExcedidoException ignorado) {
        }
        usuarios.cadastrarConta(contaPremium);

        ContaAssinante contaBasica = new ContaAssinante("demo@cinetrinta.com", "123456", "Conta Básica Demo", TipoPlano.BASICO);
        try {
            contaBasica.adicionarPerfil(new PerfilAdulto("Assinante"));
        } catch (LimitePerfisExcedidoException ignorado) {
        }
        usuarios.cadastrarConta(contaBasica);
    }
}
