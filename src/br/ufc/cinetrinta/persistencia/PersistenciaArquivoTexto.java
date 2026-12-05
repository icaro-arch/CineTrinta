package br.ufc.cinetrinta.persistencia;

import br.ufc.cinetrinta.excecoes.LimitePerfisExcedidoException;
import br.ufc.cinetrinta.modelo.avaliacao.Avaliacao;
import br.ufc.cinetrinta.modelo.enums.ClassificacaoIndicativa;
import br.ufc.cinetrinta.modelo.enums.Genero;
import br.ufc.cinetrinta.modelo.enums.TipoPlano;
import br.ufc.cinetrinta.modelo.midia.*;
import br.ufc.cinetrinta.modelo.usuario.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Implementa a persistência em arquivos .txt separados por ponto e vírgula (;),
 * utilizando java.nio e codificação UTF-8.
 */
public class PersistenciaArquivoTexto implements PersistenciaService {

    private static final String ARQUIVO_CATALOGO = "catalogo.txt";
    private static final String ARQUIVO_CONTAS = "contas_perfis.txt";
    private static final String ARQUIVO_AVALIACOES = "avaliacoes.txt";

    @Override
    public void salvarDados(DadosSistemaDTO dados, String diretorioDestino) throws IOException {
        if (dados == null) return;

        // Valida o caminho e cria a pasta no disco caso ainda não exista
        Path diretorio = validarDiretorio(diretorioDestino);
        Files.createDirectories(diretorio);

        // Divide o salvamento em três arquivos independentes
        salvarCatalogo(dados.getCatalogo(), diretorio.resolve(ARQUIVO_CATALOGO));
        salvarContasEPerfis(dados.getContas(), diretorio.resolve(ARQUIVO_CONTAS));
        salvarAvaliacoes(dados.getAvaliacoes(), diretorio.resolve(ARQUIVO_AVALIACOES));
    }

    @Override
    public DadosSistemaDTO carregarDados(String diretorioOrigem) throws IOException {
        Path diretorio = validarDiretorio(diretorioOrigem);

        // Se for a primeira execução e a pasta não existir, retorna sistema vazio sem erro
        if (!Files.exists(diretorio)) {
            return new DadosSistemaDTO();
        }

     
         // Carrega o catálogo indexado por ID para servir de referência
        Map<String, Midia> catalogoPorId = carregarCatalogo(diretorio.resolve(ARQUIVO_CATALOGO));

        // Carrega contas e perfis usando o mapa acima para religar os favoritos aos objetos reais
        List<ContaAssinante> contas = carregarContasEPerfis(diretorio.resolve(ARQUIVO_CONTAS), catalogoPorId);

        // Carrega as avaliações e recalcula a média de estrelas de cada obra
        List<Avaliacao> avaliacoes = carregarAvaliacoes(diretorio.resolve(ARQUIVO_AVALIACOES));
        atualizarMediasAvaliacoes(catalogoPorId, avaliacoes);

        return new DadosSistemaDTO(new ArrayList<>(catalogoPorId.values()), contas, avaliacoes);
    }

   
    private void salvarCatalogo(List<Midia> catalogo, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        if (catalogo != null) {
            for (Midia midia : catalogo) {
                // Usa instanceof para identificar a subclasse real e salvar atributos específicos
                if (midia instanceof Filme) {
                    Filme f = (Filme) midia;
                    linhas.add(serializarMidia("FILME", f, f.getDiretor(), String.valueOf(f.getDuracaoMinutos())));
                } else if (midia instanceof Documentario) {
                    Documentario d = (Documentario) midia;
                    linhas.add(serializarMidia("DOC", d, d.getTema(), String.valueOf(d.getDuracaoMinutos())));
                } else if (midia instanceof Serie) {
                    Serie s = (Serie) midia;
                    linhas.add(serializarMidia("SERIE", s, s.getCriador()));

                    // Serializa a hierarquia interna da série (Temporadas e Episódios)
                    for (Temporada temp : s.getTemporadas()) {
                        linhas.add(unirCampos("TEMPORADA", s.getId(), String.valueOf(temp.getNumeroTemporada())));
                        for (Episodio ep : temp.getEpisodios()) {
                            linhas.add(unirCampos("EPISODIO", s.getId(),
                                    String.valueOf(temp.getNumeroTemporada()),
                                    String.valueOf(ep.getNumeroEpisodio()),
                                    ep.getTitulo(),
                                    String.valueOf(ep.getDuracaoMinutos())));
                        }
                    }
                }
            }
        }
        escreverLinhas(arquivo, linhas);
    }

