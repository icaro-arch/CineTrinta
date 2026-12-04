// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (RF05 / RF06)
package br.ufc.cinetrinta.player;

import java.util.ArrayList;
import java.util.List;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.exceptions.ClassificacaoIndicativaException;
import br.ufc.cinetrinta.usuarios.Perfil;

// motor de reproducao
// controla a execucao da midia ativa, interrompendo qualquer video anterior automaticamente
// registra o progresso no perfil e avanca episodios em series
public class MotorReproducao {

    private EstadoPlayer estadoAtual = EstadoPlayer.PARADO;
    private Midia midiaEmReproducao;
    private Perfil perfilAtivo;
    private int minutoAtual;
    private int indiceTemporadaAtual;
    private int indiceEpisodioAtual;
    private final List<PlayerListener> listeners = new ArrayList<>();

    // A interface gráfica aciona o motor pela EDT do Swing, sem concorrência direta
    // entre threads
    public void adicionarListener(PlayerListener ouvinte) {
        if (ouvinte != null && !listeners.contains(ouvinte)) {
            listeners.add(ouvinte);
        }
    }

    public void removerListener(PlayerListener ouvinte) {
        listeners.remove(ouvinte);
    }

    // filme
    public void iniciarReproducao(Perfil perfil, Midia midia) throws ClassificacaoIndicativaException {
        iniciarReproducaoInterno(perfil, midia, -1, -1);
    }

    // serie
    public void iniciarReproducao(Perfil perfil, Midia midia, int indiceTemporada, int indiceEpisodio)
            throws ClassificacaoIndicativaException {
        iniciarReproducaoInterno(perfil, midia, Math.max(0, indiceTemporada), Math.max(0, indiceEpisodio));
    }

    private void iniciarReproducaoInterno(Perfil perfil, Midia midia, int temporadaSolicitada, int episodioSolicitado)
            throws ClassificacaoIndicativaException {
        if (perfil == null || midia == null) {
            throw new IllegalArgumentException("Perfil e mídia são obrigatórios para iniciar reprodução.");
        }

        // Substituição automática da sessão anterior (salva progresso e encerra)
        if (midiaEmReproducao != null
                && (estadoAtual == EstadoPlayer.REPRODUZINDO || estadoAtual == EstadoPlayer.PAUSADO)) {
            parar();
        }

        // Validação obrigatória da RN02
        if (!perfil.podeAcessarMidia(midia)) {
            int idade = midia.getClassificacao() != null ? midia.getClassificacao().getIdadeMinima() : 18;
            throw new ClassificacaoIndicativaException(
                    "Reprodução bloqueada (RN02): o perfil infantil \"" + perfil.getNome()
                            + "\" não tem permissão para assistir \"" + midia.getTitulo()
                            + "\" (Classificação " + idade + "+).");
        }

        this.perfilAtivo = perfil;
        this.midiaEmReproducao = midia;
        this.indiceTemporadaAtual = 0;
        this.indiceEpisodioAtual = 0;
        this.minutoAtual = 0;

        int minutosSalvos = perfil.getMinutosAssistidos(midia.getId());

        if (midia instanceof Serie serie && !serie.getTemporadas().isEmpty()) {
            if (temporadaSolicitada >= 0 && episodioSolicitado >= 0) {
                posicionarEpisodioSeguro(serie, temporadaSolicitada, episodioSolicitado);
                int inicioEpisodioAcumulado = calcularMinutosAnteriores(serie, this.indiceTemporadaAtual,
                        this.indiceEpisodioAtual);
                int duracaoEpisodio = getDuracaoSessaoAtual();
                int deslocamentoMinutos = minutosSalvos - inicioEpisodioAcumulado;
                if (deslocamentoMinutos > 0 && deslocamentoMinutos < duracaoEpisodio) {
                    this.minutoAtual = deslocamentoMinutos;
                } else {
                    this.minutoAtual = 0;
                }
            } else {
                retomarSeriePorMinutos(serie, minutosSalvos);
            }
        } else {
            int duracao = Math.max(1, midia.getDuracaoTotalMinutos());
            this.minutoAtual = (minutosSalvos > 0 && minutosSalvos < duracao) ? minutosSalvos : 0;
        }

        midia.incrementarVisualizacoes();
        this.estadoAtual = EstadoPlayer.REPRODUZINDO;

        notificarEstado();
        notificarProgresso();
    }

