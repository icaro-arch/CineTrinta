# Diagramas de Classes UML - CineTrinta

[Voltar para o README](../README.md) | [Ver Fluxogramas](fluxogramas.md)

Documentação das classes, interfaces, enums e relacionamentos implementados em `src/br/ufc/cinetrinta`.

Notação utilizada nos diagramas Mermaid:
- `<<abstract>>`, `<<interface>>`, `<<enumeration>>`, `<<record>>`: estereótipos das classes.
- `<|--`: herança (`extends`).
- `<|..`: implementação de interface (`implements`).
- `*--`: composição.
- `o--`: agregação.
- `-->` / `..>`: associação e dependência.

## 1. Visão Geral dos Pacotes

```mermaid
flowchart TB
    main["br.ufc.cinetrinta.main\nMain"]
    ui["br.ufc.cinetrinta.ui\nTelaPrincipalController, telas, componentes, reprodutor, tema"]
    player["br.ufc.cinetrinta.player\nMotorReproducao, PlayerListener, EstadoPlayer"]
    catalogo["br.ufc.cinetrinta.catalogo\nMidia, Filme, Documentario, Serie, Temporada, Episodio,\nRepositorioCatalogo, CatalogoDemonstracao"]
    usuarios["br.ufc.cinetrinta.usuarios\nContaAssinante, TipoPlano, Perfil, PerfilAdulto,\nPerfilInfantil, GerenciadorUsuarios"]
    engajamento["br.ufc.cinetrinta.engajamento\nAvaliacao, ServicoAvaliacaoEFavoritos, GeradorRelatorios"]
    persistencia["br.ufc.cinetrinta.persistencia\nPersistenciaService, PersistenciaArquivoTexto, DadosSistemaDTO"]
    exceptions["br.ufc.cinetrinta.exceptions\nLimitePerfis, ClassificacaoIndicativa,\nConsumoMinimoInsuficiente, FavoritoDuplicado"]

    main --> ui
    main --> persistencia
    main --> catalogo
    main --> usuarios
    main --> engajamento
    main --> player

    ui --> catalogo
    ui --> usuarios
    ui --> engajamento
    ui --> persistencia
    ui --> player
    ui --> exceptions

    player --> catalogo
    player --> usuarios
    player --> exceptions

    engajamento --> catalogo
    engajamento --> usuarios
    engajamento --> exceptions

    usuarios --> catalogo
    usuarios --> exceptions

    persistencia --> catalogo
    persistencia --> usuarios
    persistencia --> engajamento
```

## 2. Módulo Catálogo (`br.ufc.cinetrinta.catalogo` - RF01)

Responsável: Davi Osugi Alencar Ferreira Gomes (`CatalogoDemonstracao` mantido por Paulo Ícaro Matias Franco para carga de demonstração).