    private Map<String, Midia> carregarCatalogo(Path arquivo) throws IOException {
        // LinkedHashMap permite busca instantânea por ID mantendo a ordem original do arquivo
        Map<String, Midia> catalogoPorId = new LinkedHashMap<>();

        for (String[] c : lerRegistros(arquivo)) {
            if (c.length == 0) continue;

            switch (c[0]) {
                case "FILME":
                case "DOC":
                case "SERIE":
                    Midia m = reconstruirMidia(c);
                    if (m != null) {
                        catalogoPorId.put(m.getId(), m);
                    }
                    break;

                case "TEMPORADA":
                    if (c.length >= 3 && catalogoPorId.get(c[1]) instanceof Serie) {
                        Serie serie = (Serie) catalogoPorId.get(c[1]);
                        obterOuCriarTemporada(serie, converterInteiro(c[2], 1));
                    }
                    break;

                case "EPISODIO":
                    if (c.length >= 6 && catalogoPorId.get(c[1]) instanceof Serie) {
                        Serie serie = (Serie) catalogoPorId.get(c[1]);
                        Temporada temp = obterOuCriarTemporada(serie, converterInteiro(c[2], 1));
                        temp.adicionarEpisodio(new Episodio(
                                converterInteiro(c[3], 1), c[4], converterInteiro(c[5], 0)));
                    }
                    break;
            }
        }
        return catalogoPorId;
    }

    // Evita repetir os atributos comuns de Midia nas três subclasses
    private String serializarMidia(String tipo, Midia m, String... extras) {
        List<String> campos = new ArrayList<>();
        Collections.addAll(campos,
                tipo,
                m.getId(),
                m.getTitulo(),
                m.getSinopse(),
                m.getGenero().name(),
                m.getClassificacao().name(),
                String.valueOf(m.getAnoLancamento()),
                String.format(Locale.US, "%.2f", m.getMediaAvaliacoes()),
                String.valueOf(m.getTotalVisualizacoes()));
        Collections.addAll(campos, extras);
        return unirCampos(campos.toArray(new String[0]));
    }

    // Desserializa a linha de texto de volta para o objeto concreto correspondente
    private Midia reconstruirMidia(String[] c) {
        if (c.length < 10) return null;

        String tipo = c[0];
        String id = c[1];
        String titulo = c[2];
        String sinopse = c[3];
        Genero genero = converterGenero(c[4]);
        ClassificacaoIndicativa classificacao = converterClassificacao(c[5]);
        int ano = converterInteiro(c[6], 2000);
        double media = converterDecimal(c[7], 0.0);
        int views = converterInteiro(c[8], 0);

        Midia midia = null;
        if ("FILME".equals(tipo) && c.length >= 11) {
            midia = new Filme(id, titulo, sinopse, genero, classificacao, ano, c[9], converterInteiro(c[10], 0));
        } else if ("DOC".equals(tipo) && c.length >= 11) {
            midia = new Documentario(id, titulo, sinopse, genero, classificacao, ano, c[9], converterInteiro(c[10], 0));
        } else if ("SERIE".equals(tipo) && c.length >= 10) {
            midia = new Serie(id, titulo, sinopse, genero, classificacao, ano, c[9]);
        }

        if (midia != null) {
            midia.setMediaAvaliacoes(media);
            midia.setTotalVisualizacoes(views);
        }
        return midia;
    }

