package br.ufc.cinetrinta;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.engajamento.GeradorRelatorios;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.main.Main;
import br.ufc.cinetrinta.persistencia.PersistenciaArquivoTexto;
import br.ufc.cinetrinta.player.EstadoPlayer;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.ui.TelaPrincipalController;
import br.ufc.cinetrinta.ui.componentes.CarregadorImagemAssincrono;
import br.ufc.cinetrinta.ui.reprodutor.DialogoReprodutorCineTrinta;
import br.ufc.cinetrinta.ui.telas.DialogoDetalhesMidia;
import br.ufc.cinetrinta.ui.telas.PainelAdministracao;
import br.ufc.cinetrinta.ui.telas.PainelAutenticacao;
import br.ufc.cinetrinta.ui.telas.PainelCatalogo;
import br.ufc.cinetrinta.ui.telas.PainelSelecaoPerfil;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.PerfilAdulto;
import br.ufc.cinetrinta.usuarios.TipoPlano;

public class TesteIntegracaoInterfaceSwing {

    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("AMBIENTE_HEADLESS=true");
            return;
        }

        Path diretorioTemp = Files.createTempDirectory("cinetrinta_ui_teste_");
        RepositorioCatalogo repositorio = new RepositorioCatalogo();
        GerenciadorUsuarios usuarios = new GerenciadorUsuarios();
        ServicoAvaliacaoEFavoritos servico = new ServicoAvaliacaoEFavoritos();
        GeradorRelatorios relatorios = new GeradorRelatorios();
        PersistenciaArquivoTexto persistencia = new PersistenciaArquivoTexto();
        MotorReproducao motor = new MotorReproducao();

        Filme filme = new Filme("UI-F1", "Filme UI", "Sinopse UI", Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2026, "", "", "Dir", 100);
        Documentario doc = new Documentario("UI-D1", "Doc UI", "Sinopse Doc", Genero.DOCUMENTARIO, ClassificacaoIndicativa.LIVRE, 2025, "", "", "Tema", 60);
        repositorio.cadastrarMidia(filme);
        repositorio.cadastrarMidia(doc);

        ContaAssinante conta = new ContaAssinante("ui@cinetrinta.com", "123", "Teste UI", TipoPlano.PADRAO);
        PerfilAdulto perfil = new PerfilAdulto("Tester");
        conta.adicionarPerfil(perfil);
        usuarios.cadastrarConta(conta);

        AtomicReference<Throwable> erroEdt = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            try {
                TelaPrincipalController controlador = new TelaPrincipalController(
                    repositorio, usuarios, servico, relatorios, persistencia, diretorioTemp.toString(), motor
                );
                controlador.setVisible(true);
                aplicarLayoutRecursivo(controlador);
                pintarEmBuffer(controlador);
                if (buscarBotao(controlador, "Criar Conta") == null || buscarBotao(controlador, "Pular abertura") != null) {
                    throw new AssertionError("Controlador deve abrigar PainelAbertura e PainelAutenticacao limpos");
                }

                PainelAutenticacao autenticacao = new PainelAutenticacao(usuarios, c -> {}, () -> {});
                autenticacao.setSize(1024, 720);
                aplicarLayoutRecursivo(autenticacao);
                pintarEmBuffer(autenticacao);
                if (buscarBotao(autenticacao, "Modo Administrador") == null) {
                    throw new AssertionError("Botão Modo Administrador ausente em PainelAutenticacao");
                }
                JButton abaCriarConta = buscarBotao(autenticacao, "Criar Conta");
                if (abaCriarConta == null) throw new AssertionError("Aba Criar Conta ausente");
                abaCriarConta.doClick();
                autenticacao.setSize(960, 640);
                aplicarLayoutRecursivo(autenticacao);
                JButton botaoCadastrar = buscarBotao(autenticacao, "Cadastrar e Continuar");
                if (botaoCadastrar == null) throw new AssertionError("Botão Cadastrar e Continuar ausente");
                Rectangle retBotao = SwingUtilities.convertRectangle(botaoCadastrar.getParent(), botaoCadastrar.getBounds(), autenticacao);
                Rectangle retCartao = SwingUtilities.convertRectangle(
                    botaoCadastrar.getParent().getParent().getParent(),
                    botaoCadastrar.getParent().getParent().getBounds(),
                    autenticacao
                );
                if (retBotao.y + retBotao.height > retCartao.y + retCartao.height) {
                    throw new AssertionError("Botão de cadastro cortado em 960x640");
                }

                ContaAssinante conta5 = new ContaAssinante("p5@cinetrinta.com", "123", "Conta 5 Perfis", TipoPlano.PREMIUM);
                for (int i = 1; i <= 5; i++) {
                    conta5.adicionarPerfil(new PerfilAdulto("Perfil " + i));
                }
                PainelSelecaoPerfil selecaoPerfil = new PainelSelecaoPerfil(p -> {}, () -> {}, () -> {});
                selecaoPerfil.definirConta(conta5);
                selecaoPerfil.setSize(960, 640);
                aplicarLayoutRecursivo(selecaoPerfil);
                pintarEmBuffer(selecaoPerfil);
                if (buscarBotao(selecaoPerfil, "Modo Administrador") == null) {
                    throw new AssertionError("Botão Modo Administrador ausente em PainelSelecaoPerfil");
                }

                PainelCatalogo catalogo = new PainelCatalogo(
                    repositorio, usuarios, servico, relatorios, new CarregadorImagemAssincrono(),
                    () -> perfil, () -> false, m -> {}, m -> {}, m -> {}, () -> {}, () -> {}, () -> {}
                );
                catalogo.aoAtivar(perfil);
                for (int[] dim : new int[][]{{960, 640}, {1280, 840}}) {
                    catalogo.setSize(dim[0], dim[1]);
                    aplicarLayoutRecursivo(catalogo);
                    pintarEmBuffer(catalogo);
                    JPanel barraNav = (JPanel) catalogo.getComponent(0);
                    Component oeste = ((BorderLayout) barraNav.getLayout()).getLayoutComponent(BorderLayout.WEST);
                    Component leste = ((BorderLayout) barraNav.getLayout()).getLayoutComponent(BorderLayout.EAST);
                    if (oeste.getX() + oeste.getWidth() > leste.getX()) {
                        throw new AssertionError("Sobreposição na barra de navegação em " + dim[0] + "px");
                    }
                }
                garantirSemTextosProibidos(catalogo, "original cinetrinta", "novo no cinetrinta", "views", "stremio");
                if (buscarRotulo(catalogo, "Minhas Mídias") == null) {
                    throw new AssertionError("Aba Minhas Mídias ausente em PainelCatalogo");
                }
                if (buscarBotaoContendo(catalogo, "Stremio") != null) {
                    throw new AssertionError("Botão Stremio não deve existir em PainelCatalogo");
                }

                JLabel abaMinhasMidias = buscarRotulo(catalogo, "Minhas Mídias");
                abaMinhasMidias.dispatchEvent(new MouseEvent(abaMinhasMidias, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 5, 5, 1, false));
                aplicarLayoutRecursivo(catalogo);
                pintarEmBuffer(catalogo);
                if (buscarBotao(catalogo, "Importar Vídeo Local") == null) {
                    throw new AssertionError("Botão 'Importar Vídeo Local' esperado em Minhas Mídias");
                }
                JLabel h1 = buscarRotulo(catalogo, "1. Continuar Assistindo (Em Andamento)");
                JLabel h2 = buscarRotulo(catalogo, "2. Minha Lista (Favoritos)");
                JLabel h3 = buscarRotulo(catalogo, "3. Histórico & Avaliações (RN03)");
                if (h1 == null || h2 == null || h3 == null) {
                    throw new AssertionError("Títulos de seção ausentes em Minhas Mídias");
                }
                int x1 = SwingUtilities.convertPoint(h1.getParent(), h1.getLocation(), catalogo).x;
                int x2 = SwingUtilities.convertPoint(h2.getParent(), h2.getLocation(), catalogo).x;
                int x3 = SwingUtilities.convertPoint(h3.getParent(), h3.getLocation(), catalogo).x;
                if (Math.abs(x1 - x2) > 2 || Math.abs(x1 - x3) > 2) {
                    throw new AssertionError("Títulos de seção desalinhados em Minhas Mídias");
                }

                PainelAdministracao admin = new PainelAdministracao(repositorio, usuarios, relatorios, () -> {}, () -> {}, () -> {});
                for (int[] dim : new int[][]{{960, 580}, {960, 640}, {1280, 840}}) {
                    admin.setSize(dim[0], dim[1]);
                    aplicarLayoutRecursivo(admin);
                    pintarEmBuffer(admin);
                    JPanel cabecalhoAdmin = (JPanel) admin.getComponent(0);
                    Component centro = ((BorderLayout) cabecalhoAdmin.getLayout()).getLayoutComponent(BorderLayout.CENTER);
                    Component leste = ((BorderLayout) cabecalhoAdmin.getLayout()).getLayoutComponent(BorderLayout.EAST);
                    if (centro.getX() + centro.getWidth() > leste.getX()) {
                        throw new AssertionError("Sobreposição no cabeçalho do Admin em " + dim[0] + "px");
                    }
                    JList<?> lista = buscarJList(admin);
                    if (lista == null || lista.getParent().getParent().getHeight() <= 50) {
                        throw new AssertionError("Lista do catálogo colapsada em " + dim[0] + "x" + dim[1]);
                    }
                }
                if (buscarBotao(admin, "← Voltar") == null || buscarBotao(admin, "Popular Catálogo Demo") == null) {
                    throw new AssertionError("Botões esperados ausentes em PainelAdministracao");
                }
                if (buscarRotulo(admin, "Faturamento Mensal Estimado") == null
                    || buscarRotulo(admin, "Total de Contas Ativas") == null
                    || buscarRotulo(admin, "Plano Básico") == null
                    || buscarRotulo(admin, "Plano Padrão") == null
                    || buscarRotulo(admin, "Plano Premium") == null) {
                    throw new AssertionError("Indicadores financeiros ausentes em PainelAdministracao");
                }

                DialogoDetalhesMidia detalhes = new DialogoDetalhesMidia(
                    controlador, filme, perfil, servico, new CarregadorImagemAssincrono(),
                    (m, t, e) -> {}, () -> {}
                );
                detalhes.setModal(false);
                detalhes.setVisible(true);
                pintarEmBuffer(detalhes);
                garantirSemTextosProibidos(detalhes, "original cinetrinta", "novo no cinetrinta", "visualizações", "views");
                detalhes.dispose();

                Serie serieMulti = new Serie("UI-S1", "Serie UI", "Sinopse", Genero.DRAMA, ClassificacaoIndicativa.LIVRE, 2026, "", "", "C");
                Temporada t1 = new Temporada(1);
                t1.adicionarEpisodio(new Episodio(1, "Ep 1", "", 40, ""));
                t1.adicionarEpisodio(new Episodio(2, "Ep 2", "", 40, ""));
                serieMulti.adicionarTemporada(t1);
                motor.iniciarReproducao(perfil, serieMulti, 0, 0);
                DialogoReprodutorCineTrinta reprodutor = new DialogoReprodutorCineTrinta(controlador, motor);
                reprodutor.setModal(false);
                reprodutor.setVisible(true);
                aplicarLayoutRecursivo(reprodutor);
                pintarEmBuffer(reprodutor);

                BorderLayout layoutHud = (BorderLayout) ((Container) reprodutor.getContentPane()).getLayout();
                Container barraTopo = (Container) layoutHud.getLayoutComponent(BorderLayout.NORTH);
                Container barraBase = (Container) layoutHud.getLayoutComponent(BorderLayout.SOUTH);
                if (buscarBotao(barraTopo, "1.0x") != null) {
                    throw new AssertionError("Botão de velocidade '1.0x' não deve mais ficar na barra superior");
                }
                if (buscarBotao(barraBase, "1.0x") == null) {
                    throw new AssertionError("Botão de velocidade '1.0x' deve estar na barra inferior junto dos controles");
                }

                JButton btnRealOculto = buscarBotao(reprodutor, "Abrir Vídeo Real");
                if (btnRealOculto != null && btnRealOculto.isVisible()) {
                    throw new AssertionError("Abrir Vídeo Real deve ficar oculto quando não houver arquivo local");
                }
                motor.finalizar();
                if (motor.getIndiceEpisodioAtual() != 1) {
                    throw new AssertionError("Esperado índice de episódio 1 após finalizar(), obteve " + motor.getIndiceEpisodioAtual());
                }
                reprodutor.dispose();
                motor.parar();

                Path videoTemp = Files.createTempFile("cinetrinta_video_", ".mp4");
                Filme filmeLocal = new Filme("UI-LOC", "Video Real", "Desc", Genero.DOCUMENTARIO, ClassificacaoIndicativa.LIVRE, 2026, "", videoTemp.toString(), "Dir", 30);
                motor.iniciarReproducao(perfil, filmeLocal);
                DialogoReprodutorCineTrinta reprodutorLocal = new DialogoReprodutorCineTrinta(controlador, motor);
                reprodutorLocal.setModal(false);
                reprodutorLocal.setVisible(true);
                aplicarLayoutRecursivo(reprodutorLocal);
                if (possuiSlider(reprodutorLocal)) {
                    throw new AssertionError("DialogoReprodutorCineTrinta deve usar ControleBarraVolume, não JSlider");
                }
                JButton btnRealLocal = buscarBotao(reprodutorLocal, "Abrir Vídeo Real");
                if (btnRealLocal == null || !btnRealLocal.isVisible()) {
                    throw new AssertionError("Abrir Vídeo Real deve ficar visível no fallback para arquivo vazio");
                }
                Component telaVideo = reprodutorLocal.getContentPane();
                int cx = Math.max(10, telaVideo.getWidth() / 2);
                int cy = Math.max(10, telaVideo.getHeight() / 2);
                telaVideo.dispatchEvent(new MouseEvent(telaVideo, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, cx, cy, 1, false, MouseEvent.BUTTON1));
                if (motor.getEstadoAtual() != EstadoPlayer.PAUSADO) {
                    throw new AssertionError("Um clique na tela do vídeo deve pausar a reprodução");
                }
                telaVideo.dispatchEvent(new MouseEvent(telaVideo, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, cx, cy, 1, false, MouseEvent.BUTTON1));
                if (motor.getEstadoAtual() != EstadoPlayer.REPRODUZINDO) {
                    throw new AssertionError("Segundo clique na tela do vídeo deve retomar a reprodução");
                }
                reprodutorLocal.dispose();
                motor.parar();
                Files.deleteIfExists(videoTemp);

                RepositorioCatalogo repoVazio = new RepositorioCatalogo();
                PainelCatalogo catalogoVazio = new PainelCatalogo(
                    repoVazio, usuarios, servico, relatorios, new CarregadorImagemAssincrono(),
                    () -> perfil, () -> false, m -> {}, m -> {}, m -> {}, () -> {}, () -> {}, () -> {}
                );
                catalogoVazio.aoAtivar(perfil);
                catalogoVazio.setSize(1280, 840);
                aplicarLayoutRecursivo(catalogoVazio);
                if (buscarBotao(catalogoVazio, "Ir para Minhas Mídias (+ Importar Vídeo)") == null
                    || buscarBotao(catalogoVazio, "Abrir Modo Administrador") == null) {
                    throw new AssertionError("Atalhos de estado vazio ausentes em PainelCatalogo");
                }
                catalogoVazio.pararTemporizadores();

                PainelAdministracao adminVazio = new PainelAdministracao(repoVazio, usuarios, relatorios, () -> {}, () -> {}, () -> {});
                adminVazio.setSize(1280, 840);
                aplicarLayoutRecursivo(adminVazio);
                pintarEmBuffer(adminVazio);

                int adicionados1 = Main.popularCatalogoDemonstracao(repoVazio);
                int adicionados2 = Main.popularCatalogoDemonstracao(repoVazio);
                if (adicionados1 < 5 || adicionados2 != 0) {
                    throw new AssertionError("Contagem inesperada ao popular catálogo demo: primeiro=" + adicionados1 + " segundo=" + adicionados2);
                }
                if (repoVazio.buscarPorId("TRINTA-F1") == null
                    || !repoVazio.buscarPorId("TRINTA-F1").getTitulo().contains("Trint")) {
                    throw new AssertionError("Título com trocadilho de Trinta ausente no catálogo demo");
                }

                final int[] chamadasHistorico = {0, 0};
                perfil.registrarProgresso(filme.getId(), 35);
                PainelCatalogo catalogoHistorico = new PainelCatalogo(
                    repositorio, usuarios, servico, relatorios, new CarregadorImagemAssincrono(),
                    () -> perfil, () -> false, m -> {},
                    m -> chamadasHistorico[0]++,
                    m -> chamadasHistorico[1]++,
                    () -> {}, () -> {}, () -> {}
                );
                catalogoHistorico.aoAtivar(perfil);
                catalogoHistorico.setSize(1280, 840);
                JLabel abaMinhas = buscarRotulo(catalogoHistorico, "Minhas Mídias");
                abaMinhas.dispatchEvent(new MouseEvent(abaMinhas, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 5, 5, 1, false));
                aplicarLayoutRecursivo(catalogoHistorico);
                JButton histAssistir = buscarBotao(catalogoHistorico, "Assistir");
                JButton histDetalhes = buscarBotao(catalogoHistorico, "Detalhes / Avaliar");
                JButton btnImportar = buscarBotao(catalogoHistorico, "Importar Vídeo Local");
                if (histAssistir == null || histDetalhes == null || btnImportar == null) {
                    throw new AssertionError("Botões ausentes em Minhas Mídias / Histórico & Avaliações");
                }
                JTextField campoBusca = buscarCampoTexto(catalogoHistorico);
                if (campoBusca == null) {
                    throw new AssertionError("Campo JTextField de busca ausente em BarraNavegacaoCatalogo");
                }
                campoBusca.dispatchEvent(new FocusEvent(campoBusca, FocusEvent.FOCUS_GAINED));
                campoBusca.dispatchEvent(new FocusEvent(campoBusca, FocusEvent.FOCUS_LOST));
                if (buscarBotao(catalogoHistorico, "Assistir") != histAssistir
                    || buscarBotao(catalogoHistorico, "Detalhes / Avaliar") != histDetalhes
                    || buscarBotao(catalogoHistorico, "Importar Vídeo Local") != btnImportar) {
                    throw new AssertionError("Perda de foco na busca destruiu os botões de Minhas Mídias");
                }
                histAssistir.doClick();
                histDetalhes.doClick();
                if (chamadasHistorico[0] != 1 || chamadasHistorico[1] != 1) {
                    throw new AssertionError("Botões do histórico falharam ao disparar ações");
                }
                catalogoHistorico.pararTemporizadores();

                catalogo.pararTemporizadores();
                controlador.dispose();
            } catch (Throwable falha) {
                erroEdt.set(falha);
            }
        });

        if (erroEdt.get() != null) {
            erroEdt.get().printStackTrace();
            System.exit(1);
        }
        System.out.println("SWING_UI_SMOKE_OK=true");
        System.exit(0);
    }

    private static void garantirSemTextosProibidos(Container conteiner, String... proibidosMinusculos) {
        for (Component filho : conteiner.getComponents()) {
            String texto = null;
            if (filho instanceof JLabel rotulo) texto = rotulo.getText();
            else if (filho instanceof JButton botao) texto = botao.getText();
            if (texto != null) {
                String minusculo = texto.toLowerCase(Locale.ROOT);
                for (String proibido : proibidosMinusculos) {
                    if (minusculo.contains(proibido)) {
                        throw new AssertionError("Texto proibido '" + proibido + "' encontrado na UI: " + texto);
                    }
                }
            }
            if (filho instanceof Container subConteiner) {
                garantirSemTextosProibidos(subConteiner, proibidosMinusculos);
            }
        }
    }

    private static void pintarEmBuffer(Component componente) {
        int largura = Math.max(1, componente.getWidth());
        int altura = Math.max(1, componente.getHeight());
        BufferedImage img = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        var g2 = img.createGraphics();
        componente.paint(g2);
        g2.dispose();
    }

    private static void aplicarLayoutRecursivo(Container conteiner) {
        conteiner.doLayout();
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof Container subConteiner) {
                aplicarLayoutRecursivo(subConteiner);
            }
        }
    }

    private static JButton buscarBotao(Container conteiner, String texto) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JButton botao && texto.equals(botao.getText())) {
                return botao;
            }
            if (filho instanceof Container subConteiner) {
                JButton encontrado = buscarBotao(subConteiner, texto);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private static JButton buscarBotaoContendo(Container conteiner, String trecho) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JButton botao && botao.getText() != null && botao.getText().contains(trecho)) {
                return botao;
            }
            if (filho instanceof Container subConteiner) {
                JButton encontrado = buscarBotaoContendo(subConteiner, trecho);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private static JLabel buscarRotulo(Container conteiner, String texto) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JLabel rotulo && textMatches(rotulo.getText(), texto)) {
                return rotulo;
            }
            if (filho instanceof Container subConteiner) {
                JLabel encontrado = buscarRotulo(subConteiner, texto);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private static boolean textMatches(String a, String b) {
        return b != null && b.equals(a);
    }

    private static JList<?> buscarJList(Container conteiner) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JList<?> lista) {
                return lista;
            }
            if (filho instanceof Container subConteiner) {
                JList<?> encontrada = buscarJList(subConteiner);
                if (encontrada != null) return encontrada;
            }
        }
        return null;
    }

    private static JTextField buscarCampoTexto(Container conteiner) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JTextField campo) {
                return campo;
            }
            if (filho instanceof Container subConteiner) {
                JTextField encontrado = buscarCampoTexto(subConteiner);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private static boolean possuiSlider(Container conteiner) {
        for (Component filho : conteiner.getComponents()) {
            if (filho instanceof JSlider) {
                return true;
            }
            if (filho instanceof Container subConteiner && possuiSlider(subConteiner)) {
                return true;
            }
        }
        return false;
    }
}
