// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.ui.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.engajamento.Avaliacao;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.ConsumoMinimoInsuficienteException;
import br.ufc.cinetrinta.ui.componentes.AlertasInterface;
import br.ufc.cinetrinta.ui.componentes.BotaoEstilizado;
import br.ufc.cinetrinta.ui.tema.TemaCineTrinta;
import br.ufc.cinetrinta.usuarios.Perfil;

/**
 * Seção de avaliações e resenhas do diálogo de detalhes (RF03 / RN03).
 */
final class SecaoAvaliacoesMidia extends JPanel {
    private final Window proprietario;
    private final Midia midia;
    private final Perfil perfilAtivo;
    private final ServicoAvaliacaoEFavoritos servicoEngajamento;
    private final Consumer<String> aoAtualizarResumoNota;
    private final Runnable aoAlterarEstado;

    private final JLabel rotuloSituacao = new JLabel();
    private final JPanel painelListaAvaliacoes = new JPanel();
    private final List<JButton> botoesEstrelas = new ArrayList<>();
    // adaptado: referências promovidas a campos para preencher/atualizar avaliação já existente do perfil
    private JTextField campoComentario;
    private BotaoEstilizado botaoPublicar;
    private int estrelasSelecionadas = 5;

    SecaoAvaliacoesMidia(
        Window proprietario,
        Midia midia,
        Perfil perfilAtivo,
        ServicoAvaliacaoEFavoritos servicoEngajamento,
        Consumer<String> aoAtualizarResumoNota,
        Runnable aoAlterarEstado
    ) {
        this.proprietario = proprietario;
        this.midia = midia;
        this.perfilAtivo = perfilAtivo;
        this.servicoEngajamento = servicoEngajamento;
        this.aoAtualizarResumoNota = aoAtualizarResumoNota;
        this.aoAlterarEstado = aoAlterarEstado;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);