    public void pausar() {
        if (midiaEmReproducao == null || estadoAtual != EstadoPlayer.REPRODUZINDO) {
            return;
        }
        salvarProgressoNoPerfil();
        this.estadoAtual = EstadoPlayer.PAUSADO;
        notificarEstado();
    }

    public void retomar() {
        if (midiaEmReproducao == null || estadoAtual != EstadoPlayer.PAUSADO) {
            return;
        }
        this.estadoAtual = EstadoPlayer.REPRODUZINDO;
        notificarEstado();
    }

    /**
     * Reinicia a reprodução da sessão atual (filme/documentário ou episódio atual)
     * a partir do minuto 0,
     * independentemente de a mídia já ter alcançado 100% no histórico do perfil.
     */
    public void reiniciarDoInicio() {
        if (midiaEmReproducao == null || perfilAtivo == null) {
            return;
        }
        this.minutoAtual = 0;
        this.estadoAtual = EstadoPlayer.REPRODUZINDO;
        notificarEstado();
        notificarProgresso();
    }

    public void avancar(int minutos) {
        if (midiaEmReproducao == null || estadoAtual == EstadoPlayer.PARADO) {
            return;
        }
        int duracao = getDuracaoSessaoAtual();
        this.minutoAtual = Math.min(duracao, Math.max(0, this.minutoAtual + Math.max(0, minutos)));
        salvarProgressoNoPerfil();
        notificarProgresso();
    }

    public void retroceder(int minutos) {
        if (midiaEmReproducao == null || estadoAtual == EstadoPlayer.PARADO) {
            return;
        }
        this.minutoAtual = Math.max(0, this.minutoAtual - Math.max(0, minutos));
        salvarProgressoNoPerfil();
        notificarProgresso();
    }

    public void definirMinutoAtual(int minuto) {
        if (midiaEmReproducao == null || estadoAtual == EstadoPlayer.PARADO) {
            return;
        }
        int duracao = getDuracaoSessaoAtual();
        this.minutoAtual = Math.max(0, Math.min(duracao, minuto));
        salvarProgressoNoPerfil();
        notificarProgresso();
    }

    public void selecionarEpisodio(int indiceTemporada, int indiceEpisodio) {
        if (!(midiaEmReproducao instanceof Serie serie) || serie.getTemporadas().isEmpty()) {
            return;
        }
        posicionarEpisodioSeguro(serie, indiceTemporada, indiceEpisodio);
        this.minutoAtual = 0;
        this.estadoAtual = EstadoPlayer.REPRODUZINDO;
        salvarProgressoNoPerfil();
        Episodio ep = getEpisodioAtual();
        if (ep != null) {
            notificarEpisodioAvancado(formatarNomeEpisodio(getTemporadaAtual(), ep));
        }
        notificarEstado();
        notificarProgresso();
    }

    public void parar() {
        if (midiaEmReproducao == null) {
            this.estadoAtual = EstadoPlayer.PARADO;
            return;
        }
        salvarProgressoNoPerfil();
        this.estadoAtual = EstadoPlayer.PARADO;
        notificarEstado();
    }

    public void finalizar() {
        if (midiaEmReproducao == null) {
            return;
        }
        this.minutoAtual = getDuracaoSessaoAtual();
        salvarProgressoNoPerfil();
        this.estadoAtual = EstadoPlayer.FINALIZADO;
        notificarEstado();

        if (midiaEmReproducao instanceof Serie serie && avancarParaProximoEpisodio(serie)) {
            this.minutoAtual = 0;
            this.estadoAtual = EstadoPlayer.REPRODUZINDO;
            Episodio novoEp = getEpisodioAtual();
            String nomeEp = novoEp != null
                    ? formatarNomeEpisodio(getTemporadaAtual(), novoEp)
                    : "Próximo Episódio";
            notificarEpisodioAvancado(nomeEp);
            notificarEstado();
            notificarProgresso();
        }
    }

