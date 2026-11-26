// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.PerfilAdulto;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Tela 1: Autenticação e Cadastro de Assinantes com escolha de TipoPlano (RF02).
 */
public class PainelAutenticacao extends JPanel {

    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final Consumer<ContaAssinante> aoAutenticar;

    private final CardLayout cartoesFormulario = new CardLayout();
    private final JPanel conteinerFormulario = new JPanel(cartoesFormulario);

    private final JTextField campoEmailEntrada = prepararCampo(new JTextField(20));
    private final JPasswordField campoSenhaEntrada = prepararCampo(new JPasswordField(20));
    private final JLabel retornoEntrada = new JLabel(" ");

    private final JTextField campoNomeCadastro = prepararCampo(new JTextField(20));
    private final JTextField campoEmailCadastro = prepararCampo(new JTextField(20));
    private final JPasswordField campoSenhaCadastro = prepararCampo(new JPasswordField(20));
    private final JLabel retornoCadastro = new JLabel(" ");
    private TipoPlano planoSelecionado = TipoPlano.PADRAO;

    private final BotaoEstilizado abaEntrarBotao;
    private final BotaoEstilizado abaCadastrarBotao;

    public PainelAutenticacao(GerenciadorUsuarios gerenciadorUsuarios, Consumer<ContaAssinante> aoAutenticar, Runnable aoAbrirAdmin) {
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.aoAutenticar = aoAutenticar;

        setLayout(new BorderLayout());
        setBackground(TemaCineTrinta.FUNDO_ESCURO);

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setOpaque(false);
        barraSuperior.setBorder(new EmptyBorder(16, 48, 16, 48));
        JLabel marca = new JLabel("CINETRINTA");
        marca.setFont(TemaCineTrinta.FONTE_MARCA_30);
        marca.setForeground(TemaCineTrinta.VERMELHO_MARCA);
        barraSuperior.add(marca, BorderLayout.WEST);

        if (aoAbrirAdmin != null) {
            BotaoEstilizado botaoAdmin = new BotaoEstilizado("Modo Administrador", new Color(40, 42, 54), TemaCineTrinta.TEXTO_BRANCO, BotaoEstilizado.TipoIcone.NENHUM);
            botaoAdmin.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
            botaoAdmin.addActionListener(evento -> aoAbrirAdmin.run());
            JPanel cantoDireito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            cantoDireito.setOpaque(false);
            cantoDireito.add(botaoAdmin);
            barraSuperior.add(cantoDireito, BorderLayout.EAST);
        }
        add(barraSuperior, BorderLayout.NORTH);

        JPanel cartao = new JPanel(new BorderLayout(0, 14));
        cartao.setBackground(new Color(20, 20, 26, 238));
        cartao.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(62, 64, 78), 1),
            new EmptyBorder(22, 30, 22, 30)
        ));
        cartao.setPreferredSize(new Dimension(480, 526));
        cartao.setMinimumSize(new Dimension(440, 510));

        JPanel linhaAbas = new JPanel(new GridLayout(1, 2, 10, 0));
        linhaAbas.setOpaque(false);
        abaEntrarBotao = new BotaoEstilizado("Entrar", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        abaCadastrarBotao = new BotaoEstilizado("Criar Conta", new Color(40, 42, 52), TemaCineTrinta.TEXTO_CINZA, BotaoEstilizado.TipoIcone.NENHUM);
        abaEntrarBotao.addActionListener(evento -> alternarModo(true));
        abaCadastrarBotao.addActionListener(evento -> alternarModo(false));
        linhaAbas.add(abaEntrarBotao);
        linhaAbas.add(abaCadastrarBotao);

        conteinerFormulario.setOpaque(false);
        conteinerFormulario.add(construirFormularioEntrada(), "ENTRAR");
        conteinerFormulario.add(construirFormularioCadastro(), "CADASTRAR");

        cartao.add(linhaAbas, BorderLayout.NORTH);
        cartao.add(conteinerFormulario, BorderLayout.CENTER);

        JPanel centralizador = new JPanel(new GridBagLayout());
        centralizador.setOpaque(false);
        centralizador.add(cartao);
        add(centralizador, BorderLayout.CENTER);

        alternarModo(true);
    }

    private void alternarModo(boolean modoEntrada) {
        retornoEntrada.setText(" ");
        retornoCadastro.setText(" ");
        abaEntrarBotao.definirCorFundoBase(modoEntrada ? TemaCineTrinta.VERMELHO_MARCA : new Color(40, 42, 52));
        abaEntrarBotao.setForeground(modoEntrada ? Color.WHITE : TemaCineTrinta.TEXTO_CINZA);
        abaCadastrarBotao.definirCorFundoBase(modoEntrada ? new Color(40, 42, 52) : TemaCineTrinta.VERMELHO_MARCA);
        abaCadastrarBotao.setForeground(modoEntrada ? TemaCineTrinta.TEXTO_CINZA : Color.WHITE);
        cartoesFormulario.show(conteinerFormulario, modoEntrada ? "ENTRAR" : "CADASTRAR");
    }

    private JPanel construirFormularioEntrada() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setOpaque(false);

        JLabel titulo = new JLabel("Acesse sua conta CineTrinta");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("Entre com seu e-mail e senha de assinante.");
        subtitulo.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        subtitulo.setForeground(TemaCineTrinta.TEXTO_CINZA);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        retornoEntrada.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        retornoEntrada.setForeground(TemaCineTrinta.VERMELHO_BRILHO);
        retornoEntrada.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoEstilizado botaoEntrar = new BotaoEstilizado("Entrar na Plataforma", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.REPRODUZIR);
        botaoEntrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        botaoEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botaoEntrar.addActionListener(evento -> processarEntrada());
        campoEmailEntrada.addActionListener(evento -> campoSenhaEntrada.requestFocusInWindow());
        campoSenhaEntrada.addActionListener(evento -> processarEntrada());

        JPanel caixaDemonstracao = new JPanel();
        caixaDemonstracao.setLayout(new BoxLayout(caixaDemonstracao, BoxLayout.Y_AXIS));
        caixaDemonstracao.setBackground(new Color(28, 30, 38));
        caixaDemonstracao.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 54, 66), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        caixaDemonstracao.setAlignmentX(Component.LEFT_ALIGNMENT);
        caixaDemonstracao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JLabel tituloDemonstracao = new JLabel("Acesso rápido de demonstração (clique para preencher):");
        tituloDemonstracao.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        tituloDemonstracao.setForeground(TemaCineTrinta.VERDE_DESTAQUE);

        JLabel preencherPremium = criarAtalhoDemonstracao("• Premium (5 perfis): icaro@cinetrinta.com / 123456",
            TemaCineTrinta.TEXTO_BRANCO, "icaro@cinetrinta.com", "123456");
        JLabel preencherBasico = criarAtalhoDemonstracao("• Básico (1 perfil - RN01): demo@cinetrinta.com / 123456",
            TemaCineTrinta.TEXTO_CINZA, "demo@cinetrinta.com", "123456");

        caixaDemonstracao.add(tituloDemonstracao);
        caixaDemonstracao.add(Box.createVerticalStrut(5));
        caixaDemonstracao.add(preencherPremium);
        caixaDemonstracao.add(Box.createVerticalStrut(4));
        caixaDemonstracao.add(preencherBasico);

        painel.add(titulo);
        painel.add(Box.createVerticalStrut(4));
        painel.add(subtitulo);
        painel.add(Box.createVerticalStrut(20));
        painel.add(criarRotuloCampo("E-mail"));
        painel.add(Box.createVerticalStrut(6));
        painel.add(campoEmailEntrada);
        painel.add(Box.createVerticalStrut(14));
        painel.add(criarRotuloCampo("Senha"));
        painel.add(Box.createVerticalStrut(6));
        painel.add(campoSenhaEntrada);
        painel.add(Box.createVerticalStrut(12));
        painel.add(retornoEntrada);
        painel.add(Box.createVerticalStrut(10));
        painel.add(botaoEntrar);
        painel.add(Box.createVerticalStrut(20));
        painel.add(caixaDemonstracao);
        return painel;
    }

    private JLabel criarAtalhoDemonstracao(String texto, Color cor, String email, String senha) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        rotulo.setForeground(cor);
        rotulo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rotulo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                campoEmailEntrada.setText(email);
                campoSenhaEntrada.setText(senha);
                retornoEntrada.setText(" ");
            }
        });
        return rotulo;
    }

    private JPanel construirFormularioCadastro() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setOpaque(false);

        JLabel titulo = new JLabel("Nova assinatura CineTrinta");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 19));
        titulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel painelPlanos = new JPanel(new GridLayout(3, 1, 0, 4));
        painelPlanos.setOpaque(false);
        painelPlanos.setAlignmentX(Component.LEFT_ALIGNMENT);
        painelPlanos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));

        ButtonGroup grupo = new ButtonGroup();
        for (TipoPlano plano : TipoPlano.values()) {
            String descricao = String.format(
                Locale.US,
                "%s  •  até %d %s  •  R$ %.2f/mês",
                plano.getNome(),
                plano.getLimiteMaximoPerfis(),
                plano.getLimiteMaximoPerfis() == 1 ? "perfil" : "perfis",
                plano.getValorMensalidade()
            );
            JRadioButton botaoOpcao = new JRadioButton(descricao, plano == planoSelecionado);
            botaoOpcao.setOpaque(true);
            botaoOpcao.setBackground(new Color(28, 30, 38));
            TemaCineTrinta.estilizarBotaoOpcao(botaoOpcao);
            botaoOpcao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(48, 50, 62), 1),
                new EmptyBorder(4, 10, 4, 10)
            ));
            botaoOpcao.setBorderPainted(true);
            botaoOpcao.addActionListener(evento -> planoSelecionado = plano);
            grupo.add(botaoOpcao);
            painelPlanos.add(botaoOpcao);
        }

        retornoCadastro.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        retornoCadastro.setForeground(TemaCineTrinta.VERMELHO_BRILHO);
        retornoCadastro.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoEstilizado botaoCriar = new BotaoEstilizado("Cadastrar e Continuar", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
        botaoCriar.setAlignmentX(Component.LEFT_ALIGNMENT);
        botaoCriar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botaoCriar.addActionListener(evento -> processarCadastro());

        campoNomeCadastro.addActionListener(evento -> campoEmailCadastro.requestFocusInWindow());
        campoEmailCadastro.addActionListener(evento -> campoSenhaCadastro.requestFocusInWindow());
        campoSenhaCadastro.addActionListener(evento -> processarCadastro());

        painel.add(titulo);
        painel.add(Box.createVerticalStrut(8));
        painel.add(criarRotuloCampo("Nome do Titular"));
        painel.add(Box.createVerticalStrut(3));
        painel.add(campoNomeCadastro);
        painel.add(Box.createVerticalStrut(6));
        painel.add(criarRotuloCampo("E-mail"));
        painel.add(Box.createVerticalStrut(3));
        painel.add(campoEmailCadastro);
        painel.add(Box.createVerticalStrut(6));
        painel.add(criarRotuloCampo("Senha"));
        painel.add(Box.createVerticalStrut(3));
        painel.add(campoSenhaCadastro);
        painel.add(Box.createVerticalStrut(8));
        painel.add(criarRotuloCampo("Plano de Assinatura (RN01)"));
        painel.add(Box.createVerticalStrut(4));
        painel.add(painelPlanos);
        painel.add(Box.createVerticalStrut(6));
        painel.add(retornoCadastro);
        painel.add(Box.createVerticalStrut(6));
        painel.add(botaoCriar);
        return painel;
    }

    private void processarEntrada() {
        String email = campoEmailEntrada.getText().trim();
        String senha = new String(campoSenhaEntrada.getPassword());
        if (email.isEmpty() || senha.isEmpty()) {
            retornoEntrada.setText("Preencha e-mail e senha para entrar.");
            return;
        }
        ContaAssinante conta = gerenciadorUsuarios.autenticar(email, senha);
        if (conta == null) {
            retornoEntrada.setText("Credenciais inválidas. Verifique seu e-mail e senha.");
            return;
        }
        retornoEntrada.setText(" ");
        if (aoAutenticar != null) {
            aoAutenticar.accept(conta);
        }
    }

    private void processarCadastro() {
        String nome = campoNomeCadastro.getText().trim();
        String email = campoEmailCadastro.getText().trim();
        String senha = new String(campoSenhaCadastro.getPassword());
        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            retornoCadastro.setText("Informe nome, e-mail e senha para cadastrar.");
            return;
        }
        if (!email.contains("@")) {
            retornoCadastro.setText("Informe um endereço de e-mail válido.");
            return;
        }
        ContaAssinante nova = new ContaAssinante(email, senha, nome, planoSelecionado);
        if (!gerenciadorUsuarios.cadastrarConta(nova)) {
            retornoCadastro.setText("Já existe uma conta cadastrada com este e-mail.");
            return;
        }
        try {
            nova.adicionarPerfil(new PerfilAdulto(nome.split("\\s+")[0]));
        } catch (LimitePerfisExcedidoException ignorado) {
        }
        retornoCadastro.setText(" ");
        campoNomeCadastro.setText("");
        campoEmailCadastro.setText("");
        campoSenhaCadastro.setText("");
        if (aoAutenticar != null) {
            aoAutenticar.accept(nova);
        }
    }

    public void limparCampos() {
        campoSenhaEntrada.setText("");
        retornoEntrada.setText(" ");
        retornoCadastro.setText(" ");
    }

    private static JLabel criarRotuloCampo(String texto) {
        JLabel rotulo = TemaCineTrinta.criarRotuloFormulario(texto);
        rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        return rotulo;
    }

    private static <T extends JTextField> T prepararCampo(T campo) {
        TemaCineTrinta.estilizarCampoTexto(campo);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(62, 64, 78), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        campo.setPreferredSize(new Dimension(320, 34));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        return campo;
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        TemaCineTrinta.pintarFundoRadial(graficos, getWidth(), getHeight());
    }
}