    // Garante que temporadas não sejam duplicadas ao carregar episódios
    private Temporada obterOuCriarTemporada(Serie serie, int numeroTemporada) {
        for (Temporada t : serie.getTemporadas()) {
            if (t.getNumeroTemporada() == numeroTemporada) return t;
        }
        Temporada nova = new Temporada(numeroTemporada);
        serie.adicionarTemporada(nova);
        return nova;
    }

  
    private void salvarContasEPerfis(List<ContaAssinante> contas, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        if (contas != null) {
            for (ContaAssinante conta : contas) {
                linhas.add(unirCampos("CONTA", conta.getEmail(), conta.getSenha(), conta.getPlano().name()));

                for (Perfil perfil : conta.getPerfis()) {
                    String tipoPerfil = perfil.isInfantil() ? "INFANTIL" : "ADULTO";
                    linhas.add(unirCampos("PERFIL", conta.getEmail(), perfil.getNome(), tipoPerfil));

                    // Salva apenas o ID da mídia para não duplicar dados do catálogo
                    for (Midia fav : perfil.getFavoritos()) {
                        linhas.add(unirCampos("FAV", conta.getEmail(), perfil.getNome(), fav.getId()));
                    }
                    for (Map.Entry<String, Integer> hist : perfil.getHistoricoProgresso().entrySet()) {
                        linhas.add(unirCampos("HIST", conta.getEmail(), perfil.getNome(),
                                hist.getKey(), String.valueOf(hist.getValue())));
                    }
                }
            }
        }
        escreverLinhas(arquivo, linhas);
    }

    private List<ContaAssinante> carregarContasEPerfis(Path arquivo, Map<String, Midia> catalogoPorId) throws IOException {
        Map<String, ContaAssinante> contasPorEmail = new LinkedHashMap<>();

        for (String[] c : lerRegistros(arquivo)) {
            if (c.length == 0) continue;

            switch (c[0]) {
                case "CONTA":
                    if (c.length >= 4) {
                        ContaAssinante conta = new ContaAssinante(c[1], c[2], converterPlano(c[3]));
                        contasPorEmail.put(c[1].toLowerCase(), conta);
                    }
                    break;

                case "PERFIL":
                    if (c.length >= 4) {
                        ContaAssinante conta = contasPorEmail.get(c[1].toLowerCase());
                        if (conta != null) {
                            Perfil perfil = "INFANTIL".equals(c[3])
                                    ? new PerfilInfantil(c[2])
                                    : new PerfilAdulto(c[2]);
                            try {
                                conta.adicionarPerfil(perfil);
                            } catch (LimitePerfisExcedidoException ignored) {
                                // Evita travar o carregamento se o arquivo violar o limite do plano
                            }
                        }
                    }
                    break;

                case "FAV":
                    if (c.length >= 4) {
                        Perfil perfil = buscarPerfil(contasPorEmail, c[1], c[2]);
                        Midia midia = catalogoPorId.get(c[3]); // Reconecta o ID ao objeto real
                        if (perfil != null && midia != null) {
                            perfil.adicionarFavorito(midia);
                        }
                    }
                    break;

                case "HIST":
                    if (c.length >= 5) {
                        Perfil perfil = buscarPerfil(contasPorEmail, c[1], c[2]);
                        Midia midia = catalogoPorId.get(c[3]);
                        if (perfil != null && midia != null) {
                            perfil.registrarProgresso(midia, converterInteiro(c[4], 0));
                        }
                    }
                    break;
            }
        }
        return new ArrayList<>(contasPorEmail.values());
    }

    private Perfil buscarPerfil(Map<String, ContaAssinante> contasPorEmail, String email, String nomePerfil) {
        ContaAssinante conta = contasPorEmail.get(email.toLowerCase());
        return conta != null ? conta.buscarPerfil(nomePerfil) : null;
    }

    private void salvarAvaliacoes(List<Avaliacao> avaliacoes, Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        if (avaliacoes != null) {
            for (Avaliacao a : avaliacoes) {
                linhas.add(unirCampos("AVAL", a.getIdMidia(), a.getEmailUsuario(),
                        String.valueOf(a.getEstrelas()), a.getComentario()));
            }
        }
        escreverLinhas(arquivo, linhas);
    }