    private void salvarProgressoNoPerfil() {
        if (perfilAtivo == null || midiaEmReproducao == null) {
            return;
        }
        int totalAcumulado = minutoAtual;
        if (midiaEmReproducao instanceof Serie serie && !serie.getTemporadas().isEmpty()) {
            totalAcumulado = calcularMinutosAnteriores(serie, indiceTemporadaAtual, indiceEpisodioAtual) + minutoAtual;
        }
        perfilAtivo.registrarProgresso(midiaEmReproducao.getId(), totalAcumulado);
    }

    private void retomarSeriePorMinutos(Serie serie, int minutosSalvos) {
        int totalSerie = serie.getDuracaoTotalMinutos();
        if (minutosSalvos <= 0 || minutosSalvos >= totalSerie) {
            posicionarPrimeiroEpisodioDisponivel(serie);
            this.minutoAtual = 0;
            return;
        }
        int restante = minutosSalvos;
        List<Temporada> temporadas = serie.getTemporadas();
        for (int t = 0; t < temporadas.size(); t++) {
            List<Episodio> episodios = temporadas.get(t).getEpisodios();
            for (int e = 0; e < episodios.size(); e++) {
                int duracaoEp = Math.max(1, episodios.get(e).getDuracaoMinutos());
                if (restante < duracaoEp) {
                    this.indiceTemporadaAtual = t;
                    this.indiceEpisodioAtual = e;
                    this.minutoAtual = restante;
                    return;
                }
                restante -= duracaoEp;
            }
        }
        posicionarPrimeiroEpisodioDisponivel(serie);
        this.minutoAtual = 0;
    }

    private void posicionarPrimeiroEpisodioDisponivel(Serie serie) {
        List<Temporada> temporadas = serie.getTemporadas();
        for (int t = 0; t < temporadas.size(); t++) {
            if (!temporadas.get(t).getEpisodios().isEmpty()) {
                this.indiceTemporadaAtual = t;
                this.indiceEpisodioAtual = 0;
                return;
            }
        }
        this.indiceTemporadaAtual = 0;
        this.indiceEpisodioAtual = 0;
    }

    private void posicionarEpisodioSeguro(Serie serie, int indiceTemporada, int indiceEpisodio) {
        List<Temporada> temporadas = serie.getTemporadas();
        if (temporadas.isEmpty()) {
            this.indiceTemporadaAtual = 0;
            this.indiceEpisodioAtual = 0;
            return;
        }
        int t = Math.max(0, Math.min(temporadas.size() - 1, indiceTemporada));
        List<Episodio> episodios = temporadas.get(t).getEpisodios();
        if (episodios.isEmpty()) {
            posicionarPrimeiroEpisodioDisponivel(serie);
            return;
        }
        int e = Math.max(0, Math.min(episodios.size() - 1, indiceEpisodio));
        this.indiceTemporadaAtual = t;
        this.indiceEpisodioAtual = e;
    }

    public static int calcularMinutosAnteriores(Serie serie, int indiceTemporadaAlvo, int indiceEpisodioAlvo) {
        if (serie == null) {
            return 0;
        }
        int soma = 0;
        List<Temporada> temporadas = serie.getTemporadas();
        for (int t = 0; t < temporadas.size() && t <= indiceTemporadaAlvo; t++) {
            List<Episodio> episodios = temporadas.get(t).getEpisodios();
            for (int e = 0; e < episodios.size(); e++) {
                if (t == indiceTemporadaAlvo && e >= indiceEpisodioAlvo) {
                    break;
                }
                soma += Math.max(1, episodios.get(e).getDuracaoMinutos());
            }
        }
        return soma;
    }

    private boolean avancarParaProximoEpisodio(Serie serie) {
        int[] proximo = encontrarProximoEpisodio(serie);
        if (proximo == null) {
            return false;
        }
        indiceTemporadaAtual = proximo[0];
        indiceEpisodioAtual = proximo[1];
        return true;
    }

