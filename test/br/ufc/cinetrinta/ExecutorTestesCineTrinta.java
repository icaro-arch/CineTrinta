package br.ufc.cinetrinta;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.RepositorioCatalogo;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.engajamento.Avaliacao;
import br.ufc.cinetrinta.engajamento.GeradorRelatorios;
import br.ufc.cinetrinta.engajamento.ServicoAvaliacaoEFavoritos;
import br.ufc.cinetrinta.exceptions.ClassificacaoIndicativaException;
import br.ufc.cinetrinta.exceptions.ConsumoMinimoInsuficienteException;
import br.ufc.cinetrinta.exceptions.FavoritoDuplicadoException;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.persistencia.DadosSistemaDTO;
import br.ufc.cinetrinta.persistencia.PersistenciaArquivoTexto;
import br.ufc.cinetrinta.player.EstadoPlayer;
import br.ufc.cinetrinta.player.MotorReproducao;
import br.ufc.cinetrinta.player.PlayerListener;
import br.ufc.cinetrinta.ui.reprodutor.AuxiliarArquivoMidia;
import br.ufc.cinetrinta.ui.reprodutor.MotorVlcEmbutido;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.GerenciadorUsuarios;
import br.ufc.cinetrinta.usuarios.PerfilAdulto;
import br.ufc.cinetrinta.usuarios.PerfilInfantil;
import br.ufc.cinetrinta.usuarios.TipoPlano;

public class ExecutorTestesCineTrinta {

    private static int aprovados = 0;

    public static void main(String[] args) throws Exception {
        testarCatalogoRF01();
        testarUsuariosRN01eRN02();
        testarEngajamentoRN03eRelatorios();
        testarPersistenciaRF04();
        testarMotorReproducaoRF06();
        testarSondaDuracaoMp4();
        testarMotorVlcPortatil();
        System.out.println("ALL_TESTS_PASSED=" + aprovados);
    }

