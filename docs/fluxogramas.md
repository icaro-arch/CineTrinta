# Fluxogramas e Máquina de Estados - CineTrinta

[Voltar para o README](../README.md) | [Ver Diagramas de Classes UML](diagrama-de-classes.md)

Fluxos principais dos requisitos funcionais (RF01-RF06), regras de negócio (RN01-RN03) e ciclo de vida do reprodutor no sistema atual.

## 1. Inicialização e Persistência em Arquivos (RF04)

### 1.1 Carga Inicial

```mermaid
flowchart TD
    A(["Main.main()"]) --> B["Instancia PersistenciaArquivoTexto, RepositorioCatalogo,\nGerenciadorUsuarios, ServicoAvaliacaoEFavoritos,\nGeradorRelatorios e MotorReproducao"]
    B --> C["persistencia.carregarDados('dados')"]
    C --> D{"Diretório 'dados' existe?"}
    D -->|"Não"| E["Retorna DadosSistemaDTO vazio"]
    D -->|"Sim"| F["Lê catalogo.txt, contas_perfis.txt e avaliacoes.txt\ne recalcula médias das avaliações"]
    E --> G["Popula repositórios em memória"]
    F --> G
    G --> H{"Contas cadastradas está vazio?"}
    H -->|"Sim"| I["inicializarContasPadrao()\nCria icaro@cinetrinta.com e demo@cinetrinta.com"]
    H -->|"Não"| J["Mantém contas carregadas"]
    I --> K["Inicia TelaPrincipalController na EDT\n(PainelAbertura -> PainelAutenticacao)"]
    J --> K
```

### 1.2 Salvamento Automático e Encerramento

```mermaid
flowchart TD
    A(["Evento de alteração ou fechamento da janela"]) --> B{"Encerrando aplicação?"}
    B -->|"Sim"| C{"motorReproducao != PARADO?"}
    C -->|"Sim"| D["motorReproducao.parar()"]
    C -->|"Não"| E["Monta DadosSistemaDTO"]
    D --> E
    B -->|"Não"| E
    E --> F["PersistenciaArquivoTexto.salvarDados(dto, 'dados')"]
    F --> G["Grava catalogo.txt, contas_perfis.txt e avaliacoes.txt em UTF-8"]
    G --> H{"Encerrando aplicação?"}
    H -->|"Sim"| I["dispose() e System.exit(0)"]
    H -->|"Não"| J(["Continua execução"])
```

## 2. Autenticação, Planos e Gestão de Perfis (RF02 / RN01)

```mermaid
flowchart TD
    A(["PainelAbertura concluído"]) --> B["PainelAutenticacao"]
    B --> C{"Ação escolhida"}

    C -->|"Entrar"| D["gerenciadorUsuarios.autenticar(email, senha)"]
    D --> E{"Credenciais válidas?"}
    E -->|"Não"| F["Exibe mensagem de erro"] --> B
    E -->|"Sim"| G["Define contaLogada e abre PainelSelecaoPerfil"]

    C -->|"Criar Conta"| H["Escolhe TipoPlano e cadastra ContaAssinante\ncom PerfilAdulto inicial"]
    H --> I{"E-mail disponível?"}
    I -->|"Não"| F
    I -->|"Sim"| J["Salva dados"] --> G

    C -->|"Modo Administrador"| ADM(["PainelAdministracao"])

    G --> K{"Ação em PainelSelecaoPerfil"}
    K -->|"Selecionar Perfil"| CAT(["PainelCatalogo com perfilAtivo"])
    K -->|"Novo Perfil"| L["conta.validarLimitePerfis() e conta.adicionarPerfil()"]
    L --> M{"RN01 respeitada?"}
    M -->|"Não"| N["Captura LimitePerfisExcedidoException\ne exibe alerta"] --> G
    M -->|"Sim"| O["Salva e reconstrói cartões"] --> G

    K -->|"Gerenciar Perfis"| P["Remove perfil selecionado com confirmação"] --> O
    K -->|"Minha Conta"| Q["Edita titular/senha, altera plano (RN01)\nou exclui conta"] --> R{"Conta excluída?"}
    R -->|"Sim"| S["Remove conta, limpa sessão e salva"] --> B
    R -->|"Não"| O
    K -->|"Trocar Conta"| B
```

## 3. Catálogo (RF01), Bloqueio Parental (RN02) e Player (RF06)

### 3.1 Navegação, Busca e Acesso à Obra

```mermaid
flowchart TD
    A(["PainelCatalogo"]) --> B{"Ação do usuário"}
    B -->|"Abas / Busca"| C["Filtra por tipo, gênero, ano, título ou autoria\n(Início, Séries, Filmes, Documentários, Minhas Mídias)"] --> A
    B -->|"Favoritar"| D["AlertasInterface.alternarFavorito()"] --> A
    B -->|"Trocar Perfil"| E(["PainelSelecaoPerfil"])
    B -->|"Abrir Detalhes ou Assistir"| F["gerenciadorUsuarios.validarAcessoEtario(perfilAtivo, midia)"]
    F --> G{"PerfilInfantil e idadeMinima > 12?"}
    G -->|"Sim (RN02)"| H["Lança ClassificacaoIndicativaException\ne exibe Bloqueio Parental"] --> A
    G -->|"Não"| I{"Ação solicitada"}
    I -->|"Detalhes"| J["Abre DialogoDetalhesMidia\n(sinopse, temporadas/episódios, favoritos e avaliações)"]
    I -->|"Assistir"| K(["Fluxo do MotorReproducao"])
    J -->|"Clicar Assistir"| K
```

