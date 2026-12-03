// Responsável pelo código e apresentação: Samuel Lucas Oliveira Santos (RF04)
package br.ufc.cinetrinta.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import br.ufc.cinetrinta.catalogo.ClassificacaoIndicativa;
import br.ufc.cinetrinta.catalogo.Documentario;
import br.ufc.cinetrinta.catalogo.Episodio;
import br.ufc.cinetrinta.catalogo.Filme;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.catalogo.Serie;
import br.ufc.cinetrinta.catalogo.Temporada;
import br.ufc.cinetrinta.engajamento.Avaliacao;
import br.ufc.cinetrinta.exceptions.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.Perfil;
import br.ufc.cinetrinta.usuarios.PerfilAdulto;
import br.ufc.cinetrinta.usuarios.PerfilInfantil;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Implementação concreta do módulo de Persistência utilizando arquivos de texto
 * via classes do pacote java.io / java.nio (BufferedReader, BufferedWriter, Path).
 *
 * @author Samuel Lucas Oliveira Santos (RF04)
 */
public class PersistenciaArquivoTexto implements PersistenciaService {

    private static final String ARQUIVO_CATALOGO = "catalogo.txt";
    private static final String ARQUIVO_CONTAS = "contas_perfis.txt";
    private static final String ARQUIVO_AVALIACOES = "avaliacoes.txt";

    @Override
    public void salvarDados(DadosSistemaDTO dados, String diretorioDestino) throws IOException {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados a serem salvos não podem ser nulos.");
        }
        if (dados.getCatalogo() == null || dados.getContas() == null || dados.getAvaliacoes() == null) {
            throw new IllegalArgumentException("As listas do DTO não podem ser nulas.");
        }

        Path diretorio = validarDiretorio(diretorioDestino);
        Files.createDirectories(diretorio);

