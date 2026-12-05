// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.GerenciadorLayoutQuebra;
import br.ufc.cinetrinta.ui.componentes.RenderizadorArteProcedural;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta.PainelRolavel;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.Perfil;
import br.ufc.cinetrinta.usuarios.PerfilAdulto;
import br.ufc.cinetrinta.usuarios.PerfilInfantil;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Tela 2: Seleção, Criação (RN01) e Remoção de Perfis da Conta Assinante.
 */
public class PainelSelecaoPerfil extends JPanel {

    private ContaAssinante contaAtiva;
    private boolean modoGerenciar = false;

    private final Consumer<Perfil> aoSelecionarPerfil;
    private final Runnable aoSair;
    private final Consumer<ContaAssinante> aoExcluirConta;
    private final Runnable aoSolicitarSalvamento;

    private final JLabel rotuloInfoConta = new JLabel();
    private final PainelRolavel linhaCartoes = new PainelRolavel();
    private final JScrollPane rolagemCartoes;
    private final BotaoEstilizado botaoGerenciar;

    public PainelSelecaoPerfil(Consumer<Perfil> aoSelecionarPerfil, Runnable aoSair, Runnable aoAbrirAdmin) {
        this(aoSelecionarPerfil, aoSair, aoAbrirAdmin, null, null);
    }

    public PainelSelecaoPerfil(
        Consumer<Perfil> aoSelecionarPerfil,
        Runnable aoSair,
        Runnable aoAbrirAdmin,
        Consumer<ContaAssinante> aoExcluirConta,
        Runnable aoSolicitarSalvamento
    ) {
        this.aoSelecionarPerfil = aoSelecionarPerfil;
        this.aoSair = aoSair;
        this.aoExcluirConta = aoExcluirConta;
        this.aoSolicitarSalvamento = aoSolicitarSalvamento;

        setLayout(new BorderLayout());
        setBackground(TemaCineTrinta.FUNDO_ESCURO);

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setOpaque(false);
        barraSuperior.setBorder(new EmptyBorder(20, 40, 10, 40));

        JLabel marca = new JLabel("CINETRINTA");
        marca.setFont(TemaCineTrinta.FONTE_MARCA_30);
        marca.setForeground(TemaCineTrinta.VERMELHO_MARCA);

        JPanel cantoDireito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cantoDireito.setOpaque(false);

        BotaoEstilizado botaoConta = new BotaoEstilizado("Minha Conta", new Color(46, 48, 58), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoConta.addActionListener(evento -> abrirDialogoGerenciarConta());

        botaoGerenciar = new BotaoEstilizado("Gerenciar Perfis", new Color(46, 48, 58), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoGerenciar.addActionListener(evento -> {
            modoGerenciar = !modoGerenciar;
            botaoGerenciar.setText(modoGerenciar ? "Concluir" : "Gerenciar Perfis");
            botaoGerenciar.definirCorFundoBase(modoGerenciar ? TemaCineTrinta.VERDE_DESTAQUE.darker() : new Color(46, 48, 58));
            reconstruirCartoes();
        });

        BotaoEstilizado botaoSair = new BotaoEstilizado("Trocar Conta", new Color(36, 36, 44), TemaCineTrinta.TEXTO_CINZA, BotaoEstilizado.TipoIcone.NENHUM);
        botaoSair.addActionListener(evento -> {
            if (this.aoSair != null) {
                this.aoSair.run();
            }
        });

        cantoDireito.add(botaoConta);
        cantoDireito.add(botaoGerenciar);
        if (aoAbrirAdmin != null) {
            BotaoEstilizado botaoAdmin = new BotaoEstilizado("Modo Administrador", new Color(40, 42, 54), TemaCineTrinta.TEXTO_BRANCO, BotaoEstilizado.TipoIcone.NENHUM);
            botaoAdmin.addActionListener(evento -> aoAbrirAdmin.run());
            cantoDireito.add(botaoAdmin);
        }
        cantoDireito.add(botaoSair);

        barraSuperior.add(marca, BorderLayout.WEST);
        barraSuperior.add(cantoDireito, BorderLayout.EAST);
        add(barraSuperior, BorderLayout.NORTH);

        JPanel conteinerCentral = new JPanel(new BorderLayout(0, 22));
        conteinerCentral.setOpaque(false);
        conteinerCentral.setBorder(new EmptyBorder(18, 40, 24, 40));

        JPanel caixaCabecalho = new JPanel();
        caixaCabecalho.setLayout(new BoxLayout(caixaCabecalho, BoxLayout.Y_AXIS));
        caixaCabecalho.setOpaque(false);

        JLabel titulo = new JLabel("Quem está assistindo?");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 40));
        titulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Escolha um perfil para acessar seu catálogo personalizado");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitulo.setForeground(TemaCineTrinta.TEXTO_CINZA);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        rotuloInfoConta.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        rotuloInfoConta.setForeground(TemaCineTrinta.TEXTO_CINZA);
        rotuloInfoConta.setAlignmentX(Component.CENTER_ALIGNMENT);

        caixaCabecalho.add(Box.createVerticalStrut(10));
        caixaCabecalho.add(titulo);
        caixaCabecalho.add(Box.createVerticalStrut(8));
        caixaCabecalho.add(subtitulo);
        caixaCabecalho.add(Box.createVerticalStrut(6));
        caixaCabecalho.add(rotuloInfoConta);

        linhaCartoes.setLayout(new GerenciadorLayoutQuebra(FlowLayout.CENTER, 24, 18));
        linhaCartoes.setOpaque(false);

        rolagemCartoes = new JScrollPane(linhaCartoes);
        TemaCineTrinta.configurarRolagemVertical(rolagemCartoes, null, 20);
        rolagemCartoes.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        conteinerCentral.add(caixaCabecalho, BorderLayout.NORTH);
        conteinerCentral.add(rolagemCartoes, BorderLayout.CENTER);
        add(conteinerCentral, BorderLayout.CENTER);
    }