### 3.2 Reprodução, Progresso e Avanço de Episódio

```mermaid
flowchart TD
    A(["iniciarReproducao(perfil, midia [, indTemp, indEp])"]) --> B{"Outra mídia em reprodução?"}
    B -->|"Sim"| C["parar() encerra sessão anterior"]
    B -->|"Não"| D["Valida RN02: perfil.podeAcessarMidia(midia)"]
    C --> D
    D --> E{"Acesso permitido?"}
    E -->|"Não"| F["Lança ClassificacaoIndicativaException"]
    E -->|"Sim"| G["Retoma progresso salvo (ou episódio selecionado)\ne incrementa totalVisualizacoes"]
    G --> H["Abre DialogoReprodutorCineTrinta (PlayerListener)"]
    H --> I{"Arquivo local válido + MotorVlcEmbutido disponível?"}
    I -->|"Sim"| J["Reprodução real via libVLC portátil"]
    I -->|"Não"| K["Reprodução simulada cronometrada\n(com opção Abrir Vídeo Real se houver arquivo)"]
    J --> L["Atualiza minutoAtual e perfil.registrarProgresso()"]
    K --> L
    L --> M{"Chegou ao fim da sessão?"}
    M -->|"Não"| L
    M -->|"Sim"| N["motor.finalizar()"]
    N --> O{"É Série e existe próximo episódio?"}
    O -->|"Sim"| P["Avança temporada/episódio,\nnotifica onEpisodioAvancado() e retoma"] --> I
    O -->|"Não"| Q["Estado FINALIZADO -> salva dados ao fechar"]
```

## 4. Máquina de Estados do Player (`EstadoPlayer` - RF06)

```mermaid
stateDiagram-v2
    [*] --> PARADO

    PARADO --> REPRODUZINDO : iniciarReproducao() [RN02 OK]

    REPRODUZINDO --> PAUSADO : pausar()
    REPRODUZINDO --> PARADO : parar()
    REPRODUZINDO --> REPRODUZINDO : avancar() / retroceder() / reiniciarDoInicio() / selecionarEpisodio()
    REPRODUZINDO --> REPRODUZINDO : finalizar() [Série com próximo episódio]
    REPRODUZINDO --> FINALIZADO : finalizar() [Filme, Documentário ou último episódio]

    PAUSADO --> REPRODUZINDO : retomar() / reiniciarDoInicio()
    PAUSADO --> PARADO : parar()
    PAUSADO --> FINALIZADO : finalizar() [sem próximo episódio]

    FINALIZADO --> REPRODUZINDO : iniciarReproducao() / reiniciarDoInicio()
    FINALIZADO --> PARADO : parar()
```

## 5. Engajamento (RN03) e Painel Administrativo (RF01 / RF03)

### 5.1 Favoritos e Avaliações

```mermaid
flowchart TD
    A(["DialogoDetalhesMidia / SecaoAvaliacoesMidia"]) --> B{"Ação de engajamento"}

    B -->|"Adicionar aos Favoritos"| C["servico.adicionarAosFavoritos(perfil, midia)"]
    C --> D{"Já existe na Minha Lista?"}
    D -->|"Sim"| E["Lança FavoritoDuplicadoException (RN03)"]
    D -->|"Não"| F["Adiciona à lista do perfil e salva"]

    B -->|"Publicar / Atualizar Avaliação"| G["servico.registrarAvaliacao(perfil, midia, estrelas, comentario)"]
    G --> H{"duracaoTotal > 0 e assistido >= 20%?"}
    H -->|"Não (RN03)"| I["Lança ConsumoMinimoInsuficienteException\n(ou IllegalArgumentException se duração inválida)"]
    H -->|"Sim"| J{"Perfil já avaliou esta obra?"}
    J -->|"Sim"| K["Atualiza nota e comentário existentes\nsem duplicar registro"]
    J -->|"Não"| L["Cria nova Avaliacao (valida 1..5 estrelas)\ne adiciona à lista"]
    K --> M["Recalcula mediaAvaliacoes da mídia e salva"]
    L --> M
```

### 5.2 Painel Administrativo (Catálogo, Relatórios e Contas)

```mermaid
flowchart TD
    A(["PainelAdministracao"]) --> B{"Área utilizada"}

    B -->|"Catálogo (PainelCrudCatalogoAdmin)"| C["Cadastrar, editar ou remover Filme, Série (temporadas/episódios)\nou Documentário; opção Adicionar Catálogo Demo"]
    C --> D["Atualiza RepositorioCatalogo, sincroniza favoritos e salva"]

    B -->|"Relatórios (GeradorRelatorios)"| E["Top 10 com seletor:\nMais Assistidos ou Mais Bem Avaliados"]
    B -->|"Relatórios (GeradorRelatorios)"| F["Gráfico Consumo por Gênero\ne resumo financeiro por TipoPlano"]

    B -->|"Contas Cadastradas"| G{"Ação na conta"}
    G -->|"Alterar Plano"| H["conta.alterarPlano(novoPlano)"]
    H --> I{"RN01 satisfeita?"}
    I -->|"Não"| J["Reverte seleção e exibe LimitePerfisExcedidoException"]
    I -->|"Sim"| K["Salva e recalcula faturamento/contagens na hora"]
    G -->|"Remover Conta"| L["Confirmação -> gerenciadorUsuarios.removerConta()"]
    L --> M{"Era a conta logada?"}
    M -->|"Sim"| N["Limpa sessão ativa e redireciona retorno ao login"] --> K
    M -->|"Não"| K
```
