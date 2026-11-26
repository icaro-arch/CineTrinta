// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.componentes.CarregadorImagemAssincrono;
import br.ufc.cinetrinta.ui.componentes.CartaoPoster;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Fábrica de seções de carrossel horizontal (arraste + Shift+Scroll), estados vazios e filtros de catálogo.
 */
final class FabricaSecoesCatalogo {

    private FabricaSecoesCatalogo() {
    }

    static Component criarEspacoVertical(int alturaPx) {
        Component espaco = Box.createRigidArea(new Dimension(0, alturaPx));
        if (espaco instanceof JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return espaco;
    }

    static List<Midia> obterFavoritosVisiveis(Perfil perfil, RepositorioCatalogo repositorio) {
        List<Midia> resultado = new ArrayList<>();
        if (perfil == null) {
            return resultado;
        }
        for (Midia midia : perfil.getMinhaListaFavoritos()) {
            if (midia != null && repositorio.buscarPorId(midia.getId()) != null) {
                resultado.add(midia);
            }
        }
        return resultado;
    }

    static List<Midia> obterContinuarAssistindo(List<Midia> todasMidias, Perfil perfil) {
        List<Midia> resultado = new ArrayList<>();
        if (perfil == null) {
            return resultado;
        }
        for (Midia midia : todasMidias) {
            int assistido = perfil.getMinutosAssistidos(midia.getId());
            int total = Math.max(1, midia.getDuracaoTotalMinutos());
            if (assistido > 0 && assistido < total) {
                resultado.add(midia);
            }
        }
        return resultado;
    }

    static List<Midia> filtrarPorTipo(List<Midia> itens, Class<?> classeTipo) {
        List<Midia> resultado = new ArrayList<>();
        for (Midia midia : itens) {
            if (classeTipo.isInstance(midia)) {
                resultado.add(midia);
            }
        }
        return resultado;
    }

    static Map<Genero, List<Midia>> agruparPorGenero(List<Midia> itens) {
        Map<Genero, List<Midia>> mapa = new LinkedHashMap<>();
        for (Genero genero : Genero.values()) {
            mapa.put(genero, new ArrayList<>());
        }
        for (Midia midia : itens) {
            if (midia.getGenero() != null) {
                mapa.get(midia.getGenero()).add(midia);
            }
        }
        return mapa;
    }

    static List<Midia> filtrarPorBusca(List<Midia> itens, String termoBusca) {
        String termo = termoBusca.toLowerCase(Locale.ROOT);
        List<Midia> resultado = new ArrayList<>();
        for (Midia midia : itens) {
            if (midia.getTitulo().toLowerCase(Locale.ROOT).contains(termo)
                || midia.getGenero().getDescricao().toLowerCase(Locale.ROOT).contains(termo)
                || midia.getTipoMidia().toLowerCase(Locale.ROOT).contains(termo)
                || String.valueOf(midia.getAnoLancamento()).contains(termo)
                || TemaCineTrinta.obterRotuloAutoriaMidia(midia).toLowerCase(Locale.ROOT).contains(termo)) {
                resultado.add(midia);
            }
        }
        return resultado;
    }

    static JPanel criarSecaoCarrossel(
        String tituloCategoria,
        List<Midia> midias,
        boolean modoTop10,
        Supplier<Perfil> fornecedorPerfil,
        CarregadorImagemAssincrono carregadorImagens,
        Supplier<Float> fornecedorBrilho,
        Consumer<Midia> aoAlternarMinhaLista,
        Consumer<Midia> aoAbrirDetalhes,
        List<JComponent> cartoesAtivos,
        JScrollPane rolagemVerticalPrincipal
    ) {
        JPanel secao = new JPanel(new BorderLayout());
        secao.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        secao.setBorder(new EmptyBorder(10, 48, 16, 48));
        secao.setAlignmentX(Component.LEFT_ALIGNMENT);
        secao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 366));

        JPanel linhaCabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        linhaCabecalho.setOpaque(false);
        linhaCabecalho.setBorder(new EmptyBorder(0, 0, 10, 0));