    public void definirConta(ContaAssinante conta) {
        this.contaAtiva = conta;
        this.modoGerenciar = false;
        botaoGerenciar.setText("Gerenciar Perfis");
        botaoGerenciar.definirCorFundoBase(new Color(46, 48, 58));
        reconstruirCartoes();
    }

    public void reconstruirCartoes() {
        linhaCartoes.removeAll();
        if (contaAtiva != null) {
            int qtd = contaAtiva.getPerfis().size();
            int max = contaAtiva.getPlano().getLimiteMaximoPerfis();
            rotuloInfoConta.setText(
                contaAtiva.getNomeTitular() + "  •  " + contaAtiva.getPlano().getNome()
                    + " (" + qtd + "/" + max + " perfis)"
            );
            for (Perfil perfil : contaAtiva.getPerfis()) {
                linhaCartoes.add(new CartaoPerfil(perfil));
            }
            linhaCartoes.add(new CartaoAdicionarPerfil());
        }
        linhaCartoes.revalidate();
        linhaCartoes.repaint();
    }

    private void abrirDialogoCriarPerfil() {
        if (contaAtiva == null) {
            return;
        }
        Window proprietario = SwingUtilities.getWindowAncestor(this);
        int limitePerfis = contaAtiva.getPlano().getLimiteMaximoPerfis();
        if (contaAtiva.getPerfis().size() >= limitePerfis) {
            AlertasInterface.exibirErro(
                proprietario,
                "Limite de Perfis Atingido",
                "Limite de perfis atingido para o " + contaAtiva.getPlano().getNome()
                    + " (máximo de " + limitePerfis + (limitePerfis == 1 ? " perfil)." : " perfis).")
            );
            return;
        }
        JDialog dialogo = new JDialog(proprietario, "Novo Perfil", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setSize(420, 290);
        dialogo.setLocationRelativeTo(this);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(new Color(22, 22, 28));
        raiz.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(74, 76, 90), 1),
            new EmptyBorder(22, 24, 20, 24)
        ));

        JLabel rotuloTitulo = new JLabel("Adicionar Perfil");
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);

        JLabel rotuloNome = TemaCineTrinta.criarRotuloFormulario("Nome do Perfil");
        JTextField campoNome = TemaCineTrinta.estilizarCampoTexto(new JTextField());
        campoNome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JRadioButton opcaoAdulto = new JRadioButton("Perfil Adulto (acesso irrestrito)", true);
        JRadioButton opcaoInfantil = new JRadioButton("Perfil Infantil / Kids (até 12 anos)", false);
        for (JRadioButton botaoOpcao : new JRadioButton[]{opcaoAdulto, opcaoInfantil}) {
            botaoOpcao.setOpaque(false);
            TemaCineTrinta.estilizarBotaoOpcao(botaoOpcao);
        }
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(opcaoAdulto);
        grupo.add(opcaoInfantil);

        formulario.add(rotuloNome);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoNome);
        formulario.add(Box.createVerticalStrut(12));
        formulario.add(opcaoAdulto);
        formulario.add(Box.createVerticalStrut(4));
        formulario.add(opcaoInfantil);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setOpaque(false);
        BotaoEstilizado botaoCancelar = new BotaoEstilizado("Cancelar", new Color(56, 58, 70), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoCancelar.addActionListener(evento -> dialogo.dispose());

        BotaoEstilizado botaoSalvar = new BotaoEstilizado("Criar Perfil", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.ADICIONAR);
        Runnable acaoEnviar = () -> {
            String nome = campoNome.getText().trim();
            if (nome.isEmpty()) {
                AlertasInterface.exibirErro(dialogo, "Nome inválido", "Informe um nome para o novo perfil.");
                return;
            }
            Perfil novo = opcaoInfantil.isSelected() ? new PerfilInfantil(nome) : new PerfilAdulto(nome);
            try {
                contaAtiva.adicionarPerfil(novo);
                dialogo.dispose();
                reconstruirCartoes();
                notificarSalvamento();
            } catch (LimitePerfisExcedidoException ex) {
                dialogo.dispose();
                AlertasInterface.exibirErro(proprietario, "Limite de Perfis Atingido", ex.getMessage());
            } catch (IllegalArgumentException ex) {
                AlertasInterface.exibirErro(dialogo, "Perfil Duplicado", ex.getMessage());
            }
        };
        botaoSalvar.addActionListener(evento -> acaoEnviar.run());
        campoNome.addActionListener(evento -> acaoEnviar.run());

        acoes.add(botaoCancelar);
        acoes.add(botaoSalvar);

        raiz.add(rotuloTitulo, BorderLayout.NORTH);
        raiz.add(formulario, BorderLayout.CENTER);
        raiz.add(acoes, BorderLayout.SOUTH);
        raiz.registerKeyboardAction(
            evento -> dialogo.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialogo.setContentPane(raiz);
        dialogo.setVisible(true);
    }

    private void abrirDialogoGerenciarConta() {
        if (contaAtiva == null) {
            return;
        }
        Window proprietario = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(proprietario, "Minha Conta", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setSize(490, 560);
        dialogo.setLocationRelativeTo(this);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(new Color(22, 22, 28));
        raiz.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(74, 76, 90), 1),
            new EmptyBorder(20, 24, 20, 24)
        ));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        JLabel rotuloTitulo = new JLabel("Minha Conta");
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        cabecalho.add(rotuloTitulo, BorderLayout.WEST);
        cabecalho.add(TemaCineTrinta.criarPainelBotaoFechar(dialogo::dispose), BorderLayout.EAST);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);

        JLabel rotuloEmailLabel = TemaCineTrinta.criarRotuloFormulario("E-mail da Conta");
        JLabel rotuloEmailValor = new JLabel(contaAtiva.getEmail());
        rotuloEmailValor.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        rotuloEmailValor.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloEmailValor.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloNome = TemaCineTrinta.criarRotuloFormulario("Nome do Titular");
        JTextField campoNome = TemaCineTrinta.estilizarCampoTexto(new JTextField(contaAtiva.getNomeTitular()));
        campoNome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        campoNome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloNovaSenha = TemaCineTrinta.criarRotuloFormulario("Nova Senha (deixe em branco para manter)");
        JPasswordField campoNovaSenha = TemaCineTrinta.estilizarCampoTexto(new JPasswordField());
        campoNovaSenha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        campoNovaSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloConfirmarSenha = TemaCineTrinta.criarRotuloFormulario("Confirmar Nova Senha");
        JPasswordField campoConfirmarSenha = TemaCineTrinta.estilizarCampoTexto(new JPasswordField());
        campoConfirmarSenha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        campoConfirmarSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rotuloPlano = TemaCineTrinta.criarRotuloFormulario("Plano de Assinatura");
        JPanel caixaPlanos = new JPanel();
        caixaPlanos.setLayout(new BoxLayout(caixaPlanos, BoxLayout.Y_AXIS));
        caixaPlanos.setOpaque(false);
        caixaPlanos.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup grupoPlanos = new ButtonGroup();
        JRadioButton[] opcoesPlanos = new JRadioButton[TipoPlano.values().length];
        TipoPlano[] tiposPlano = TipoPlano.values();
        for (int i = 0; i < tiposPlano.length; i++) {
            TipoPlano plano = tiposPlano[i];
            String textoPlano = String.format(
                "%s - até %d %s (R$ %.2f/mês)",
                plano.getNome(),
                plano.getLimiteMaximoPerfis(),
                plano.getLimiteMaximoPerfis() == 1 ? "perfil" : "perfis",
                plano.getValorMensalidade()
            );
            JRadioButton opcao = new JRadioButton(textoPlano, plano == contaAtiva.getPlano());
            opcao.setOpaque(false);
            opcao.setAlignmentX(Component.LEFT_ALIGNMENT);
            TemaCineTrinta.estilizarBotaoOpcao(opcao);
            grupoPlanos.add(opcao);
            caixaPlanos.add(opcao);
            caixaPlanos.add(Box.createVerticalStrut(4));
            opcoesPlanos[i] = opcao;
        }

        formulario.add(rotuloEmailLabel);
        formulario.add(Box.createVerticalStrut(4));
        formulario.add(rotuloEmailValor);
        formulario.add(Box.createVerticalStrut(12));
        formulario.add(rotuloNome);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoNome);
        formulario.add(Box.createVerticalStrut(12));
        formulario.add(rotuloNovaSenha);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoNovaSenha);
        formulario.add(Box.createVerticalStrut(12));
        formulario.add(rotuloConfirmarSenha);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoConfirmarSenha);
        formulario.add(Box.createVerticalStrut(14));
        formulario.add(rotuloPlano);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(caixaPlanos);

        JPanel rodape = new JPanel(new BorderLayout(10, 0));
        rodape.setOpaque(false);

        BotaoEstilizado botaoExcluir = new BotaoEstilizado("Excluir Conta", new Color(115, 28, 34), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoExcluir.addActionListener(evento -> {
            if (AlertasInterface.confirmarAcao(
                dialogo,
                "Excluir Conta",
                "Tem certeza que deseja excluir a conta \"" + contaAtiva.getEmail() + "\" e todos os seus perfis?"
            )) {
                ContaAssinante contaExcluida = contaAtiva;
                this.contaAtiva = null;
                this.modoGerenciar = false;
                dialogo.dispose();
                if (aoExcluirConta != null) {
                    aoExcluirConta.accept(contaExcluida);
                }
            }
        });

        JPanel acoesDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoesDireita.setOpaque(false);
        BotaoEstilizado botaoCancelar = new BotaoEstilizado("Cancelar", new Color(56, 58, 70), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoCancelar.addActionListener(evento -> dialogo.dispose());

        BotaoEstilizado botaoSalvar = new BotaoEstilizado("Salvar Alterações", TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.CONFIRMADO);
        botaoSalvar.addActionListener(evento -> {
            String novoNome = campoNome.getText().trim();
            if (novoNome.isEmpty()) {
                AlertasInterface.exibirErro(dialogo, "Nome inválido", "O nome do titular não pode ficar vazio.");
                return;
            }
            String novaSenha = new String(campoNovaSenha.getPassword());
            String confirmacao = new String(campoConfirmarSenha.getPassword());
            if (!novaSenha.isEmpty() || !confirmacao.isEmpty()) {
                if (novaSenha.isBlank()) {
                    AlertasInterface.exibirErro(dialogo, "Senha inválida", "Informe uma nova senha válida.");
                    return;
                }
                if (!novaSenha.equals(confirmacao)) {
                    AlertasInterface.exibirErro(dialogo, "Senhas diferentes", "A confirmação não confere com a nova senha.");
                    return;
                }
            }

            TipoPlano planoEscolhido = contaAtiva.getPlano();
            for (int i = 0; i < tiposPlano.length; i++) {
                if (opcoesPlanos[i].isSelected()) {
                    planoEscolhido = tiposPlano[i];
                    break;
                }
            }
            if (planoEscolhido != contaAtiva.getPlano()) {
                try {
                    contaAtiva.setPlano(planoEscolhido);
                } catch (IllegalStateException ex) {
                    AlertasInterface.exibirErro(dialogo, "Alteração de Plano Bloqueada", ex.getMessage());
                    return;
                }
            }

            contaAtiva.setNomeTitular(novoNome);
            if (!novaSenha.isEmpty()) {
                contaAtiva.setSenha(novaSenha);
            }
            dialogo.dispose();
            reconstruirCartoes();
            notificarSalvamento();
            AlertasInterface.exibirInformacao(proprietario, "Conta Atualizada", "Os dados e o plano da conta foram salvos.");
        });

        acoesDireita.add(botaoCancelar);
        acoesDireita.add(botaoSalvar);
        rodape.add(botaoExcluir, BorderLayout.WEST);
        rodape.add(acoesDireita, BorderLayout.EAST);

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

    private void notificarSalvamento() {
        if (aoSolicitarSalvamento != null) {
            aoSolicitarSalvamento.run();
        }
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        TemaCineTrinta.pintarFundoRadial(graficos, getWidth(), getHeight());
    }

    private final class CartaoPerfil extends JPanel {
        private final Perfil perfil;
        private float progressoHover = 0.0f;
        private float alvoProgresso = 0.0f;
        private final Timer temporizadorAnimacao;

        CartaoPerfil(Perfil perfil) {
            this.perfil = perfil;
            setPreferredSize(new Dimension(172, 224));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            temporizadorAnimacao = new Timer(16, evento -> {
                float diferenca = alvoProgresso - progressoHover;
                if (Math.abs(diferenca) < 0.01f) {
                    progressoHover = alvoProgresso;
                    ((Timer) evento.getSource()).stop();
                } else {
                    progressoHover += diferenca * 0.22f;
                }
                repaint();
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    alvoProgresso = 1.0f;
                    if (!temporizadorAnimacao.isRunning()) temporizadorAnimacao.start();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    alvoProgresso = 0.0f;
                    if (!temporizadorAnimacao.isRunning()) temporizadorAnimacao.start();
                }

                @Override
                public void mouseClicked(MouseEvent evento) {
                    if (modoGerenciar) {
                        Window proprietario = SwingUtilities.getWindowAncestor(PainelSelecaoPerfil.this);
                        if (AlertasInterface.confirmarAcao(proprietario, "Remover Perfil", "Deseja remover o perfil \"" + perfil.getNome() + "\"?")) {
                            contaAtiva.removerPerfil(perfil.getNome());
                            reconstruirCartoes();
                            notificarSalvamento();
                        }
                    } else if (aoSelecionarPerfil != null) {
                        aoSelecionarPerfil.accept(perfil);
                    }
                }
            });
        }

        @Override
        public void removeNotify() {
            temporizadorAnimacao.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int espaco = Math.round(12 - 8 * progressoHover);
            int tamanho = getWidth() - (espaco * 2);
            int deslocamentoY = Math.round(6 - 6 * progressoHover);

            if (progressoHover > 0.01f) {
                for (int s = 3; s >= 1; s--) {
                    int alfa = Math.round(28 * progressoHover * (4 - s) / 3f);
                    g2.setColor(new Color(0, 0, 0, alfa));
                    g2.fillRoundRect(espaco - s * 2, deslocamentoY - s, tamanho + s * 4, tamanho + s * 4, 20, 20);
                }
            }

            RenderizadorArteProcedural.pintarAvatarPerfil(g2, perfil, espaco, deslocamentoY, tamanho, tamanho, 18);

            if (perfil.isInfantil()) {
                g2.setColor(TemaCineTrinta.CIANO_INFANTIL);
                g2.fillRoundRect(espaco + tamanho - 52, deslocamentoY + 10, 44, 20, 8, 8);
                g2.setColor(Color.BLACK);
                g2.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
                g2.drawString("KIDS", espaco + tamanho - 44, deslocamentoY + 24);
            }

            if (modoGerenciar) {
                g2.setColor(new Color(16, 16, 20, 165));
                g2.fillRoundRect(espaco, deslocamentoY, tamanho, tamanho, 18, 18);
                g2.setColor(TemaCineTrinta.VERMELHO_MARCA);
                g2.fillOval(espaco + tamanho / 2 - 20, deslocamentoY + tamanho / 2 - 20, 40, 40);
                g2.setColor(Color.WHITE);
                g2.setStroke(TemaCineTrinta.TRACO_2_ARREDONDADO);
                int cx = espaco + tamanho / 2;
                int cy = deslocamentoY + tamanho / 2;
                g2.drawLine(cx - 7, cy - 7, cx + 7, cy + 7);
                g2.drawLine(cx + 7, cy - 7, cx - 7, cy + 7);
            }

            if (progressoHover > 0.01f) {
                g2.setColor(new Color(255, 255, 255, Math.round(230 * progressoHover)));
                g2.setStroke(TemaCineTrinta.TRACO_2_5);
                g2.drawRoundRect(espaco, deslocamentoY, tamanho, tamanho, 18, 18);
            }

            g2.setFont(progressoHover > 0.5f ? TemaCineTrinta.FONTE_PERFIL_NEGRITO : TemaCineTrinta.FONTE_PERFIL_NORMAL);
            g2.setColor(TemaCineTrinta.misturarCores(TemaCineTrinta.TEXTO_CINZA, TemaCineTrinta.TEXTO_BRANCO, progressoHover));
            FontMetrics metrica = g2.getFontMetrics();
            String rotulo = modoGerenciar ? "Remover " + perfil.getNome() : perfil.getNome();
            String recortado = TemaCineTrinta.truncarTexto(rotulo, metrica, getWidth() - 8);
            int tx = (getWidth() - metrica.stringWidth(recortado)) / 2;
            int ty = deslocamentoY + tamanho + 28;
            g2.drawString(recortado, tx, ty);

            g2.dispose();
        }
    }

    private final class CartaoAdicionarPerfil extends JPanel {
        private boolean sobreposto = false;

        CartaoAdicionarPerfil() {
            setPreferredSize(new Dimension(172, 224));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evento) {
                    sobreposto = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    sobreposto = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent evento) {
                    abrirDialogoCriarPerfil();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g2 = (Graphics2D) graficos.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int espaco = 12;
            int tamanho = getWidth() - espaco * 2;
            int deslocamentoY = 6;
            boolean cotaCheia = contaAtiva != null
                && contaAtiva.getPerfis().size() >= contaAtiva.getPlano().getLimiteMaximoPerfis();

            g2.setColor(sobreposto ? new Color(46, 48, 60) : new Color(28, 29, 36));
            g2.fillRoundRect(espaco, deslocamentoY, tamanho, tamanho, 18, 18);
            g2.setColor(cotaCheia
                ? TemaCineTrinta.DOURADO_ESTRELA
                : (sobreposto ? Color.WHITE : new Color(82, 84, 98)));
            g2.setStroke(TemaCineTrinta.TRACO_2_ARREDONDADO);
            g2.drawRoundRect(espaco, deslocamentoY, tamanho, tamanho, 18, 18);

            int cx = espaco + tamanho / 2;
            int cy = deslocamentoY + tamanho / 2;
            g2.setColor(cotaCheia ? TemaCineTrinta.DOURADO_ESTRELA : (sobreposto ? Color.WHITE : TemaCineTrinta.TEXTO_CINZA));
            g2.setStroke(TemaCineTrinta.TRACO_3_2_ARREDONDADO);
            g2.drawLine(cx - 18, cy, cx + 18, cy);
            g2.drawLine(cx, cy - 18, cx, cy + 18);

            g2.setFont(TemaCineTrinta.FONTE_PERFIL_NORMAL);
            g2.setColor(cotaCheia
                ? TemaCineTrinta.DOURADO_ESTRELA
                : (sobreposto ? TemaCineTrinta.TEXTO_BRANCO : TemaCineTrinta.TEXTO_CINZA));
            FontMetrics fm = g2.getFontMetrics();
            String txt = cotaCheia ? "Limite atingido" : "Novo Perfil";
            g2.drawString(txt, (getWidth() - fm.stringWidth(txt)) / 2, deslocamentoY + tamanho + 28);
            g2.dispose();
        }
    }
}