    public boolean temProximoEpisodio() {
        return obterIndicesProximoEpisodio() != null;
    }

    public int[] obterIndicesProximoEpisodio() {
        if (!(midiaEmReproducao instanceof Serie serie)) {
            return null;
        }
        return encontrarProximoEpisodio(serie);
    }

    private int[] encontrarProximoEpisodio(Serie serie) {
        List<Temporada> temporadas = serie.getTemporadas();
        if (temporadas.isEmpty() || indiceTemporadaAtual < 0 || indiceTemporadaAtual >= temporadas.size()) {
            return null;
        }
        if (indiceEpisodioAtual + 1 < temporadas.get(indiceTemporadaAtual).getEpisodios().size()) {
            return new int[] { indiceTemporadaAtual, indiceEpisodioAtual + 1 };
        }
        for (int proximaTemporada = indiceTemporadaAtual + 1; proximaTemporada < temporadas
                .size(); proximaTemporada++) {
            if (!temporadas.get(proximaTemporada).getEpisodios().isEmpty()) {
                return new int[] { proximaTemporada, 0 };
            }
        }
        return null;
    }

    public Temporada getTemporadaAtual() {
        if (!(midiaEmReproducao instanceof Serie serie)) {
            return null;
        }
        List<Temporada> temporadas = serie.getTemporadas();
        if (indiceTemporadaAtual >= 0 && indiceTemporadaAtual < temporadas.size()) {
            return temporadas.get(indiceTemporadaAtual);
        }
        return null;
    }

    public Episodio getEpisodioAtual() {
        Temporada temp = getTemporadaAtual();
        if (temp == null) {
            return null;
        }
        List<Episodio> episodios = temp.getEpisodios();
        if (indiceEpisodioAtual >= 0 && indiceEpisodioAtual < episodios.size()) {
            return episodios.get(indiceEpisodioAtual);
        }
        return null;
    }

    public int getDuracaoSessaoAtual() {
        if (midiaEmReproducao == null) {
            return 1;
        }
        Episodio ep = getEpisodioAtual();
        if (ep != null) {
            return Math.max(1, ep.getDuracaoMinutos());
        }
        return Math.max(1, midiaEmReproducao.getDuracaoTotalMinutos());
    }

    private String formatarNomeEpisodio(Temporada temp, Episodio ep) {
        int numeroTemp = temp != null ? temp.getNumeroTemporada() : (indiceTemporadaAtual + 1);
        return "T" + numeroTemp + ":E" + ep.getNumeroEpisodio() + " - " + ep.getTitulo();
    }

    private void notificarEstado() {
        List<PlayerListener> copiaOuvintes = new ArrayList<>(listeners);
        for (PlayerListener ouvinte : copiaOuvintes) {
            ouvinte.onEstadoAlterado(estadoAtual, midiaEmReproducao);
        }
    }

    private void notificarProgresso() {
        int duracao = getDuracaoSessaoAtual();
        List<PlayerListener> copiaOuvintes = new ArrayList<>(listeners);
        for (PlayerListener ouvinte : copiaOuvintes) {
            ouvinte.onProgressoAtualizado(minutoAtual, duracao);
        }
    }

    private void notificarEpisodioAvancado(String nomeProximo) {
        List<PlayerListener> copiaOuvintes = new ArrayList<>(listeners);
        for (PlayerListener ouvinte : copiaOuvintes) {
            ouvinte.onEpisodioAvancado(nomeProximo);
        }
    }

    public EstadoPlayer getEstadoAtual() {
        return estadoAtual;
    }

    public Midia getMidiaEmReproducao() {
        return midiaEmReproducao;
    }

    public int getMinutoAtual() {
        return minutoAtual;
    }

    public int getIndiceTemporadaAtual() {
        return indiceTemporadaAtual;
    }

    public int getIndiceEpisodioAtual() {
        return indiceEpisodioAtual;
    }
}