```mermaid
classDiagram
    direction TB

    class Genero {
        <<enumeration>>
        ACAO
        COMEDIA
        DRAMA
        FICCAO_CIENTIFICA
        TERROR
        DOCUMENTARIO
        ANIMACAO
        -String descricao
        +getDescricao() String
        +toString() String
    }

    class ClassificacaoIndicativa {
        <<enumeration>>
        LIVRE
        DEZ_ANOS
        DOZE_ANOS
        QUATORZE_ANOS
        DEZESSEIS_ANOS
        DEZOITO_ANOS
        -int idadeMinima
        -String rotulo
        +getIdadeMinima() int
        +getRotulo() String
        +toString() String
    }

    class Midia {
        <<abstract>>
        -String id
        -String titulo
        -String sinopse
        -Genero genero
        -ClassificacaoIndicativa classificacao
        -int anoLancamento
        -String caminhoPoster
        -String caminhoMidia
        -double mediaAvaliacoes
        -int totalVisualizacoes
        +Midia(id, titulo, sinopse, genero, classificacao, ano, poster, midia)
        +incrementarVisualizacoes() void
        +getDuracaoTotalMinutos()* int
        +getTipoMidia()* String
        +equals(Object objeto) boolean
        +hashCode() int
        +toString() String
    }

    class Filme {
        -String diretor
        -int duracaoMinutos
        +getDiretor() String
        +setDiretor(String diretor) void
        +getDuracaoMinutos() int
        +setDuracaoMinutos(int duracaoMinutos) void
        +getDuracaoTotalMinutos() int
        +getTipoMidia() String
    }

    class Documentario {
        -String temaAbordado
        -int duracaoMinutos
        +getTemaAbordado() String
        +setTemaAbordado(String temaAbordado) void
        +getDuracaoMinutos() int
        +setDuracaoMinutos(int duracaoMinutos) void
        +getDuracaoTotalMinutos() int
        +getTipoMidia() String
    }

    class Serie {
        -String criador
        -List~Temporada~ temporadas
        +adicionarTemporada(Temporada t) void
        +getCriador() String
        +setCriador(String criador) void
        +getTemporadas() List~Temporada~
        +setTemporadas(List~Temporada~ temporadas) void
        +getQuantidadeTotalEpisodios() int
        +getDuracaoTotalMinutos() int
        +getTipoMidia() String
    }

    class Temporada {
        -int numeroTemporada
        -List~Episodio~ episodios
        +Temporada(int numeroTemporada)
        +adicionarEpisodio(Episodio ep) void
        +getEpisodios() List~Episodio~
        +getNumeroTemporada() int
        +getDuracaoTotalTemporada() int
    }

    class Episodio {
        -int numeroEpisodio
        -String titulo
        -String resumo
        -int duracaoMinutos
        -String caminhoMidia
        +Episodio(numero, titulo, resumo, duracao, caminhoMidia)
        +getNumeroEpisodio() int
        +getTitulo() String
        +getResumo() String
        +getDuracaoMinutos() int
        +getCaminhoMidia() String
        +toString() String
    }

    class RepositorioCatalogo {
        -List~Midia~ acervo
        +cadastrarMidia(Midia midia) void
        +atualizarMidia(String id, Midia novosDados) boolean
        +removerMidia(String id) boolean
        +buscarPorId(String id) Midia
        +buscarPorTitulo(String termoBusca) List~Midia~
        +filtrarPorGenero(Genero genero) List~Midia~
        +filtrarPorAno(int ano) List~Midia~
        +listarTodas() List~Midia~
    }

    class CatalogoDemonstracao {
        +popular(RepositorioCatalogo repositorio)$ int
    }

    Midia <|-- Filme
    Midia <|-- Documentario
    Midia <|-- Serie
    Midia --> Genero
    Midia --> ClassificacaoIndicativa
    Serie "1" *-- "0..*" Temporada
    Temporada "1" *-- "0..*" Episodio
    RepositorioCatalogo "1" o-- "0..*" Midia
    CatalogoDemonstracao ..> RepositorioCatalogo : popula acervo demo
```

## 3. Módulo Usuários, Planos e Perfis (`br.ufc.cinetrinta.usuarios` - RF02 / RN01 / RN02)

Responsável: João Cauã Barbosa Silva.

