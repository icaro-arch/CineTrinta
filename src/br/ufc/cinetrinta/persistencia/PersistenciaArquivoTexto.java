// Responsável pelo código e apresentação: Samuel Lucas Oliveira Santos (RF04)
package br.ufc.cinetrinta.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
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
 * Implementação concreta do módulo de Persistência utilizando arquivos de texto
 * via classes do pacote java.io / java.nio (BufferedReader, BufferedWriter, Path).
 *
 * Isola o acesso a disco das regras de negócio através do contrato PersistenciaService
 * e do pacote de transferência DadosSistemaDTO.
 *
 * @author Samuel Lucas Oliveira Santos (RF04)
 */
public class PersistenciaArquivoTexto implements PersistenciaService {

    // Separa os dados em três arquivos independentes para evitar duplicação
    private static final String ARQUIVO_CATALOGO = "catalogo.txt";
    private static final String ARQUIVO_CONTAS = "contas_perfis.txt";
    private static final String ARQUIVO_AVALIACOES = "avaliacoes.txt";

    // Ponto de entrada para gravação: recebe o DTO com as três listas, cria a pasta e delega a escrita
    @Override
    public void salvarDados(DadosSistemaDTO dados, String diretorioDestino) throws IOException {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados a serem salvos não podem ser nulos.");
        }

        Path diretorio = validarDiretorio(diretorioDestino);
        Files.createDirectories(diretorio);