        construirInterface();
    }

    static String construirResumoAvaliacoes(Midia midia, ServicoAvaliacaoEFavoritos servicoEngajamento) {
        List<Avaliacao> avaliacoes = servicoEngajamento.listarAvaliacoesDaMidia(midia.getId());
        if (avaliacoes.isEmpty()) {
            return "Sem avaliações ainda";
        }
        return String.format(
            Locale.US,
            "★ %.1f / 5.0 (%d %s)",
            midia.getMediaAvaliacoes(),
            avaliacoes.size(),
            avaliacoes.size() == 1 ? "avaliação" : "avaliações"
        );
    }

    // adaptado: indica quando o perfil ativo já possui avaliação registrada para esta obra
    private void atualizarRotuloSituacaoAvaliacao() {
        int durTotal = Math.max(1, midia.getDuracaoTotalMinutos());
        int assistido = perfilAtivo != null ? perfilAtivo.getMinutosAssistidos(midia.getId()) : 0;
        double percentual = Math.min(100.0, (assistido * 100.0) / durTotal);
        boolean liberado = midia.getDuracaoTotalMinutos() > 0 && assistido * 5 >= durTotal;
        Avaliacao existente = perfilAtivo != null
            ? servicoEngajamento.buscarAvaliacaoDoPerfil(midia.getId(), perfilAtivo.getNome())
            : null;

        if (existente != null && liberado) {
            rotuloSituacao.setText(String.format(
                Locale.US,
                "Seu progresso: %d/%d min (%.0f%%) - Você já avaliou (%d★); salvar atualiza sua avaliação",
                assistido,
                durTotal,
                percentual,
                existente.getEstrelas()
            ));
        } else {
            rotuloSituacao.setText(String.format(
                Locale.US,
                "Seu progresso: %d/%d min (%.0f%%) - %s",
                assistido,
                durTotal,
                percentual,
                liberado ? "Avaliação liberada (>= 20%)" : "Assista pelo menos 20% para avaliar"
            ));
        }
        rotuloSituacao.setForeground(liberado ? TemaCineTrinta.VERDE_DESTAQUE : TemaCineTrinta.DOURADO_ESTRELA);
    }

    private void construirInterface() {
        JLabel rotuloTitulo = new JLabel("Avaliações");
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        rotuloTitulo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
        rotuloTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        rotuloSituacao.setFont(TemaCineTrinta.FONTE_CARTAO_SUBTITULO);
        rotuloSituacao.setAlignmentX(Component.LEFT_ALIGNMENT);
        atualizarRotuloSituacaoAvaliacao();

        JPanel cartaoFormulario = construirCartaoFormulario();

        painelListaAvaliacoes.setLayout(new BoxLayout(painelListaAvaliacoes, BoxLayout.Y_AXIS));
        painelListaAvaliacoes.setOpaque(false);
        painelListaAvaliacoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        atualizarListaAvaliacoes();

        add(rotuloTitulo);
        add(Box.createRigidArea(new Dimension(0, 4)));
        add(rotuloSituacao);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(cartaoFormulario);
        add(Box.createRigidArea(new Dimension(0, 12)));
        add(painelListaAvaliacoes);
    }

    private JPanel construirCartaoFormulario() {
        JPanel cartaoFormulario = new JPanel(new BorderLayout(10, 10));
        cartaoFormulario.setBackground(new Color(26, 27, 34));
        cartaoFormulario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(54, 56, 68), 1),
            new EmptyBorder(14, 16, 14, 16)
        ));
        cartaoFormulario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));
        cartaoFormulario.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel linhaEstrelas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        linhaEstrelas.setOpaque(false);
        JLabel rotuloNota = new JLabel("Sua nota:");
        rotuloNota.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
        rotuloNota.setForeground(TemaCineTrinta.TEXTO_CINZA);
        linhaEstrelas.add(rotuloNota);

        botoesEstrelas.clear();
        for (int s = 1; s <= 5; s++) {
            final int valorEstrela = s;
            JButton botaoEstrela = new JButton("★");
            botaoEstrela.setFont(new Font("SansSerif", Font.BOLD, 20));
            botaoEstrela.setContentAreaFilled(false);
            botaoEstrela.setBorderPainted(false);
            botaoEstrela.setFocusPainted(false);
            botaoEstrela.setCursor(new Cursor(Cursor.HAND_CURSOR));
            botaoEstrela.setBorder(new EmptyBorder(0, 4, 0, 4));
            botaoEstrela.addActionListener(evento -> {
                estrelasSelecionadas = valorEstrela;
                atualizarBotoesEstrelas();
            });
            botoesEstrelas.add(botaoEstrela);
            linhaEstrelas.add(botaoEstrela);
        }
        atualizarBotoesEstrelas();

        // adaptado: campos de instância usados para pré-carregar/atualizar avaliação existente do perfil
        campoComentario = TemaCineTrinta.estilizarCampoTexto(new JTextField());

        botaoPublicar = new BotaoEstilizado(
            "Publicar Avaliação",
            TemaCineTrinta.VERMELHO_MARCA,
            Color.WHITE,
            BotaoEstilizado.TipoIcone.CONFIRMADO
        );
        botaoPublicar.addActionListener(evento -> publicarAvaliacao());

        JPanel linhaEntrada = new JPanel(new BorderLayout(10, 0));
        linhaEntrada.setOpaque(false);
        linhaEntrada.add(campoComentario, BorderLayout.CENTER);
        linhaEntrada.add(botaoPublicar, BorderLayout.EAST);

        cartaoFormulario.add(linhaEstrelas, BorderLayout.NORTH);
        cartaoFormulario.add(linhaEntrada, BorderLayout.CENTER);
        sincronizarFormularioComAvaliacaoExistente();
        return cartaoFormulario;
    }

    // novo: pré-carrega nota, comentário e rótulo do botão caso o perfil ativo já tenha avaliado
    private void sincronizarFormularioComAvaliacaoExistente() {
        Avaliacao existente = perfilAtivo != null
            ? servicoEngajamento.buscarAvaliacaoDoPerfil(midia.getId(), perfilAtivo.getNome())
            : null;
        if (existente != null) {
            estrelasSelecionadas = existente.getEstrelas();
            atualizarBotoesEstrelas();
            if (campoComentario != null) {
                campoComentario.setText(existente.getComentario());
            }
            if (botaoPublicar != null) {
                botaoPublicar.setText("Atualizar Avaliação");
            }
        } else if (botaoPublicar != null) {
            botaoPublicar.setText("Publicar Avaliação");
        }
    }

    // adaptado: suporta publicação inicial ou atualização da avaliação única do perfil (RF03)
    private void publicarAvaliacao() {
        if (perfilAtivo == null || campoComentario == null) {
            return;
        }
        String comentario = campoComentario.getText().trim();
        boolean jaExistia = servicoEngajamento.buscarAvaliacaoDoPerfil(midia.getId(), perfilAtivo.getNome()) != null;
        try {
            servicoEngajamento.registrarAvaliacao(perfilAtivo, midia, estrelasSelecionadas, comentario);
            atualizarRotuloSituacaoAvaliacao();
            sincronizarFormularioComAvaliacaoExistente();
            if (aoAtualizarResumoNota != null) {
                aoAtualizarResumoNota.accept(construirResumoAvaliacoes(midia, servicoEngajamento));
            }
            atualizarListaAvaliacoes();
            if (aoAlterarEstado != null) {
                aoAlterarEstado.run();
            }
            AlertasInterface.exibirInformacao(
                proprietario,
                jaExistia ? "Avaliação Atualizada" : "Avaliação Registrada",
                jaExistia ? "Sua avaliação anterior foi atualizada com sucesso!" : "Sua avaliação foi publicada com sucesso!"
            );
        } catch (ConsumoMinimoInsuficienteException | IllegalArgumentException ex) {
            AlertasInterface.exibirErro(proprietario, "Avaliação Bloqueada", ex.getMessage());
        }
    }

    private void atualizarBotoesEstrelas() {
        for (int i = 0; i < botoesEstrelas.size(); i++) {
            JButton botao = botoesEstrelas.get(i);
            botao.setForeground((i + 1) <= estrelasSelecionadas ? TemaCineTrinta.DOURADO_ESTRELA : new Color(90, 92, 105));
        }
    }

    private void atualizarListaAvaliacoes() {
        painelListaAvaliacoes.removeAll();
        List<Avaliacao> avaliacoes = servicoEngajamento.listarAvaliacoesDaMidia(midia.getId());
        if (avaliacoes.isEmpty()) {
            JLabel vazio = new JLabel("Nenhuma avaliação registrada ainda.");
            vazio.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
            vazio.setForeground(TemaCineTrinta.TEXTO_SUAVE);
            painelListaAvaliacoes.add(vazio);
        } else {
            for (int i = avaliacoes.size() - 1; i >= 0; i--) {
                Avaliacao av = avaliacoes.get(i);
                JPanel linha = new JPanel(new BorderLayout(8, 4));
                linha.setBackground(new Color(24, 25, 32));
                linha.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(46, 48, 58), 1),
                    new EmptyBorder(10, 14, 10, 14)
                ));
                linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
                linha.setAlignmentX(Component.LEFT_ALIGNMENT);

                String estrelas = "★".repeat(av.getEstrelas()) + "☆".repeat(5 - av.getEstrelas());
                JLabel topo = new JLabel(av.getNomePerfilAutor() + "   " + estrelas);
                topo.setFont(TemaCineTrinta.FONTE_MENU_NEGRITO);
                topo.setForeground(TemaCineTrinta.DOURADO_ESTRELA);

                linha.add(topo, BorderLayout.NORTH);
                if (av.getComentario() != null && !av.getComentario().isBlank()) {
                    JTextArea corpo = new JTextArea(av.getComentario());
                    corpo.setEditable(false);
                    corpo.setFocusable(false);
                    corpo.setOpaque(false);
                    corpo.setLineWrap(true);
                    corpo.setWrapStyleWord(true);
                    corpo.setBorder(null);
                    corpo.setFont(TemaCineTrinta.FONTE_MENU_NORMAL);
                    corpo.setForeground(TemaCineTrinta.TEXTO_BRANCO);
                    linha.add(corpo, BorderLayout.CENTER);
                }
                painelListaAvaliacoes.add(linha);
                painelListaAvaliacoes.add(Box.createRigidArea(new Dimension(0, 6)));
            }
        }
        painelListaAvaliacoes.revalidate();
        painelListaAvaliacoes.repaint();
    }
}