    private List<Avaliacao> carregarAvaliacoes(Path arquivo) throws IOException {
        List<Avaliacao> lista = new ArrayList<>();
        for (String[] c : lerRegistros(arquivo)) {
            if (c.length >= 5 && "AVAL".equals(c[0])) {
                try {
                    lista.add(new Avaliacao(c[1], c[2], converterInteiro(c[3], 5), c[4]));
                } catch (IllegalArgumentException ignored) {
                    // Ignora registros inválidos sem interromper a leitura
                }
            }
        }
        return lista;
    }

    // Garante integridade recalculando a média de estrelas com base nas avaliações reais
    private void atualizarMediasAvaliacoes(Map<String, Midia> catalogoPorId, List<Avaliacao> avaliacoes) {
        Map<String, Integer> somaEstrelas = new HashMap<>();
        Map<String, Integer> totalAvaliacoes = new HashMap<>();

        for (Avaliacao a : avaliacoes) {
            String id = a.getIdMidia();
            somaEstrelas.put(id, somaEstrelas.getOrDefault(id, 0) + a.getEstrelas());
            totalAvaliacoes.put(id, totalAvaliacoes.getOrDefault(id, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : somaEstrelas.entrySet()) {
            Midia midia = catalogoPorId.get(entry.getKey());
            if (midia != null) {
                double media = (double) entry.getValue() / totalAvaliacoes.get(entry.getKey());
                midia.setMediaAvaliacoes(media);
            }
        }
    }

    
    // try-with-resources garante o fechamento automático do arquivo mesmo em caso de erro
    private void escreverLinhas(Path arquivo, List<String> linhas) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            for (String linha : linhas) {
                escritor.write(linha);
                escritor.newLine();
            }
        }
    }

    private List<String[]> lerRegistros(Path arquivo) throws IOException {
        List<String[]> registros = new ArrayList<>();
        if (!Files.exists(arquivo)) return registros;

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) continue;
                // O limite -1 preserva colunas vazias no final da linha 
                String[] colunas = linha.split(";", -1);
                for (int i = 0; i < colunas.length; i++) {
                    colunas[i] = desescaparTexto(colunas[i]);
                }
                registros.add(colunas);
            }
        }
        return registros;
    }

    private Path validarDiretorio(String diretorio) {
        if (diretorio == null || diretorio.trim().isEmpty()) {
            throw new IllegalArgumentException("O diretório de persistência não pode ser vazio.");
        }
        return Paths.get(diretorio);
    }

    private String unirCampos(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(";");
            sb.append(escaparTexto(campos[i]));
        }
        return sb.toString();
    }

    // Impede que ';' ou quebras de linha dentro de sinopses/comentários corrompam as colunas
    private String escaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%", "%25")
                    .replace(";", "%3B")
                    .replace("\r", "%0D")
                    .replace("\n", "%0A");
    }

    private String desescaparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace("%0A", "\n")
                    .replace("%0D", "\r")
                    .replace("%3B", ";")
                    .replace("%25", "%");
    }

    // Conversores seguros evitam que um dado corrompido no .txt derrube o programa
    private Genero converterGenero(String valor) {
        try { return Genero.valueOf(valor); } catch (Exception e) { return Genero.DRAMA; }
    }

    private ClassificacaoIndicativa converterClassificacao(String valor) {
        try { return ClassificacaoIndicativa.valueOf(valor); } catch (Exception e) { return ClassificacaoIndicativa.LIVRE; }
    }

    private TipoPlano converterPlano(String valor) {
        try { return TipoPlano.valueOf(valor); } catch (Exception e) { return TipoPlano.BASICO; }
    }

    private int converterInteiro(String valor, int padrao) {
        try { return Integer.parseInt(valor); } catch (Exception e) { return padrao; }
    }

    private double converterDecimal(String valor, double padrao) {
        try { return Double.parseDouble(valor.replace(",", ".")); } catch (Exception e) { return padrao; }
    }
}