        salvarCatalogo(dados.getCatalogo(), diretorio.resolve(ARQUIVO_CATALOGO));
        salvarContasEPerfis(dados.getContas(), diretorio.resolve(ARQUIVO_CONTAS));
        salvarAvaliacoes(dados.getAvaliacoes(), diretorio.resolve(ARQUIVO_AVALIACOES));
    }

    // Ponto de entrada para leitura: respeita a ordem de dependência entre os arquivos
    @Override
    public DadosSistemaDTO carregarDados(String diretorioOrigem) throws IOException {
        Path diretorio = validarDiretorio(diretorioOrigem);
        // Se for a primeira execução e a pasta não existir, devolve o sistema vazio sem erro
        if (!Files.exists(diretorio)) {
            return new DadosSistemaDTO();
        }

        // Carrega o catálogo em um Map por ID para servir de referência rápida
        Map<String, Midia> catalogoPorId = carregarCatalogo(diretorio.resolve(ARQUIVO_CATALOGO));
        // Carrega contas e perfis usando o mapa acima para religar os favoritos aos objetos Midia reais
        List<ContaAssinante> contas = carregarContasEPerfis(diretorio.resolve(ARQUIVO_CONTAS), catalogoPorId);
        // Carrega as avaliações e recalcula as médias de cada obra para garantir integridade
        List<Avaliacao> avaliacoes = carregarAvaliacoes(diretorio.resolve(ARQUIVO_AVALIACOES));

        atualizarMediasAvaliacoes(catalogoPorId, avaliacoes);

        return new DadosSistemaDTO(new ArrayList<>(catalogoPorId.values()), contas, avaliacoes);
    }

    // Usa dois HashMaps para somar notas e contar votos por ID de mídia e recalcular a média real
    private static void atualizarMediasAvaliacoes(Map<String, Midia> catalogoPorId, List<Avaliacao> avaliacoes) {
        Map<String, Integer> somaEstrelas = new HashMap<>();
        Map<String, Integer> totalAvaliacoes = new HashMap<>();

        for (Avaliacao av : avaliacoes) {
            String id = av.getIdMidia();
            somaEstrelas.put(id, somaEstrelas.getOrDefault(id, 0) + av.getEstrelas());
            totalAvaliacoes.put(id, totalAvaliacoes.getOrDefault(id, 0) + 1);
        }

        for (Map.Entry<String, Integer> entrada : somaEstrelas.entrySet()) {
            Midia midia = catalogoPorId.get(entrada.getKey());
            if (midia != null) {
                int quantidade = totalAvaliacoes.get(entrada.getKey());
                midia.setMediaAvaliacoes((double) entrada.getValue() / quantidade);
            }
        }
    }

    // Garante que o caminho informado não seja nulo nem vazio antes de convertê-lo em Path
    private static Path validarDiretorio(String diretorio) {
        if (diretorio == null || diretorio.trim().isEmpty()) {
            throw new IllegalArgumentException("O caminho do diretório não pode ser vazio.");
        }
        return Paths.get(diretorio);
    }

    // Serializa a lista polimórfica de Midia usando instanceof para gravar os campos específicos de cada subclasse
    private void salvarCatalogo(List<Midia> catalogo, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (Midia midia : catalogo) {
            if (midia instanceof Filme) {
                Filme f = (Filme) midia;
                linhas.add(serializarMidia("FILME", f, f.getDiretor(), String.valueOf(f.getDuracaoMinutos())));
            } else if (midia instanceof Documentario) {
                Documentario d = (Documentario) midia;
                linhas.add(serializarMidia("DOC", d, d.getTemaAbordado(), String.valueOf(d.getDuracaoMinutos())));
            } else if (midia instanceof Serie) {
                Serie s = (Serie) midia;
                linhas.add(serializarMidia("SERIE", s, s.getCriador()));
                // Grava a hierarquia interna da série vinculada pelo ID da série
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

    // Lê catalogo.txt e remonta as obras em um LinkedHashMap 
    private Map<String, Midia> carregarCatalogo(Path arquivo) throws IOException {
        Map<String, Midia> mapa = new LinkedHashMap<>();
        for (String[] c : lerRegistros(arquivo)) {
            try {
                // A etiqueta na coluna 0 define qual objeto será instanciado ou encaixado na série pai
                switch (c[0]) {
                    case "FILME":
                    case "DOC":
                    case "SERIE":
                        Midia midia = reconstruirMidia(c);
                        if (midia != null) {
                            midia.setMediaAvaliacoes(converterDecimal(c[9], 0.0));
                            midia.setTotalVisualizacoes(converterInteiro(c[10], 0));
                            mapa.put(midia.getId(), midia);
                        }
                        break;
                    case "TEMPORADA":
                        if (c.length >= 3 && mapa.get(c[1]) instanceof Serie) {
                            Serie serie = (Serie) mapa.get(c[1]);
                            obterOuCriarTemporada(serie, converterInteiro(c[2], 1));
                        }
                        break;
                    case "EPISODIO":
                        if (c.length >= 8 && mapa.get(c[1]) instanceof Serie) {
                            Serie serie = (Serie) mapa.get(c[1]);
                            Temporada temp = obterOuCriarTemporada(serie, converterInteiro(c[2], 1));
                            temp.adicionarEpisodio(new Episodio(
                                converterInteiro(c[3], 1), c[4], c[5], converterInteiro(c[6], 42), c[7]
                            ));
                        }
                        break;
                }
            } catch (Exception ignorado) {
                // Ignora linha inválida isolada sem interromper a carga do catálogo
            }
        }
        return mapa;
    }

    // Grava contas, seus perfis (Adulto/Infantil), os IDs das mídias favoritas e, no histórico, o ID da mídia com o tempo assistido
    private void salvarContasEPerfis(List<ContaAssinante> contas, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (ContaAssinante conta : contas) {
            linhas.add(unirCampos("CONTA", conta.getEmail(), conta.getSenha(), conta.getNomeTitular(), conta.getPlano().name()));
            for (Perfil perfil : conta.getPerfis()) {
                String tipoPerfil = perfil.isInfantil() ? "INFANTIL" : "ADULTO";
                linhas.add(unirCampos("PERFIL", conta.getEmail(), tipoPerfil, perfil.getNome()));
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

    // Reconstrói contas e perfis e usa catalogoPorId para reconectar cada ID de favorito ao objeto Midia real
    private List<ContaAssinante> carregarContasEPerfis(Path arquivo, Map<String, Midia> catalogoPorId) throws IOException {
        Map<String, ContaAssinante> contasPorEmail = new LinkedHashMap<>();
        for (String[] c : lerRegistros(arquivo)) {
            try {
                switch (c[0]) {
                    case "CONTA":
                        if (c.length >= 5) {
                            TipoPlano plano = converterPlano(c[4]);
                            contasPorEmail.put(c[1].toLowerCase(), new ContaAssinante(c[1], c[2], c[3], plano));
                        }
                        break;
                    case "PERFIL":
                        if (c.length >= 4) {
                            ContaAssinante conta = contasPorEmail.get(c[1].toLowerCase());
                            if (conta != null) {
                                Perfil perfil = "INFANTIL".equalsIgnoreCase(c[2])
                                    ? new PerfilInfantil(c[3])
                                    : new PerfilAdulto(c[3]);
                                try {
                                    conta.adicionarPerfil(perfil);
                                } catch (LimitePerfisExcedidoException ignorado) {
                                    // Evita falha na leitura se dados antigos excederem o limite do plano
                                }
                            }
                        }
                        break;
                    case "FAV":
                        if (c.length >= 4) {
                            Perfil perfil = buscarPerfil(contasPorEmail, c[1], c[2]);
                            Midia midia = catalogoPorId.get(c[3]);
                            if (perfil != null && midia != null) {
                                // getMinhaListaFavoritos() devolve um Set somente leitura, então a inclusão passa por adicionarFavorito()
                                perfil.adicionarFavorito(midia);
                            }
                        }
                        break;
                    case "HIST":
                        if (c.length >= 5) {
                            Perfil perfil = buscarPerfil(contasPorEmail, c[1], c[2]);
                            if (perfil != null) {
                                perfil.registrarProgresso(c[3], converterInteiro(c[4], 0));
                            }
                        }
                        break;
                }
            } catch (Exception ignorado) {
                // Ignora linha inválida isolada
            }
        }
        return new ArrayList<>(contasPorEmail.values());
    }

    // Grava as avaliações dos usuários (ID da mídia, autor, estrelas e comentário)
    private void salvarAvaliacoes(List<Avaliacao> avaliacoes, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (Avaliacao av : avaliacoes) {
            linhas.add(unirCampos("AVAL", av.getIdMidia(), av.getNomePerfilAutor(), String.valueOf(av.getEstrelas()), av.getComentario()));
        }
        escreverLinhas(arquivo, linhas);
    }

    // Lê avaliacoes.txt e reconstrói a lista de objetos Avaliacao
    private List<Avaliacao> carregarAvaliacoes(Path arquivo) throws IOException {
        List<Avaliacao> lista = new ArrayList<>();
        for (String[] c : lerRegistros(arquivo)) {
            if (c.length >= 5 && "AVAL".equals(c[0])) {
                try {
                    lista.add(new Avaliacao(c[1], c[2], converterInteiro(c[3], 5), c[4]));
                } catch (Exception ignorado) {
                    // Ignora avaliação com formato inválido
                }
            }
        }
        return lista;
    }

    // Agrupa a etiqueta do tipo e os 10 atributos comuns de Midia e anexa os campos extras da subclasse via varargs
    private static String serializarMidia(String tipo, Midia m, String... extras) {
        List<String> campos = new ArrayList<>();
        Collections.addAll(campos,
            tipo, m.getId(), m.getTitulo(), m.getSinopse(),
            m.getGenero().name(), m.getClassificacao().name(),
            String.valueOf(m.getAnoLancamento()), m.getCaminhoPoster(), m.getCaminhoMidia(),
            String.format(Locale.US, "%.4f", m.getMediaAvaliacoes()),
            String.valueOf(m.getTotalVisualizacoes())
        );
        Collections.addAll(campos, extras);
        return unirCampos(campos.toArray(new String[0]));
    }

    // Desserializa uma linha do catálogo instanciando Filme, Documentario ou Serie conforme a etiqueta
    private static Midia reconstruirMidia(String[] c) {
        int minCampos = "SERIE".equals(c[0]) ? 12 : 13;
        if (c.length < minCampos) {
            return null;
        }
        Genero genero = converterGenero(c[4]);
        ClassificacaoIndicativa classificacao = converterClassificacao(c[5]);
        int ano = converterInteiro(c[6], 2025);

        if ("FILME".equals(c[0])) {
            return new Filme(c[1], c[2], c[3], genero, classificacao, ano, c[7], c[8], c[11], converterInteiro(c[12], 90));
        }
        if ("DOC".equals(c[0])) {
            return new Documentario(c[1], c[2], c[3], genero, classificacao, ano, c[7], c[8], c[11], converterInteiro(c[12], 60));
        }
        if ("SERIE".equals(c[0])) {
            return new Serie(c[1], c[2], c[3], genero, classificacao, ano, c[7], c[8], c[11]);
        }
        return null;
    }

    // Escreve as linhas em UTF-8 usando try-with-resources para fechar o arquivo automaticamente
    private static void escreverLinhas(Path arquivo, List<String> linhas) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            for (String linha : linhas) {
                escritor.write(linha);
                escritor.newLine();
            }
        }
    }

    // Lê o arquivo em UTF-8, divide cada linha pelo separador ';' preservando campos vazios e desfaz o escape
    private static List<String[]> lerRegistros(Path arquivo) throws IOException {
        List<String[]> registros = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return registros;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(";", -1);
                for (int i = 0; i < campos.length; i++) {
                    campos[i] = desescaparTexto(campos[i]);
                }
                registros.add(campos);
            }
        }
        return registros;
    }

    // Evita temporadas duplicadas e protege o carregamento caso episódios apareçam sem a linha TEMPORADA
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

    // Localiza um perfil específico dentro do mapa de contas indexado por e-mail
    private static Perfil buscarPerfil(Map<String, ContaAssinante> contasPorEmail, String email, String nomePerfil) {
        ContaAssinante conta = contasPorEmail.get(email.toLowerCase());
        return conta != null ? conta.buscarPerfil(nomePerfil) : null;
    }

    // convertem texto em Enum/número e retornam um padrão caso o dado esteja inválido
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

    // Concatena os campos de um registro separados por ';' já aplicando o escape de texto
    private static String unirCampos(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(';');
            }
            sb.append(escaparTexto(campos[i]));
        }
        return sb.toString();
    }

    // Substitui '%', ';' e quebras de linha por códigos para que sinopses ou comentários não quebrem as colunas do .txt
    private static String escaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%", "%25").replace(";", "%3B").replace("\r", "%0D").replace("\n", "%0A");
    }

    // Restaura os caracteres originais ao ler os campos do arquivo
    private static String desescaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%0A", "\n").replace("%0D", "\r").replace("%3B", ";").replace("%25", "%");
    }
}