```mermaid
classDiagram
    direction TB

    class TipoPlano {
        <<enumeration>>
        BASICO
        PADRAO
        PREMIUM
        -String nome
        -int limiteMaximoPerfis
        -double valorMensalidade
        +getNome() String
        +getLimiteMaximoPerfis() int
        +getValorMensalidade() double
        +toString() String
    }

    class ContaAssinante {
        -String email
        -String senha
        -String nomeTitular
        -TipoPlano plano
        -List~Perfil~ perfis
        +ContaAssinante(email, senha, nomeTitular, plano)
        +alterarPlano(TipoPlano novoPlano) void
        +validarLimitePerfis() void
        +adicionarPerfil(Perfil novoPerfil) void
        +removerPerfil(String nomePerfil) boolean
        +buscarPerfil(String nomePerfil) Perfil
        +getPerfis() List~Perfil~
    }

    class Perfil {
        <<abstract>>
        -String nome
        -Set~Midia~ minhaListaFavoritos
        -Map~String, Integer~ historicoTempoAssistido
        +Perfil(String nome)
        +getNome() String
        +setNome(String nome) void
        +getMinhaListaFavoritos() Set~Midia~
        +getHistoricoTempoAssistido() Map~String, Integer~
        +registrarProgresso(String idMidia, int minutosAssistidos) void
        +getMinutosAssistidos(String idMidia) int
        +podeAcessarMidia(Midia midia)* boolean
        +isInfantil()* boolean
    }

    class PerfilAdulto {
        +PerfilAdulto(String nome)
        +podeAcessarMidia(Midia midia) boolean
        +isInfantil() boolean
    }

    class PerfilInfantil {
        +PerfilInfantil(String nome)
        +podeAcessarMidia(Midia midia) boolean
        +isInfantil() boolean
    }

    class GerenciadorUsuarios {
        -Map~String, ContaAssinante~ contasPorEmail
        +cadastrarConta(ContaAssinante novaConta) boolean
        +autenticar(String email, String senha) ContaAssinante
        +buscarPorEmail(String email) ContaAssinante
        +removerConta(String email) boolean
        +listarTodasContas() List~ContaAssinante~
        +validarAcessoEtario(Perfil perfil, Midia midia) void
    }

    class Midia {
        <<abstract>>
    }

    class LimitePerfisExcedidoException
    class ClassificacaoIndicativaException

    Perfil <|-- PerfilAdulto
    Perfil <|-- PerfilInfantil
    ContaAssinante --> TipoPlano
    ContaAssinante "1" *-- "0..5" Perfil : respeita RN01
    Perfil "0..*" o-- "0..*" Midia : favoritos
    GerenciadorUsuarios "1" o-- "0..*" ContaAssinante
    ContaAssinante ..> LimitePerfisExcedidoException : throws
    GerenciadorUsuarios ..> ClassificacaoIndicativaException : throws
```

## 4. Módulo Engajamento e Relatórios (`br.ufc.cinetrinta.engajamento` - RF03 / RN03)

Responsável: Gustavo Nicolas Teixeira Pinheiro.

```mermaid
classDiagram
    direction TB

    class Avaliacao {
        -String idMidia
        -String nomePerfilAutor
        -int estrelas
        -String comentario
        +Avaliacao(idMidia, nomePerfilAutor, estrelas, comentario)
        +getIdMidia() String
        +setIdMidia(String idMidia) void
        +getNomePerfilAutor() String
        +setNomePerfilAutor(String nomePerfilAutor) void
        +getEstrelas() int
        +setEstrelas(int estrelas) void
        +getComentario() String
        +setComentario(String comentario) void
        +toString() String
    }

    class ServicoAvaliacaoEFavoritos {
        -List~Avaliacao~ todasAvaliacoes
        +registrarAvaliacao(Perfil, Midia, int, String) void
        +calcularMediaAvaliacoes(String idMidia) double
        +listarAvaliacoesDaMidia(String idMidia) List~Avaliacao~
        +buscarAvaliacaoDoPerfil(String idMidia, String nomePerfil) Avaliacao
        +listarTodasAvaliacoes() List~Avaliacao~
        +carregarAvaliacoes(List~Avaliacao~ avaliacoes) void
        +adicionarAosFavoritos(Perfil perfil, Midia midia) void
        +removerDosFavoritos(Perfil perfil, Midia midia) void
    }

    class GeradorRelatorios {
        +gerarTop10MaisAssistidos(List~Midia~ catalogo) List~Midia~
        +gerarTop10MaisBemAvaliados(List~Midia~ catalogo) List~Midia~
        +gerarConsumoPorGenero(List~Midia~ catalogo) Map~Genero, Integer~
        +calcularResumoFinanceiro(List~ContaAssinante~ contas) ResumoFinanceiro
        +gerarRelatorioFinanceiro(List~ContaAssinante~ contas) String
    }

    class ResumoFinanceiro {
        <<record>>
        +int totalContas
        +double faturamentoTotal
        +Map~TipoPlano, Integer~ contasPorPlano
    }

    class ConsumoMinimoInsuficienteException
    class FavoritoDuplicadoException

    ServicoAvaliacaoEFavoritos "1" *-- "0..*" Avaliacao
    ServicoAvaliacaoEFavoritos ..> ConsumoMinimoInsuficienteException : throws
    ServicoAvaliacaoEFavoritos ..> FavoritoDuplicadoException : throws
    GeradorRelatorios *-- ResumoFinanceiro
```