        if (modoTop10) {
            JLabel seloTop = new JLabel("TOP 10", JLabel.CENTER);
            seloTop.setOpaque(true);
            seloTop.setBackground(TemaCineTrinta.VERMELHO_MARCA);
            seloTop.setForeground(Color.WHITE);
            seloTop.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
            seloTop.setPreferredSize(new Dimension(54, 22));
            linhaCabecalho.add(seloTop);
        }

        JLabel cabecalho = new JLabel(tituloCategoria);
        cabecalho.setFont(new Font("SansSerif", Font.BOLD, 20));
        cabecalho.setForeground(TemaCineTrinta.TEXTO_BRANCO);

        JLabel seloContagem = new JLabel(midias.size() + (midias.size() == 1 ? " título" : " títulos"));
        seloContagem.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
        seloContagem.setForeground(TemaCineTrinta.TEXTO_SUAVE);

        linhaCabecalho.add(cabecalho);
        linhaCabecalho.add(seloContagem);
        secao.add(linhaCabecalho, BorderLayout.NORTH);

        JPanel linhaCartoes = new JPanel(new FlowLayout(FlowLayout.LEFT, modoTop10 ? 12 : 14, 6));
        linhaCartoes.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        linhaCartoes.setBorder(new EmptyBorder(2, 2, 10, 4));

        List<JComponent> cartoesCarrossel = new ArrayList<>(midias.size());
        for (int i = 0; i < midias.size(); i++) {
            Midia item = midias.get(i);
            JComponent cartao = modoTop10
                ? new CartaoPoster(i + 1, item, fornecedorPerfil, carregadorImagens, fornecedorBrilho, aoAlternarMinhaLista, aoAbrirDetalhes)
                : new CartaoPoster(item, fornecedorPerfil, carregadorImagens, fornecedorBrilho, aoAlternarMinhaLista, aoAbrirDetalhes);
            if (cartoesAtivos != null) {
                cartoesAtivos.add(cartao);
            }
            cartoesCarrossel.add(cartao);
            linhaCartoes.add(cartao);
        }

        JScrollPane rolagemHorizontal = new JScrollPane(linhaCartoes);
        rolagemHorizontal.setBorder(null);
        rolagemHorizontal.setOpaque(false);
        rolagemHorizontal.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        rolagemHorizontal.getViewport().setBackground(TemaCineTrinta.FUNDO_ESCURO);
        rolagemHorizontal.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        rolagemHorizontal.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        rolagemHorizontal.setWheelScrollingEnabled(false);

        JScrollBar barraHorizontal = rolagemHorizontal.getHorizontalScrollBar();
        barraHorizontal.setUnitIncrement(32);
        TemaCineTrinta.estilizarBarraRolagem(barraHorizontal);
        barraHorizontal.setPreferredSize(new Dimension(0, 7));

        JPanel cantoEscuro = new JPanel();
        cantoEscuro.setBackground(TemaCineTrinta.FUNDO_ESCURO);
        rolagemHorizontal.setCorner(ScrollPaneConstants.LOWER_RIGHT_CORNER, cantoEscuro);

        instalarArrasteERodaCarrossel(rolagemHorizontal, linhaCartoes, cartoesCarrossel, rolagemVerticalPrincipal);

