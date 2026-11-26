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
// Adicionado para integrar as entidades implementadas pelos demais módulos (RF01, RF02, RF03)
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
 * Implementação concreta do módulo de Persistência utilizando arquivos (texto/CSV/JSON)
 * via classes do pacote java.io / java.nio (BufferedReader, BufferedWriter, File).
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

        if (dados.getCatalogo() == null || dados.getContas() == null
                || dados.getAvaliacoes() == null) {
            throw new IllegalArgumentException("As listas do DTO não podem ser nulas.");
        }

        Path diretorio = validarDiretorio(diretorioDestino);
        Files.createDirectories(diretorio);

        // Modificado para integrar: substitui o bloqueio/arquivos vazios pela gravação das entidades implementadas
        salvarCatalogo(dados.getCatalogo(), diretorio.resolve(ARQUIVO_CATALOGO));
        salvarContasEPerfis(dados.getContas(), diretorio.resolve(ARQUIVO_CONTAS));
        salvarAvaliacoes(dados.getAvaliacoes(), diretorio.resolve(ARQUIVO_AVALIACOES));
    }

    @Override
    public DadosSistemaDTO carregarDados(String diretorioOrigem) throws IOException {
        Path diretorio = validarDiretorio(diretorioOrigem);

        // Adicionado para integrar: retorna DTO vazio quando a pasta de dados ainda não existe
        if (!Files.exists(diretorio)) {
            return new DadosSistemaDTO();
        }

        // Modificado para integrar: substitui a checagem de arquivo vazio pela reconstrução completa dos dados
        Map<String, Midia> catalogoPorId = carregarCatalogo(diretorio.resolve(ARQUIVO_CATALOGO));
        List<ContaAssinante> contas = carregarContasEPerfis(diretorio.resolve(ARQUIVO_CONTAS), catalogoPorId);
        List<Avaliacao> avaliacoes = carregarAvaliacoes(diretorio.resolve(ARQUIVO_AVALIACOES));

        // Adicionado para integrar com RF01/RF03: recalcula a média de avaliações nas mídias carregadas
        Map<String, int[]> contagemSoma = new LinkedHashMap<>();
        for (Avaliacao av : avaliacoes) {
            contagemSoma.computeIfAbsent(av.getIdMidia(), chave -> new int[2]);
            contagemSoma.get(av.getIdMidia())[0] += av.getEstrelas();
            contagemSoma.get(av.getIdMidia())[1] += 1;
        }
        for (Map.Entry<String, int[]> entrada : contagemSoma.entrySet()) {
            Midia midia = catalogoPorId.get(entrada.getKey());
            if (midia != null && entrada.getValue()[1] > 0) {
                midia.setMediaAvaliacoes((double) entrada.getValue()[0] / entrada.getValue()[1]);
            }
        }

        return new DadosSistemaDTO(new ArrayList<>(catalogoPorId.values()), contas, avaliacoes);
    }

    private Path validarDiretorio(String diretorio) {
        if (diretorio == null || diretorio.trim().isEmpty()) {
            throw new IllegalArgumentException("O caminho do diretório não pode ser vazio.");
        }
        return Paths.get(diretorio);
    }

    // Adicionado para integrar RF01: serializa Filme, Documentario e Serie (com Temporada e Episodio)
    private void salvarCatalogo(List<Midia> catalogo, Path arquivo) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            for (Midia midia : catalogo) {
                if (midia instanceof Filme filme) {
                    escritor.write(unirCampos(
                        "FILME",
                        filme.getId(),
                        filme.getTitulo(),
                        filme.getSinopse(),
                        filme.getGenero().name(),
                        filme.getClassificacao().name(),
                        String.valueOf(filme.getAnoLancamento()),
                        filme.getCaminhoPoster(),
                        filme.getCaminhoMidia(),
                        String.format(Locale.US, "%.4f", filme.getMediaAvaliacoes()),
                        String.valueOf(filme.getTotalVisualizacoes()),
                        filme.getDiretor(),
                        String.valueOf(filme.getDuracaoMinutos())
                    ));
                    escritor.newLine();
                } else if (midia instanceof Documentario doc) {
                    escritor.write(unirCampos(
                        "DOC",
                        doc.getId(),
                        doc.getTitulo(),
                        doc.getSinopse(),
                        doc.getGenero().name(),
                        doc.getClassificacao().name(),
                        String.valueOf(doc.getAnoLancamento()),
                        doc.getCaminhoPoster(),
                        doc.getCaminhoMidia(),
                        String.format(Locale.US, "%.4f", doc.getMediaAvaliacoes()),
                        String.valueOf(doc.getTotalVisualizacoes()),
                        doc.getTemaAbordado(),
                        String.valueOf(doc.getDuracaoMinutos())
                    ));
                    escritor.newLine();
                } else if (midia instanceof Serie serie) {
                    escritor.write(unirCampos(
                        "SERIE",
                        serie.getId(),
                        serie.getTitulo(),
                        serie.getSinopse(),
                        serie.getGenero().name(),
                        serie.getClassificacao().name(),
                        String.valueOf(serie.getAnoLancamento()),
                        serie.getCaminhoPoster(),
                        serie.getCaminhoMidia(),
                        String.format(Locale.US, "%.4f", serie.getMediaAvaliacoes()),
                        String.valueOf(serie.getTotalVisualizacoes()),
                        serie.getCriador()
                    ));
                    escritor.newLine();
                    for (Temporada temporada : serie.getTemporadas()) {
                        escritor.write(unirCampos(
                            "TEMPORADA",
                            serie.getId(),
                            String.valueOf(temporada.getNumeroTemporada())
                        ));
                        escritor.newLine();
                        for (Episodio ep : temporada.getEpisodios()) {
                            escritor.write(unirCampos(
                                "EPISODIO",
                                serie.getId(),
                                String.valueOf(temporada.getNumeroTemporada()),
                                String.valueOf(ep.getNumeroEpisodio()),
                                ep.getTitulo(),
                                ep.getResumo(),
                                String.valueOf(ep.getDuracaoMinutos()),
                                ep.getCaminhoMidia()
                            ));
                            escritor.newLine();
                        }
                    }
                }
            }
        }
    }

    // Adaptado de verificarArquivoSemRegistros: mantém leitura UTF-8 com split(";", -1) e reconstrói o catálogo
    private Map<String, Midia> carregarCatalogo(Path arquivo) throws IOException {
        Map<String, Midia> mapa = new LinkedHashMap<>();
        if (!Files.exists(arquivo)) {
            return mapa;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(";", -1);
                String tipo = desescaparTexto(campos[0]);
                try {
                    switch (tipo) {
                        case "FILME":
                            if (campos.length >= 13) {
                                Filme filme = new Filme(
                                    desescaparTexto(campos[1]),
                                    desescaparTexto(campos[2]),
                                    desescaparTexto(campos[3]),
                                    converterGenero(desescaparTexto(campos[4])),
                                    converterClassificacao(desescaparTexto(campos[5])),
                                    converterInteiroSeguro(desescaparTexto(campos[6]), 2025),
                                    desescaparTexto(campos[7]),
                                    desescaparTexto(campos[8]),
                                    desescaparTexto(campos[11]),
                                    converterInteiroSeguro(desescaparTexto(campos[12]), 90)
                                );
                                filme.setMediaAvaliacoes(converterDecimalSeguro(desescaparTexto(campos[9]), 0.0));
                                filme.setTotalVisualizacoes(converterInteiroSeguro(desescaparTexto(campos[10]), 0));
                                mapa.put(filme.getId(), filme);
                            }
                            break;
                        case "DOC":
                            if (campos.length >= 13) {
                                Documentario doc = new Documentario(
                                    desescaparTexto(campos[1]),
                                    desescaparTexto(campos[2]),
                                    desescaparTexto(campos[3]),
                                    converterGenero(desescaparTexto(campos[4])),
                                    converterClassificacao(desescaparTexto(campos[5])),
                                    converterInteiroSeguro(desescaparTexto(campos[6]), 2025),
                                    desescaparTexto(campos[7]),
                                    desescaparTexto(campos[8]),
                                    desescaparTexto(campos[11]),
                                    converterInteiroSeguro(desescaparTexto(campos[12]), 60)
                                );
                                doc.setMediaAvaliacoes(converterDecimalSeguro(desescaparTexto(campos[9]), 0.0));
                                doc.setTotalVisualizacoes(converterInteiroSeguro(desescaparTexto(campos[10]), 0));
                                mapa.put(doc.getId(), doc);
                            }
                            break;
                        case "SERIE":
                            if (campos.length >= 12) {
                                Serie serie = new Serie(
                                    desescaparTexto(campos[1]),
                                    desescaparTexto(campos[2]),
                                    desescaparTexto(campos[3]),
                                    converterGenero(desescaparTexto(campos[4])),
                                    converterClassificacao(desescaparTexto(campos[5])),
                                    converterInteiroSeguro(desescaparTexto(campos[6]), 2025),
                                    desescaparTexto(campos[7]),
                                    desescaparTexto(campos[8]),
                                    desescaparTexto(campos[11])
                                );
                                serie.setMediaAvaliacoes(converterDecimalSeguro(desescaparTexto(campos[9]), 0.0));
                                serie.setTotalVisualizacoes(converterInteiroSeguro(desescaparTexto(campos[10]), 0));
                                mapa.put(serie.getId(), serie);
                            }
                            break;
                        case "TEMPORADA":
                            if (campos.length >= 3 && mapa.get(desescaparTexto(campos[1])) instanceof Serie serie) {
                                int numTemp = converterInteiroSeguro(desescaparTexto(campos[2]), 1);
                                if (encontrarTemporada(serie, numTemp) == null) {
                                    serie.adicionarTemporada(new Temporada(numTemp));
                                }
                            }
                            break;
                        case "EPISODIO":
                            if (campos.length >= 8 && mapa.get(desescaparTexto(campos[1])) instanceof Serie serie) {
                                int numTemp = converterInteiroSeguro(desescaparTexto(campos[2]), 1);
                                Temporada temp = encontrarTemporada(serie, numTemp);
                                if (temp == null) {
                                    temp = new Temporada(numTemp);
                                    serie.adicionarTemporada(temp);
                                }
                                temp.adicionarEpisodio(new Episodio(
                                    converterInteiroSeguro(desescaparTexto(campos[3]), 1),
                                    desescaparTexto(campos[4]),
                                    desescaparTexto(campos[5]),
                                    converterInteiroSeguro(desescaparTexto(campos[6]), 42),
                                    desescaparTexto(campos[7])
                                ));
                            }
                            break;
                        default:
                            break;
                    }
                } catch (Exception ignorado) {
                    // Ignora linha inválida isolada sem interromper a carga do catálogo
                }
            }
        }
        return mapa;
    }

    // Adicionado para integrar RF02: serializa ContaAssinante, PerfilAdulto/PerfilInfantil, favoritos e histórico
    private void salvarContasEPerfis(List<ContaAssinante> contas, Path arquivo) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            for (ContaAssinante conta : contas) {
                escritor.write(unirCampos(
                    "CONTA",
                    conta.getEmail(),
                    conta.getSenha(),
                    conta.getNomeTitular(),
                    conta.getPlano().name()
                ));
                escritor.newLine();
                for (Perfil perfil : conta.getPerfis()) {
                    escritor.write(unirCampos(
                        "PERFIL",
                        conta.getEmail(),
                        perfil.isInfantil() ? "INFANTIL" : "ADULTO",
                        perfil.getNome()
                    ));
                    escritor.newLine();
                    for (Midia favorito : perfil.getMinhaListaFavoritos()) {
                        escritor.write(unirCampos("FAV", conta.getEmail(), perfil.getNome(), favorito.getId()));
                        escritor.newLine();
                    }
                    for (Map.Entry<String, Integer> historico : perfil.getHistoricoTempoAssistido().entrySet()) {
                        escritor.write(unirCampos(
                            "HIST",
                            conta.getEmail(),
                            perfil.getNome(),
                            historico.getKey(),
                            String.valueOf(historico.getValue())
                        ));
                        escritor.newLine();
                    }
                }
            }
        }
    }

    // Adicionado para integrar RF02: reconstrói contas, perfis (tratando limite do plano), favoritos e progresso
    private List<ContaAssinante> carregarContasEPerfis(Path arquivo, Map<String, Midia> catalogoPorId) throws IOException {
        Map<String, ContaAssinante> contasPorEmail = new LinkedHashMap<>();
        if (!Files.exists(arquivo)) {
            return new ArrayList<>();
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(";", -1);
                String tipo = desescaparTexto(campos[0]);
                try {
                    switch (tipo) {
                        case "CONTA":
                            if (campos.length >= 5) {
                                String email = desescaparTexto(campos[1]);
                                ContaAssinante conta = new ContaAssinante(
                                    email,
                                    desescaparTexto(campos[2]),
                                    desescaparTexto(campos[3]),
                                    converterPlano(desescaparTexto(campos[4]))
                                );
                                contasPorEmail.put(email.toLowerCase(Locale.ROOT), conta);
                            }
                            break;
                        case "PERFIL":
                            if (campos.length >= 4) {
                                ContaAssinante conta = contasPorEmail.get(desescaparTexto(campos[1]).toLowerCase(Locale.ROOT));
                                if (conta != null) {
                                    String modalidade = desescaparTexto(campos[2]);
                                    String nomePerfil = desescaparTexto(campos[3]);
                                    Perfil perfil = "INFANTIL".equalsIgnoreCase(modalidade)
                                        ? new PerfilInfantil(nomePerfil)
                                        : new PerfilAdulto(nomePerfil);
                                    try {
                                        conta.adicionarPerfil(perfil);
                                    } catch (LimitePerfisExcedidoException ignorado) {
                                        // Evita falha na leitura se dados antigos excederem o limite do plano
                                    }
                                }
                            }
                            break;
                        case "FAV":
                            if (campos.length >= 4) {
                                ContaAssinante conta = contasPorEmail.get(desescaparTexto(campos[1]).toLowerCase(Locale.ROOT));
                                if (conta != null) {
                                    Perfil perfil = conta.buscarPerfil(desescaparTexto(campos[2]));
                                    Midia midia = catalogoPorId.get(desescaparTexto(campos[3]));
                                    if (perfil != null && midia != null) {
                                        perfil.getMinhaListaFavoritos().add(midia);
                                    }
                                }
                            }
                            break;
                        case "HIST":
                            if (campos.length >= 5) {
                                ContaAssinante conta = contasPorEmail.get(desescaparTexto(campos[1]).toLowerCase(Locale.ROOT));
                                if (conta != null) {
                                    Perfil perfil = conta.buscarPerfil(desescaparTexto(campos[2]));
                                    if (perfil != null) {
                                        perfil.registrarProgresso(desescaparTexto(campos[3]), converterInteiroSeguro(desescaparTexto(campos[4]), 0));
                                    }
                                }
                            }
                            break;
                        default:
                            break;
                    }
                } catch (Exception ignorado) {
                    // Ignora linha inválida isolada
                }
            }
        }
        return new ArrayList<>(contasPorEmail.values());
    }

    // Adicionado para integrar RF03: serializa Avaliacao no arquivo avaliacoes.txt
    private void salvarAvaliacoes(List<Avaliacao> avaliacoes, Path arquivo) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            for (Avaliacao av : avaliacoes) {
                escritor.write(unirCampos(
                    "AVAL",
                    av.getIdMidia(),
                    av.getNomePerfilAutor(),
                    String.valueOf(av.getEstrelas()),
                    av.getComentario()
                ));
                escritor.newLine();
            }
        }
    }

    // Adicionado para integrar RF03: reconstrói a lista de avaliações salvas
    private List<Avaliacao> carregarAvaliacoes(Path arquivo) throws IOException {
        List<Avaliacao> lista = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return lista;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(";", -1);
                if (campos.length >= 5 && "AVAL".equals(desescaparTexto(campos[0]))) {
                    try {
                        lista.add(new Avaliacao(
                            desescaparTexto(campos[1]),
                            desescaparTexto(campos[2]),
                            converterInteiroSeguro(desescaparTexto(campos[3]), 5),
                            desescaparTexto(campos[4])
                        ));
                    } catch (Exception ignorado) {
                        // Ignora avaliação com formato inválido
                    }
                }
            }
        }
        return lista;
    }

    // Adicionado para auxiliar a reconstrução de temporadas, enums, números e escape de ';' / quebras de linha
    private static Temporada encontrarTemporada(Serie serie, int numeroTemporada) {
        for (Temporada temp : serie.getTemporadas()) {
            if (temp.getNumeroTemporada() == numeroTemporada) {
                return temp;
            }
        }
        return null;
    }

    private static Genero converterGenero(String valor) {
        try {
            return Genero.valueOf(valor);
        } catch (Exception e) {
            return Genero.DRAMA;
        }
    }

    private static ClassificacaoIndicativa converterClassificacao(String valor) {
        try {
            return ClassificacaoIndicativa.valueOf(valor);
        } catch (Exception e) {
            return ClassificacaoIndicativa.LIVRE;
        }
    }

    private static TipoPlano converterPlano(String valor) {
        try {
            return TipoPlano.valueOf(valor);
        } catch (Exception e) {
            return TipoPlano.BASICO;
        }
    }

    private static int converterInteiroSeguro(String valor, int padrao) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            return padrao;
        }
    }

    private static double converterDecimalSeguro(String valor, double padrao) {
        try {
            return Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (Exception e) {
            return padrao;
        }
    }

    private static String unirCampos(String... campos) {
        StringBuilder construtor = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) construtor.append(';');
            construtor.append(escaparTexto(campos[i]));
        }
        return construtor.toString();
    }

    private static String escaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%", "%25")
            .replace(";", "%3B")
            .replace("\r", "%0D")
            .replace("\n", "%0A");
    }

    private static String desescaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%0A", "\n")
            .replace("%0D", "\r")
            .replace("%3B", ";")
            .replace("%25", "%");
    }
}