## 5. Módulo Persistência (`br.ufc.cinetrinta.persistencia` - RF04)

Responsável: Samuel Lucas Oliveira Santos.

```mermaid
classDiagram
    direction TB

    class PersistenciaService {
        <<interface>>
        +salvarDados(DadosSistemaDTO dados, String diretorioDestino) void
        +carregarDados(String diretorioOrigem) DadosSistemaDTO
    }

    class DadosSistemaDTO {
        -List~Midia~ catalogo
        -List~ContaAssinante~ contas
        -List~Avaliacao~ avaliacoes
        +DadosSistemaDTO()
        +DadosSistemaDTO(catalogo, contas, avaliacoes)
        +getCatalogo() List~Midia~
        +setCatalogo(List~Midia~ catalogo) void
        +getContas() List~ContaAssinante~
        +setContas(List~ContaAssinante~ contas) void
        +getAvaliacoes() List~Avaliacao~
        +setAvaliacoes(List~Avaliacao~ avaliacoes) void
    }

    class PersistenciaArquivoTexto {
        -String ARQUIVO_CATALOGO$
        -String ARQUIVO_CONTAS$
        -String ARQUIVO_AVALIACOES$
        +salvarDados(DadosSistemaDTO dados, String diretorioDestino) void
        +carregarDados(String diretorioOrigem) DadosSistemaDTO
    }

    PersistenciaService <|.. PersistenciaArquivoTexto
    PersistenciaService ..> DadosSistemaDTO
    PersistenciaArquivoTexto ..> DadosSistemaDTO : salva/carrega UTF-8
```

Arquivos gerados no diretório `dados/`:
- `catalogo.txt`: registros `FILME`, `DOC`, `SERIE`, `TEMPORADA` e `EPISODIO`.
- `contas_perfis.txt`: registros `CONTA`, `PERFIL` (`ADULTO`/`INFANTIL`), `FAV` e `HIST`.
- `avaliacoes.txt`: registros `AVAL`, com recálculo automático da média das mídias na carga.

## 6. Player, Interface Gráfica e Inicialização (`player`, `ui`, `main` - RF05 / RF06)

Responsável: Paulo Ícaro Matias Franco.

```mermaid
classDiagram
    direction TB

    class EstadoPlayer {
        <<enumeration>>
        PARADO
        REPRODUZINDO
        PAUSADO
        FINALIZADO
    }

    class PlayerListener {
        <<interface>>
        +onEstadoAlterado(EstadoPlayer novoEstado, Midia midiaAtual) void
        +onProgressoAtualizado(int minutoAtual, int duracaoTotal) void
        +onEpisodioAvancado(String nomeProximoEpisodio) void
    }

    class MotorReproducao {
        -EstadoPlayer estadoAtual
        -Midia midiaEmReproducao
        -Perfil perfilAtivo
        -int minutoAtual
        -int indiceTemporadaAtual
        -int indiceEpisodioAtual
        -List~PlayerListener~ listeners
        +adicionarListener(PlayerListener ouvinte) void
        +removerListener(PlayerListener ouvinte) void
        +iniciarReproducao(Perfil perfil, Midia midia) void
        +iniciarReproducao(Perfil perfil, Midia midia, int indTemp, int indEp) void
        +pausar() void
        +retomar() void
        +reiniciarDoInicio() void
        +avancar(int minutos) void
        +retroceder(int minutos) void
        +definirMinutoAtual(int minuto) void
        +selecionarEpisodio(int indTemp, int indEp) void
        +parar() void
        +finalizar() void
        +temProximoEpisodio() boolean
        +obterIndicesProximoEpisodio() int[]
        +calcularMinutosAnteriores(Serie, int, int)$ int
        +getTemporadaAtual() Temporada
        +getEpisodioAtual() Episodio
        +getDuracaoSessaoAtual() int
        +getEstadoAtual() EstadoPlayer
        +getMidiaEmReproducao() Midia
        +getMinutoAtual() int
    }

    class DialogoReprodutorCineTrinta {
        -MotorReproducao motor
        -MotorVlcEmbutido motorVlc
        +onEstadoAlterado(EstadoPlayer, Midia) void
        +onProgressoAtualizado(int, int) void
        +onEpisodioAvancado(String) void
    }

    class MotorVlcEmbutido {
        +estaDisponivel()$ boolean
        +reproduzirArquivo(...) void
        +pausar() void
        +retomar() void
        +parar() void
        +liberar() void
    }

    class TelaPrincipalController {
        -RepositorioCatalogo repositorioCatalogo
        -GerenciadorUsuarios gerenciadorUsuarios
        -ServicoAvaliacaoEFavoritos servicoEngajamento
        -GeradorRelatorios geradorRelatorios
        -PersistenciaService persistenciaService
        -MotorReproducao motorReproducao
        -ContaAssinante contaLogada
        -Perfil perfilAtivo
        +TelaPrincipalController(...)
    }

    class Main {
        -String DIRETORIO_DADOS$
        +main(String[] args)$ void
    }

    MotorReproducao --> EstadoPlayer
    MotorReproducao "1" o-- "0..*" PlayerListener : notifica
    PlayerListener <|.. DialogoReprodutorCineTrinta
    DialogoReprodutorCineTrinta --> MotorReproducao
    DialogoReprodutorCineTrinta --> MotorVlcEmbutido
    TelaPrincipalController --> MotorReproducao
    TelaPrincipalController ..> DialogoReprodutorCineTrinta : abre modal
    Main ..> TelaPrincipalController : inicia na EDT
```