        secao.add(rolagemHorizontal, BorderLayout.CENTER);
        return secao;
    }

    private static void instalarArrasteERodaCarrossel(
        JScrollPane rolagemHorizontal,
        JPanel linhaCartoes,
        List<JComponent> cartoesCarrossel,
        JScrollPane rolagemVerticalPrincipal
    ) {
        JViewport areaVisivel = rolagemHorizontal.getViewport();
        final Point[] origemArraste = {null};
        final int[] rolagemInicialX = {0};

        MouseAdapter adaptadorArraste = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evento) {
                if (SwingUtilities.isLeftMouseButton(evento)) {
                    origemArraste[0] = SwingUtilities.convertPoint(evento.getComponent(), evento.getPoint(), rolagemHorizontal);
                    rolagemInicialX[0] = areaVisivel.getViewPosition().x;
                }
            }

            @Override
            public void mouseDragged(MouseEvent evento) {
                if (origemArraste[0] == null || !SwingUtilities.isLeftMouseButton(evento)) {
                    return;
                }
                Point atual = SwingUtilities.convertPoint(evento.getComponent(), evento.getPoint(), rolagemHorizontal);
                int deltaX = atual.x - origemArraste[0].x;
                int maximo = Math.max(0, linhaCartoes.getPreferredSize().width - areaVisivel.getWidth());
                int proximoX = Math.max(0, Math.min(maximo, rolagemInicialX[0] - deltaX));
                rolagemHorizontal.getHorizontalScrollBar().setValue(proximoX);
            }

            @Override
            public void mouseReleased(MouseEvent evento) {
                origemArraste[0] = null;
            }
        };

        MouseWheelListener rodaHorizontal = evento -> {
            if (evento.isShiftDown()) {
                JScrollBar barraH = rolagemHorizontal.getHorizontalScrollBar();
                int maximo = Math.max(0, barraH.getMaximum() - barraH.getVisibleAmount());
                int proximo = Math.max(0, Math.min(maximo, barraH.getValue() + evento.getWheelRotation() * 115));
                barraH.setValue(proximo);
                evento.consume();
            } else if (rolagemVerticalPrincipal != null) {
                JScrollBar barraV = rolagemVerticalPrincipal.getVerticalScrollBar();
                barraV.setValue(barraV.getValue() + evento.getWheelRotation() * barraV.getUnitIncrement() * 2);
                evento.consume();
            }
        };

        for (Component alvo : new Component[]{rolagemHorizontal, areaVisivel, linhaCartoes}) {
            alvo.addMouseListener(adaptadorArraste);
            alvo.addMouseMotionListener(adaptadorArraste);
            alvo.addMouseWheelListener(rodaHorizontal);
        }
        for (JComponent cartao : cartoesCarrossel) {
            cartao.addMouseListener(adaptadorArraste);
            cartao.addMouseMotionListener(adaptadorArraste);
            cartao.addMouseWheelListener(rodaHorizontal);
        }
    }

    static JPanel criarEstadoVazio(String titulo, String mensagem, String textoAcao, Runnable acao) {
        return criarEstadoVazio(titulo, mensagem, textoAcao, acao, null, null);
    }

    static JPanel criarEstadoVazio(
        String titulo,
        String mensagem,
        String textoAcao,
        Runnable acao,
        String textoSecundario,
        Runnable acaoSecundaria
    ) {
        JPanel caixa = new JPanel();
        caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS));
        caixa.setBackground(TemaCineTrinta.FUNDO_SUPERFICIE);
        caixa.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(24, 48, 24, 48),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 55, 66), 1),
                new EmptyBorder(42, 32, 42, 32)
            )
        ));
        caixa.setAlignmentX(Component.LEFT_ALIGNMENT);
        caixa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rotuloMsg = new JLabel(mensagem);
        rotuloMsg.setFont(TemaCineTrinta.FONTE_NAVEGACAO_NORMAL);
        rotuloMsg.setForeground(TemaCineTrinta.TEXTO_CINZA);
        rotuloMsg.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel linhaAcoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        linhaAcoes.setOpaque(false);
        linhaAcoes.setAlignmentX(Component.CENTER_ALIGNMENT);

        BotaoEstilizado botaoPrincipal = new BotaoEstilizado(textoAcao, TemaCineTrinta.VERMELHO_MARCA, Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
        botaoPrincipal.addActionListener(evento -> {
            if (acao != null) {
                acao.run();
            }
        });
        linhaAcoes.add(botaoPrincipal);

        if (textoSecundario != null && acaoSecundaria != null) {
            BotaoEstilizado botaoSecundario = new BotaoEstilizado(textoSecundario, new Color(46, 48, 60), Color.WHITE, BotaoEstilizado.TipoIcone.NENHUM);
            botaoSecundario.addActionListener(evento -> acaoSecundaria.run());
            linhaAcoes.add(botaoSecundario);
        }

        caixa.add(rotuloTitulo);
        caixa.add(Box.createRigidArea(new Dimension(0, 10)));
        caixa.add(rotuloMsg);
        caixa.add(Box.createRigidArea(new Dimension(0, 22)));
        caixa.add(linhaAcoes);
        return caixa;
    }
}
