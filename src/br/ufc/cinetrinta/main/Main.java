// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.main;

import java.io.IOException; // usada para gerenciar possiveis erros com arquivos
import javax.swing.SwingUtilities; // usada para abrir a interface grafica (bibliotetaca grafica do swing)
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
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

public class Main {

    private static final String DIRETORIO_DADOS = "dados"; // define o diretorio onde os dados serao salvos e carregados

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on"); // liga a suavizacao de fontes usando antialiasing
        System.setProperty("swing.aatext", "true"); // liga suavizacao de fontes no swing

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
            inicializarContasPadrao(usuarios);
        }

        final String erroFinal = erroCarga; // precisa ser final para ser usada na lambda
        SwingUtilities.invokeLater(() -> { // lambda que agenda a criacao da interface grafica na thread de eventos do
                                           // swing
            TelaPrincipalController janelaPrincipal = new TelaPrincipalController(
                    repositorio,
                    usuarios,
                    engajamento,
                    relatorios,
                    persistencia,
                    DIRETORIO_DADOS,
                    motor);
            janelaPrincipal.setVisible(true);
            if (erroFinal != null) {
                AlertasInterface.exibirErro(janelaPrincipal, "Aviso na Carga Inicial",
                        "Não foi possível ler os arquivos salvos. Iniciando com estado padrão.\n" + erroFinal);
            }
        });
    }

    private static void inicializarContasPadrao(GerenciadorUsuarios usuarios) {
        ContaAssinante contaPremium = new ContaAssinante("icaro@cinetrinta.com", "123456", "Paulo Ícaro",
                TipoPlano.PREMIUM);
        try {
            contaPremium.adicionarPerfil(new PerfilAdulto("Ícaro"));
            contaPremium.adicionarPerfil(new PerfilInfantil("Kids"));
            contaPremium.adicionarPerfil(new PerfilAdulto("Convidado"));
        } catch (LimitePerfisExcedidoException ignorado) {
        }
        usuarios.cadastrarConta(contaPremium);

        ContaAssinante contaBasica = new ContaAssinante("demo@cinetrinta.com", "123456", "Conta Básica Demo",
                TipoPlano.BASICO);
        try {
            contaBasica.adicionarPerfil(new PerfilAdulto("Assinante"));
        } catch (LimitePerfisExcedidoException ignorado) {
        }
        usuarios.cadastrarConta(contaBasica);
    }
}