        salvarCatalogo(dados.getCatalogo(), diretorio.resolve(ARQUIVO_CATALOGO));
        salvarContasEPerfis(dados.getContas(), diretorio.resolve(ARQUIVO_CONTAS));
        salvarAvaliacoes(dados.getAvaliacoes(), diretorio.resolve(ARQUIVO_AVALIACOES));
    }

    @Override
    public DadosSistemaDTO carregarDados(String diretorioOrigem) throws IOException {
        Path diretorio = validarDiretorio(diretorioOrigem);
        if (!Files.exists(diretorio)) {
            return new DadosSistemaDTO();
        }

        Map<String, Midia> catalogoPorId = carregarCatalogo(diretorio.resolve(ARQUIVO_CATALOGO));
        List<ContaAssinante> contas = carregarContasEPerfis(diretorio.resolve(ARQUIVO_CONTAS), catalogoPorId);
        List<Avaliacao> avaliacoes = carregarAvaliacoes(diretorio.resolve(ARQUIVO_AVALIACOES));

        avaliacoes.stream()
            .collect(Collectors.groupingBy(Avaliacao::getIdMidia, Collectors.averagingInt(Avaliacao::getEstrelas)))
            .forEach((idMidia, media) -> {
                Midia midia = catalogoPorId.get(idMidia);
                if (midia != null) {
                    midia.setMediaAvaliacoes(media);
                }
            });

        return new DadosSistemaDTO(new ArrayList<>(catalogoPorId.values()), contas, avaliacoes);
    }

    private static Path validarDiretorio(String diretorio) {
        if (diretorio == null || diretorio.trim().isEmpty()) {
            throw new IllegalArgumentException("O caminho do diretório não pode ser vazio.");
        }
        return Paths.get(diretorio);
    }

    private void salvarCatalogo(List<Midia> catalogo, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (Midia midia : catalogo) {
            if (midia instanceof Filme f) {
                linhas.add(serializarMidia("FILME", f, f.getDiretor(), String.valueOf(f.getDuracaoMinutos())));
            } else if (midia instanceof Documentario d) {
                linhas.add(serializarMidia("DOC", d, d.getTemaAbordado(), String.valueOf(d.getDuracaoMinutos())));
            } else if (midia instanceof Serie s) {
                linhas.add(serializarMidia("SERIE", s, s.getCriador()));
                for (Temporada t : s.getTemporadas()) {
                    String numTemp = String.valueOf(t.getNumeroTemporada());
                    linhas.add(unirCampos("TEMPORADA", s.getId(), numTemp));
                    for (Episodio ep : t.getEpisodios()) {
                        linhas.add(unirCampos(
                            "EPISODIO", s.getId(), numTemp, String.valueOf(ep.getNumeroEpisodio()),
                            ep.getTitulo(), ep.getResumo(), String.valueOf(ep.getDuracaoMinutos()), ep.getCaminhoMidia()
                        ));
                    }
                }
            }
        }
        escreverLinhas(arquivo, linhas);
    }

    private Map<String, Midia> carregarCatalogo(Path arquivo) throws IOException {
        Map<String, Midia> mapa = new LinkedHashMap<>();
        lerRegistros(arquivo, c -> {
            switch (c[0]) {
                case "FILME", "DOC", "SERIE" -> {
                    Midia midia = reconstruirMidia(c);
                    if (midia != null) {
                        midia.setMediaAvaliacoes(converterDecimal(c[9], 0.0));
                        midia.setTotalVisualizacoes(converterInteiro(c[10], 0));
                        mapa.put(midia.getId(), midia);
                    }
                }
                case "TEMPORADA" -> {
                    if (c.length >= 3 && mapa.get(c[1]) instanceof Serie serie) {
                        obterOuCriarTemporada(serie, converterInteiro(c[2], 1));
                    }
                }
                case "EPISODIO" -> {
                    if (c.length >= 8 && mapa.get(c[1]) instanceof Serie serie) {
                        Temporada temp = obterOuCriarTemporada(serie, converterInteiro(c[2], 1));
                        temp.adicionarEpisodio(new Episodio(
                            converterInteiro(c[3], 1), c[4], c[5], converterInteiro(c[6], 42), c[7]
                        ));
                    }
                }
                default -> { }
            }
        });
        return mapa;
    }

    private void salvarContasEPerfis(List<ContaAssinante> contas, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (ContaAssinante conta : contas) {
            linhas.add(unirCampos("CONTA", conta.getEmail(), conta.getSenha(), conta.getNomeTitular(), conta.getPlano().name()));
            for (Perfil perfil : conta.getPerfis()) {
                linhas.add(unirCampos("PERFIL", conta.getEmail(), perfil.isInfantil() ? "INFANTIL" : "ADULTO", perfil.getNome()));
                for (Midia favorito : perfil.getMinhaListaFavoritos()) {
                    linhas.add(unirCampos("FAV", conta.getEmail(), perfil.getNome(), favorito.getId()));
                }
                for (Map.Entry<String, Integer> hist : perfil.getHistoricoTempoAssistido().entrySet()) {
                    linhas.add(unirCampos("HIST", conta.getEmail(), perfil.getNome(), hist.getKey(), String.valueOf(hist.getValue())));
                }
            }
        }
        escreverLinhas(arquivo, linhas);
    }

    private List<ContaAssinante> carregarContasEPerfis(Path arquivo, Map<String, Midia> catalogoPorId) throws IOException {
        Map<String, ContaAssinante> contasPorEmail = new LinkedHashMap<>();
        lerRegistros(arquivo, c -> {
            switch (c[0]) {
                case "CONTA" -> {
                    if (c.length >= 5) {
                        TipoPlano plano = converterEnum(TipoPlano.class, c[4], TipoPlano.BASICO);
                        contasPorEmail.put(c[1].toLowerCase(Locale.ROOT), new ContaAssinante(c[1], c[2], c[3], plano));
                    }
                }
                case "PERFIL" -> {
                    ContaAssinante conta = c.length >= 4 ? contasPorEmail.get(c[1].toLowerCase(Locale.ROOT)) : null;
                    if (conta != null) {
                        Perfil perfil = "INFANTIL".equalsIgnoreCase(c[2]) ? new PerfilInfantil(c[3]) : new PerfilAdulto(c[3]);
                        try {
                            conta.adicionarPerfil(perfil);
                        } catch (LimitePerfisExcedidoException ignorado) {
                            // Evita falha na leitura se dados antigos excederem o limite do plano
                        }
                    }
                }
                case "FAV" -> {
                    Perfil perfil = c.length >= 4 ? buscarPerfil(contasPorEmail, c[1], c[2]) : null;
                    Midia midia = c.length >= 4 ? catalogoPorId.get(c[3]) : null;
                    if (perfil != null && midia != null) {
                        perfil.getMinhaListaFavoritos().add(midia);
                    }
                }
                case "HIST" -> {
                    Perfil perfil = c.length >= 5 ? buscarPerfil(contasPorEmail, c[1], c[2]) : null;
                    if (perfil != null) {
                        perfil.registrarProgresso(c[3], converterInteiro(c[4], 0));
                    }
                }
                default -> { }
            }
        });
        return new ArrayList<>(contasPorEmail.values());
    }

    private void salvarAvaliacoes(List<Avaliacao> avaliacoes, Path arquivo) throws IOException {
        List<String> linhas = avaliacoes.stream()
            .map(av -> unirCampos("AVAL", av.getIdMidia(), av.getNomePerfilAutor(), String.valueOf(av.getEstrelas()), av.getComentario()))
            .toList();
        escreverLinhas(arquivo, linhas);
    }

    private List<Avaliacao> carregarAvaliacoes(Path arquivo) throws IOException {
        List<Avaliacao> lista = new ArrayList<>();
        lerRegistros(arquivo, c -> {
            if (c.length >= 5 && "AVAL".equals(c[0])) {
                lista.add(new Avaliacao(c[1], c[2], converterInteiro(c[3], 5), c[4]));
            }
        });
        return lista;
    }

    private static String serializarMidia(String tipo, Midia m, String... extras) {
        List<String> campos = new ArrayList<>(13);
        Collections.addAll(campos,
            tipo, m.getId(), m.getTitulo(), m.getSinopse(),
            m.getGenero().name(), m.getClassificacao().name(),
            String.valueOf(m.getAnoLancamento()), m.getCaminhoPoster(), m.getCaminhoMidia(),
            String.format(Locale.US, "%.4f", m.getMediaAvaliacoes()),
            String.valueOf(m.getTotalVisualizacoes())
        );
        Collections.addAll(campos, extras);
        return unirCampos(campos.toArray(String[]::new));
    }

    private static Midia reconstruirMidia(String[] c) {
        int minCampos = "SERIE".equals(c[0]) ? 12 : 13;
        if (c.length < minCampos) {
            return null;
        }
        Genero genero = converterEnum(Genero.class, c[4], Genero.DRAMA);
        ClassificacaoIndicativa classificacao = converterEnum(ClassificacaoIndicativa.class, c[5], ClassificacaoIndicativa.LIVRE);
        int ano = converterInteiro(c[6], 2025);
        return switch (c[0]) {
            case "FILME" -> new Filme(c[1], c[2], c[3], genero, classificacao, ano, c[7], c[8], c[11], converterInteiro(c[12], 90));
            case "DOC" -> new Documentario(c[1], c[2], c[3], genero, classificacao, ano, c[7], c[8], c[11], converterInteiro(c[12], 60));
            case "SERIE" -> new Serie(c[1], c[2], c[3], genero, classificacao, ano, c[7], c[8], c[11]);
            default -> null;
        };
    }

    private static void escreverLinhas(Path arquivo, List<String> linhas) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            for (String linha : linhas) {
                escritor.write(linha);
                escritor.newLine();
            }
        }
    }

    private static void lerRegistros(Path arquivo, Consumer<String[]> processador) throws IOException {
        if (!Files.exists(arquivo)) {
            return;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = Arrays.stream(linha.split(";", -1))
                    .map(PersistenciaArquivoTexto::desescaparTexto)
                    .toArray(String[]::new);
                try {
                    processador.accept(campos);
                } catch (Exception ignorado) {
                    // Ignora linha inválida isolada sem interromper a carga
                }
            }
        }
    }

    private static Temporada obterOuCriarTemporada(Serie serie, int numeroTemporada) {
        for (Temporada temp : serie.getTemporadas()) {
            if (temp.getNumeroTemporada() == numeroTemporada) {
                return temp;
            }
        }
        Temporada nova = new Temporada(numeroTemporada);
        serie.adicionarTemporada(nova);
        return nova;
    }

    private static Perfil buscarPerfil(Map<String, ContaAssinante> contasPorEmail, String email, String nomePerfil) {
        ContaAssinante conta = contasPorEmail.get(email.toLowerCase(Locale.ROOT));
        return conta != null ? conta.buscarPerfil(nomePerfil) : null;
    }

    private static <E extends Enum<E>> E converterEnum(Class<E> tipo, String valor, E padrao) {
        try {
            return Enum.valueOf(tipo, valor);
        } catch (Exception e) {
            return padrao;
        }
    }

    private static int converterInteiro(String valor, int padrao) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            return padrao;
        }
    }

    private static double converterDecimal(String valor, double padrao) {
        try {
            return Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (Exception e) {
            return padrao;
        }
    }

    private static String unirCampos(String... campos) {
        return Arrays.stream(campos)
            .map(PersistenciaArquivoTexto::escaparTexto)
            .collect(Collectors.joining(";"));
    }

    private static String escaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%", "%25").replace(";", "%3B").replace("\r", "%0D").replace("\n", "%0A");
    }

    private static String desescaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%0A", "\n").replace("%0D", "\r").replace("%3B", ";").replace("%25", "%");
    }
}