### Organização interna do pacote `br.ufc.cinetrinta.ui`

| Subpacote | Classes | Papel |
| :--- | :--- | :--- |
| `ui/` | `TelaPrincipalController` | Janela principal (`JFrame`) com `CardLayout` gerenciando o fluxo entre telas, sessão ativa e persistência |
| `ui/tema/` | `TemaCineTrinta` | Paleta de cores, fontes, estilos de controles Swing e formatadores |
| `ui/componentes/` | `AlertasInterface`, `BotaoEstilizado`, `CartaoPoster`, `GerenciadorGradeResponsiva`, `GerenciadorLayoutQuebra`, `PainelDestaque`, `RenderizadorArteProcedural` | Componentes reutilizáveis, layouts responsivos, carregamento de capas/backdrops (com capa padrão) e avatares |
| `ui/reprodutor/` | `DialogoReprodutorCineTrinta`, `ComponentesHudReprodutor`, `MotorVlcEmbutido`, `AuxiliarArquivoMidia` | Janela do reprodutor, controles de HUD, decodificação via VLCJ portátil e fallback para player do SO |
| `ui/telas/` | `PainelAbertura`, `PainelAutenticacao`, `PainelSelecaoPerfil`, `PainelCatalogo`, `BarraNavegacaoCatalogo`, `FabricaSecoesCatalogo`, `PainelMinhasMidias`, `DialogoDetalhesMidia`, `SecaoTemporadasMidia`, `SecaoAvaliacoesMidia`, `PainelAdministracao`, `PainelCrudCatalogoAdmin` | Telas e diálogos do fluxo de abertura, autenticação, perfis, catálogo, detalhes e administração |

## 7. Hierarquia de Exceções (`br.ufc.cinetrinta.exceptions`)

```mermaid
classDiagram
    direction TB

    class Exception {
        <<java.lang>>
    }

    class LimitePerfisExcedidoException {
        +LimitePerfisExcedidoException(String mensagem)
    }

    class ClassificacaoIndicativaException {
        +ClassificacaoIndicativaException(String mensagem)
    }

    class ConsumoMinimoInsuficienteException {
        +ConsumoMinimoInsuficienteException(String mensagem)
    }

    class FavoritoDuplicadoException {
        +FavoritoDuplicadoException(String mensagem)
    }

    Exception <|-- LimitePerfisExcedidoException
    Exception <|-- ClassificacaoIndicativaException
    Exception <|-- ConsumoMinimoInsuficienteException
    Exception <|-- FavoritoDuplicadoException
```