    private static void garantirVerdadeiro(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError("FALHA NA ASSERÇÃO: " + mensagem);
        }
        aprovados++;
    }

    private static void garantirIgual(Object esperado, Object atual, String mensagem) {
        if (esperado == null ? atual != null : !esperado.equals(atual)) {
            throw new AssertionError("FALHA NA ASSERÇÃO [" + mensagem + "]: esperado=" + esperado + " atual=" + atual);
        }
        aprovados++;
    }

    private static void testarCatalogoRF01() {
        RepositorioCatalogo repositorio = new RepositorioCatalogo();
        Filme f1 = new Filme("F1", "Matrix Java", "Sinopse", Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.QUATORZE_ANOS, 1999, "", "", "Wachowski", 136);
        Documentario d1 = new Documentario("D1", "JVM Inside", "Doc", Genero.DOCUMENTARIO, ClassificacaoIndicativa.LIVRE, 2025, "", "", "Bytecode", 88);
        Serie s1 = new Serie("S1", "Swing Saga", "Serie", Genero.DRAMA, ClassificacaoIndicativa.DOZE_ANOS, 2026, "", "", "Gosling");
        Temporada t1 = new Temporada(1);
        t1.adicionarEpisodio(new Episodio(1, "Ep 1", "Resumo 1", 40, ""));
        t1.adicionarEpisodio(new Episodio(2, "Ep 2", "Resumo 2", 45, ""));
        Temporada t2 = new Temporada(2);
        t2.adicionarEpisodio(new Episodio(1, "Ep 3", "Resumo 3", 50, ""));
        s1.adicionarTemporada(t1);
        s1.adicionarTemporada(t2);

        repositorio.cadastrarMidia(f1);
        repositorio.cadastrarMidia(d1);
        repositorio.cadastrarMidia(s1);

        garantirIgual(3, repositorio.listarTodas().size(), "listarTodas");
        garantirIgual(135, s1.getDuracaoTotalMinutos(), "duração total série");
        garantirIgual(3, s1.getQuantidadeTotalEpisodios(), "quantidade episódios série");
        garantirIgual("Documentário", d1.getTipoMidia(), "tipoMidia documentário");
        garantirIgual(1, repositorio.buscarPorTitulo("matrix").size(), "buscarPorTitulo");
        garantirIgual(1, repositorio.filtrarPorGenero(Genero.DOCUMENTARIO).size(), "filtrarPorGenero");
        garantirIgual(1, repositorio.filtrarPorAno(2026).size(), "filtrarPorAno");

        Filme f1Atualizado = new Filme("F1", "Matrix Reloaded", "Nova", Genero.ACAO, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2003, "", "", "Wachowski", 138);
        f1.setTotalVisualizacoes(50);
        garantirVerdadeiro(repositorio.atualizarMidia("F1", f1Atualizado), "atualizarMidia");
        garantirIgual(50, repositorio.buscarPorId("F1").getTotalVisualizacoes(), "atualizarMidia preserva visualizações");
        garantirVerdadeiro(repositorio.removerMidia("D1"), "removerMidia");
        garantirIgual(null, repositorio.buscarPorId("D1"), "item removido é nulo");
    }

    private static void testarUsuariosRN01eRN02() throws Exception {
        GerenciadorUsuarios usuarios = new GerenciadorUsuarios();
        ContaAssinante basica = new ContaAssinante("Ana@UFC.br", "123", "Ana", TipoPlano.BASICO);
        garantirVerdadeiro(usuarios.cadastrarConta(basica), "cadastrarConta");
        garantirVerdadeiro(!usuarios.cadastrarConta(new ContaAssinante("ana@ufc.br", "456", "Outra", TipoPlano.PADRAO)), "rejeita e-mail duplicado");
        garantirIgual(basica, usuarios.autenticar("ana@ufc.br", "123"), "autenticação sem diferenciar maiúsculas");
        garantirIgual(null, usuarios.autenticar("ana@ufc.br", "errada"), "autenticação senha errada");

        basica.adicionarPerfil(new PerfilAdulto("Ana"));
        boolean rn01Disparada = false;
        try {
            basica.adicionarPerfil(new PerfilInfantil("Kids"));
        } catch (LimitePerfisExcedidoException ex) {
            rn01Disparada = true;
        }
        garantirVerdadeiro(rn01Disparada, "RN01 BASICO bloqueia 2º perfil");
        garantirVerdadeiro(basica.removerPerfil("Ana"), "removerPerfil libera vaga");
        basica.adicionarPerfil(new PerfilInfantil("Kids"));
        garantirIgual(1, basica.getPerfis().size(), "novo perfil adicionado após remoção");

        PerfilInfantil kids = (PerfilInfantil) basica.buscarPerfil("Kids");
        PerfilAdulto adulto = new PerfilAdulto("Adulto");
        Filme livre = new Filme("L", "Livre", "", Genero.ANIMACAO, ClassificacaoIndicativa.LIVRE, 2020, "", "", "Dir", 90);
        Filme doze = new Filme("12", "Doze", "", Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2020, "", "", "Dir", 90);
        Filme quatorze = new Filme("14", "Quatorze", "", Genero.TERROR, ClassificacaoIndicativa.QUATORZE_ANOS, 2020, "", "", "Dir", 90);

        garantirVerdadeiro(kids.podeAcessarMidia(livre), "Kids acessa LIVRE");
        garantirVerdadeiro(kids.podeAcessarMidia(doze), "Kids acessa 12+");
        garantirVerdadeiro(!kids.podeAcessarMidia(quatorze), "Kids bloqueado em 14+");
        garantirVerdadeiro(adulto.podeAcessarMidia(quatorze), "Adulto acessa 14+");

        boolean rn02Disparada = false;
        try {
            usuarios.validarAcessoEtario(kids, quatorze);
        } catch (ClassificacaoIndicativaException ex) {
            rn02Disparada = true;
        }
        garantirVerdadeiro(rn02Disparada, "GerenciadorUsuarios lança ClassificacaoIndicativaException");
    }

    private static void testarEngajamentoRN03eRelatorios() throws Exception {
        ServicoAvaliacaoEFavoritos servico = new ServicoAvaliacaoEFavoritos();
        PerfilAdulto perfil = new PerfilAdulto("Icaro");
        Filme filme = new Filme("M1", "Obra", "", Genero.DRAMA, ClassificacaoIndicativa.DOZE_ANOS, 2025, "", "", "Dir", 100);
        filme.setTotalVisualizacoes(120);

        servico.adicionarAosFavoritos(perfil, filme);
        boolean favoritoDuplicado = false;
        try {
            Filme copiaMesmoId = new Filme("M1", "Obra", "", Genero.DRAMA, ClassificacaoIndicativa.DOZE_ANOS, 2025, "", "", "Dir", 100);
            servico.adicionarAosFavoritos(perfil, copiaMesmoId);
        } catch (FavoritoDuplicadoException ex) {
            favoritoDuplicado = true;
        }
        garantirVerdadeiro(favoritoDuplicado, "RN03 lança FavoritoDuplicadoException");
        servico.removerDosFavoritos(perfil, filme);
        servico.adicionarAosFavoritos(perfil, filme);

        perfil.registrarProgresso("M1", 19);
        boolean consumoInsuficiente = false;
        try {
            servico.registrarAvaliacao(perfil, filme, 5, "Muito bom");
        } catch (ConsumoMinimoInsuficienteException ex) {
            consumoInsuficiente = true;
        }
        garantirVerdadeiro(consumoInsuficiente, "RN03 bloqueia avaliação com 19/100 min");

        perfil.registrarProgresso("M1", 20);
        servico.registrarAvaliacao(perfil, filme, 5, "Excelente!");
        servico.registrarAvaliacao(perfil, filme, 4, "Bom!");
        garantirIgual(4.5, filme.getMediaAvaliacoes(), "média recalculada para 4.5");

        boolean notaInvalida = false;
        try {
            new Avaliacao("M1", "Icaro", 6, "Invalido");
        } catch (IllegalArgumentException ex) {
            notaInvalida = true;
        }
        garantirVerdadeiro(notaInvalida, "Avaliacao rejeita >5 estrelas");

        GeradorRelatorios relatorios = new GeradorRelatorios();
        List<Midia> catalogo = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Filme item = new Filme("X" + i, "T" + i, "", Genero.ACAO, ClassificacaoIndicativa.LIVRE, 2024, "", "", "D", 90);
            item.setTotalVisualizacoes(i * 10);
            catalogo.add(item);
        }
        List<Midia> top10 = relatorios.gerarTop10MaisAssistidos(catalogo);
        garantirIgual(10, top10.size(), "tamanho Top 10");
        garantirIgual("X12", top10.get(0).getId(), "Top 10 ordenado desc");

        Map<Genero, Integer> porGenero = relatorios.gerarConsumoPorGenero(catalogo);
        garantirIgual(780, porGenero.get(Genero.ACAO), "soma consumo por gênero");

        String financeiro = relatorios.gerarRelatorioFinanceiro(List.of(
            new ContaAssinante("a@a.com", "1", "A", TipoPlano.BASICO),
            new ContaAssinante("b@b.com", "1", "B", TipoPlano.PREMIUM)
        ));
        garantirVerdadeiro(financeiro.contains("79.80"), "relatório financeiro soma 19.90 + 59.90 = 79.80");
    }

    private static void testarPersistenciaRF04() throws Exception {
        Path pastaTemp = Files.createTempDirectory("cinetrinta_teste_");
        PersistenciaArquivoTexto persistencia = new PersistenciaArquivoTexto();

        DadosSistemaDTO vazio = persistencia.carregarDados(pastaTemp.resolve("nao_existe").toString());
        garantirIgual(0, vazio.getCatalogo().size(), "carga inicial vazia");

        Filme filme = new Filme("F-1", "Teste;Especial", "Linha 1\nLinha 2; 100%", Genero.COMEDIA, ClassificacaoIndicativa.DEZ_ANOS, 2024, "poster.png", "video.mp4", "Dir;1", 95);
        filme.setTotalVisualizacoes(42);
        Documentario doc = new Documentario("D-1", "Doc", "Sinopse", Genero.DOCUMENTARIO, ClassificacaoIndicativa.LIVRE, 2025, "", "", "Tema;X", 70);
        Serie serie = new Serie("S-1", "Serie", "Sinopse", Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2026, "", "", "Criador");
        Temporada temp = new Temporada(1);
        temp.adicionarEpisodio(new Episodio(1, "Ep;1", "Resumo\nEp", 44, "ep1.mp4"));
        serie.adicionarTemporada(temp);

        ContaAssinante conta = new ContaAssinante("u@ufc.br", "pass;1", "Usuario Teste", TipoPlano.PADRAO);
        PerfilAdulto pa = new PerfilAdulto("Adulto");
        pa.getMinhaListaFavoritos().add(filme);
        pa.registrarProgresso("F-1", 55);
        PerfilInfantil pi = new PerfilInfantil("Kids");
        conta.adicionarPerfil(pa);
        conta.adicionarPerfil(pi);

        Avaliacao av = new Avaliacao("F-1", "Adulto", 5, "Muito bom; recomendo 100%\nNota 10");

        persistencia.salvarDados(new DadosSistemaDTO(List.of(filme, doc, serie), List.of(conta), List.of(av)), pastaTemp.toString());
        DadosSistemaDTO carregado = persistencia.carregarDados(pastaTemp.toString());

        garantirIgual(3, carregado.getCatalogo().size(), "carregou 3 mídias");
        garantirIgual("Teste;Especial", carregado.getCatalogo().get(0).getTitulo(), "ponto e vírgula restaurado");
        garantirIgual("Linha 1\nLinha 2; 100%", carregado.getCatalogo().get(0).getSinopse(), "quebra de linha e % restaurados");
        garantirVerdadeiro(carregado.getCatalogo().get(1) instanceof Documentario, "Documentario restaurado");
        garantirVerdadeiro(carregado.getCatalogo().get(2) instanceof Serie, "Serie restaurada");
        garantirIgual(1, ((Serie) carregado.getCatalogo().get(2)).getQuantidadeTotalEpisodios(), "episódios restaurados");
        garantirIgual(1, carregado.getContas().size(), "conta restaurada");
        garantirIgual(2, carregado.getContas().get(0).getPerfis().size(), "perfis restaurados");
        garantirVerdadeiro(carregado.getContas().get(0).buscarPerfil("Kids").isInfantil(), "perfil infantil restaurado");
        garantirIgual(1, carregado.getContas().get(0).buscarPerfil("Adulto").getMinhaListaFavoritos().size(), "favoritos restaurados");
        garantirIgual(55, carregado.getContas().get(0).buscarPerfil("Adulto").getMinutosAssistidos("F-1"), "histórico restaurado");
        garantirIgual(1, carregado.getAvaliacoes().size(), "avaliações restauradas");
        garantirIgual(5.0, carregado.getCatalogo().get(0).getMediaAvaliacoes(), "média sincronizada ao carregar");

        Filme fEsc = new Filme("F-ESC", "Titulo %3B %0A %25", "Desc; %25 %0D\nFim", Genero.DRAMA, ClassificacaoIndicativa.LIVRE, 2025, "", "", "Dir", 90);
        Avaliacao avEsc = new Avaliacao("F-ESC", "User", 4, "Nota %3B com ; e \n %2525");
        Path pastaEsc = Files.createTempDirectory("cinetrinta_esc_");
        persistencia.salvarDados(new DadosSistemaDTO(List.of(fEsc), List.of(), List.of(avEsc)), pastaEsc.toString());
        DadosSistemaDTO carregadoEsc = persistencia.carregarDados(pastaEsc.toString());
        garantirIgual("Titulo %3B %0A %25", carregadoEsc.getCatalogo().get(0).getTitulo(), "tokens literais no título");
        garantirIgual("Desc; %25 %0D\nFim", carregadoEsc.getCatalogo().get(0).getSinopse(), "tokens literais na sinopse");
        garantirIgual("Nota %3B com ; e \n %2525", carregadoEsc.getAvaliacoes().get(0).getComentario(), "tokens literais no comentário");
    }

    private static void testarMotorReproducaoRF06() throws Exception {
        MotorReproducao motor = new MotorReproducao();
        List<String> eventos = new ArrayList<>();
        motor.adicionarListener(new PlayerListener() {
            @Override
            public void onEstadoAlterado(EstadoPlayer novoEstado, Midia midiaAtual) {
                eventos.add("ESTADO:" + novoEstado + ":" + midiaAtual.getId());
            }

            @Override
            public void onProgressoAtualizado(int minutoAtual, int duracaoTotal) {
                eventos.add("PROG:" + minutoAtual + "/" + duracaoTotal);
            }

            @Override
            public void onEpisodioAvancado(String nomeProximoEpisodio) {
                eventos.add("PROX:" + nomeProximoEpisodio);
            }
        });

        PerfilAdulto adulto = new PerfilAdulto("Icaro");
        PerfilInfantil kids = new PerfilInfantil("Kids");
        Filme f1 = new Filme("F1", "Filme 1", "", Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2025, "", "", "Dir", 100);
        Filme f2 = new Filme("F2", "Filme 18+", "", Genero.TERROR, ClassificacaoIndicativa.DEZOITO_ANOS, 2025, "", "", "Dir", 90);

        motor.iniciarReproducao(adulto, f1);
        garantirIgual(EstadoPlayer.REPRODUZINDO, motor.getEstadoAtual(), "iniciou REPRODUZINDO");
        garantirIgual(1, f1.getTotalVisualizacoes(), "visualizações incrementadas");
        motor.avancar(35);
        garantirIgual(35, motor.getMinutoAtual(), "avançou 35 min");
        motor.retroceder(10);
        garantirIgual(25, motor.getMinutoAtual(), "retrocedeu 10 min");

        motor.iniciarReproducao(adulto, f2);
        garantirIgual(25, adulto.getMinutosAssistidos("F1"), "troca de sessão salvou F1");
        garantirIgual("F2", motor.getMidiaEmReproducao().getId(), "trocou para F2");
        motor.pausar();
        garantirIgual(EstadoPlayer.PAUSADO, motor.getEstadoAtual(), "pausado");
        motor.retomar();
        garantirIgual(EstadoPlayer.REPRODUZINDO, motor.getEstadoAtual(), "retomado");
        motor.parar();
        garantirIgual(EstadoPlayer.PARADO, motor.getEstadoAtual(), "parado");

        motor.iniciarReproducao(adulto, f1);
        garantirIgual(25, motor.getMinutoAtual(), "retomou em 25 min");

        boolean bloqueado = false;
        try {
            motor.iniciarReproducao(kids, f2);
        } catch (ClassificacaoIndicativaException ex) {
            bloqueado = true;
        }
        garantirVerdadeiro(bloqueado, "MotorReproducao aplica RN02");

        Serie serie = new Serie("S1", "Serie Teste", "", Genero.DRAMA, ClassificacaoIndicativa.LIVRE, 2026, "", "", "Criador");
        Temporada t1 = new Temporada(1);
        t1.adicionarEpisodio(new Episodio(1, "Piloto", "", 40, ""));
        t1.adicionarEpisodio(new Episodio(2, "Segundo", "", 45, ""));
        Temporada t2 = new Temporada(2);
        t2.adicionarEpisodio(new Episodio(1, "Retorno", "", 50, ""));
        serie.adicionarTemporada(t1);
        serie.adicionarTemporada(t2);

        motor.iniciarReproducao(adulto, serie);
        garantirIgual(0, motor.getIndiceTemporadaAtual(), "início T1");
        garantirIgual(0, motor.getIndiceEpisodioAtual(), "início E1");
        motor.finalizar();
        garantirIgual(0, motor.getIndiceTemporadaAtual(), "avançou T1");
        garantirIgual(1, motor.getIndiceEpisodioAtual(), "avançou E2");
        garantirIgual(EstadoPlayer.REPRODUZINDO, motor.getEstadoAtual(), "reprodução automática próximo ep");
        motor.finalizar();
        garantirIgual(1, motor.getIndiceTemporadaAtual(), "cruzou para T2");
        garantirIgual(0, motor.getIndiceEpisodioAtual(), "reiniciou em E1");
        motor.finalizar();
        garantirIgual(EstadoPlayer.FINALIZADO, motor.getEstadoAtual(), "finalizou último episódio");
        garantirVerdadeiro(eventos.stream().anyMatch(e -> e.startsWith("PROX:T2:E1")), "PlayerListener notificado");

        motor.iniciarReproducao(adulto, serie, 0, 0);
        garantirIgual(0, motor.getIndiceTemporadaAtual(), "T1 explícita");
        garantirIgual(0, motor.getIndiceEpisodioAtual(), "E1 explícito sobrepõe T1:E2");
        garantirIgual(0, motor.getMinutoAtual(), "E1 inicia no minuto 0");

        Serie serieVaziaT1 = new Serie("S-EMPTY", "Vazia T1", "", Genero.COMEDIA, ClassificacaoIndicativa.LIVRE, 2026, "", "", "C");
        serieVaziaT1.adicionarTemporada(new Temporada(1));
        Temporada t2NaoVazia = new Temporada(2);
        t2NaoVazia.adicionarEpisodio(new Episodio(1, "T2 Ep 1", "", 33, ""));
        serieVaziaT1.adicionarTemporada(t2NaoVazia);
        motor.iniciarReproducao(adulto, serieVaziaT1);
        garantirIgual(1, motor.getIndiceTemporadaAtual(), "pula temporada 1 vazia para temporada 2");
        garantirIgual(33, motor.getDuracaoSessaoAtual(), "obtém duração real 33");
    }

    private static void testarSondaDuracaoMp4() throws Exception {
        Path mp4Falso = Files.createTempFile("cinetrinta_vazio_", ".mp4");
        garantirVerdadeiro(AuxiliarArquivoMidia.resolverArquivoLocalExistente(mp4Falso.toString()) != null, "arquivo mp4 local existente resolvido");
        garantirVerdadeiro(AuxiliarArquivoMidia.resolverArquivoLocalExistente("cinetrinta://demo") == null, "esquema sintético ignorado");
        garantirIgual(OptionalInt.empty(), AuxiliarArquivoMidia.detectarDuracaoMp4Minutos(mp4Falso), "mp4 de 0 bytes possui duração vazia");
        Files.deleteIfExists(mp4Falso);

        ByteBuffer buf = ByteBuffer.allocate(72);
        buf.putInt(20);
        buf.put("ftyp".getBytes(StandardCharsets.US_ASCII));
        buf.put("isom".getBytes(StandardCharsets.US_ASCII));
        buf.putInt(512);
        buf.put("isom".getBytes(StandardCharsets.US_ASCII));
        buf.putInt(40);
        buf.put("moov".getBytes(StandardCharsets.US_ASCII));
        buf.putInt(32);
        buf.put("mvhd".getBytes(StandardCharsets.US_ASCII));
        buf.putInt(0);
        buf.putInt(0);
        buf.putInt(0);
        buf.putInt(1000);
        buf.putInt(150_000);
        buf.putInt(0);
        buf.putInt(12);
        buf.put("free".getBytes(StandardCharsets.US_ASCII));
        buf.putInt(0);

        Path mp4Sintetico = Files.createTempFile("cinetrinta_sint_", ".mp4");
        Files.write(mp4Sintetico, buf.array());
        garantirIgual(OptionalInt.of(3), AuxiliarArquivoMidia.detectarDuracaoMp4Minutos(mp4Sintetico), "sonda MP4 retorna 3 min");
        Files.deleteIfExists(mp4Sintetico);
    }

    private static void testarMotorVlcPortatil() throws Exception {
        Path caminhoZip = Paths.get("lib", "vlc-lite.zip");
        garantirVerdadeiro(Files.isRegularFile(caminhoZip), "pacote portátil lib/vlc-lite.zip existe");

        Path diretorioExecucao = Paths.get("lib", ".vlc-runtime");
        if (Files.exists(diretorioExecucao)) {
            try (var caminhada = Files.walk(diretorioExecucao)) {
                caminhada.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (Exception ignorado) {
                    }
                });
            }
        }

        garantirVerdadeiro(MotorVlcEmbutido.estaDisponivel(), "MotorVlcEmbutido descobre VLC portátil");
        garantirVerdadeiro(MotorVlcEmbutido.estaUsandoPacotePortatil(), "MotorVlcEmbutido usa pacote lib/vlc-lite.zip");
        garantirVerdadeiro(Files.isRegularFile(diretorioExecucao.resolve("libvlc.dll")), "libvlc.dll extraída existe");
        garantirVerdadeiro(Files.isRegularFile(diretorioExecucao.resolve("libvlccore.dll")), "libvlccore.dll extraída existe");
        garantirVerdadeiro(Files.isRegularFile(diretorioExecucao.resolve("plugins").resolve("plugins.dat")), "plugins.dat extraído existe");

        Path pastaVideos = Paths.get(System.getProperty("user.home"), "Videos");
        Path amostraMp4 = null;
        if (Files.isDirectory(pastaVideos)) {
            try (var caminhada = Files.walk(pastaVideos, 2)) {
                amostraMp4 = caminhada.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".mp4"))
                    .filter(p -> {
                        try {
                            return Files.size(p) > 10_240L;
                        } catch (Exception ex) {
                            return false;
                        }
                    })
                    .findFirst()
                    .orElse(null);
            }
        }

        if (amostraMp4 != null) {
            MotorVlcEmbutido motorVlc = new MotorVlcEmbutido();
            try {
                motorVlc.reproduzirArquivo(amostraMp4, 0.0, 1.0f, 0, true);
                long limiteTempo = System.currentTimeMillis() + 15_000L;
                while (System.currentTimeMillis() < limiteTempo) {
                    if (motorVlc.possuiErro() || (motorVlc.possuiQuadroDecodificado() && motorVlc.obterDuracaoMs() > 0)) {
                        break;
                    }
                    Thread.sleep(50L);
                }
                garantirVerdadeiro(!motorVlc.possuiErro(), "VLC portátil decodificou MP4 sem erro: " + amostraMp4.getFileName());
                garantirVerdadeiro(motorVlc.possuiQuadroDecodificado(), "VLC portátil decodificou ao menos um quadro");
                garantirVerdadeiro(motorVlc.obterDuracaoMs() > 0, "VLC portátil informou duração positiva");
                BufferedImage quadro = motorVlc.obterQuadroAtual();
                garantirVerdadeiro(quadro != null && quadro.getWidth() > 0 && quadro.getHeight() > 0, "BufferedImage decodificado não vazio");
                System.out.println("VLC_LITE_REAL_DECODE_OK=true file=" + amostraMp4.getFileName()
                    + " frame=" + quadro.getWidth() + "x" + quadro.getHeight() + " durMs=" + motorVlc.obterDuracaoMs());
            } finally {
                motorVlc.liberar();
            }
        }
    }
}
