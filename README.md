# CineTrinta - Sistema Integrado de Streaming e Gestão de Conteúdos Audiovisuais

Projeto final da disciplina Programação Orientada a Objetos (TI0142) - Engenharia da Computação - Universidade Federal do Ceará (UFC).  
Professor: Fernando Antonio Mota Trinta

Aplicação desktop em Java 21 + Swing para gestão de catálogo audiovisual (filmes, séries e documentários), controle de contas, planos e perfis, avaliações, favoritos, relatórios gerenciais e reprodução integrada de vídeo com VLC portátil (`lib/vlc-lite.zip`).

## Equipe e Divisão de Responsabilidades

| Integrante | Matrícula | Módulo / Requisitos | Pacotes (`src/br/ufc/cinetrinta/...`) |
| :--- | :---: | :--- | :--- |
| Paulo Ícaro Matias Franco (Líder) | 601549 | RF05 e RF06: Interface Gráfica e Motor de Reprodução | `player/`, `ui/`, `main/` |
| Davi Osugi Alencar Ferreira Gomes | 604474 | RF01: Gestão do Catálogo de Conteúdos (Filmes, Documentários, Séries e Episódios) | `catalogo/` |
| João Cauã Barbosa Silva | 598714 | RF02: Gestão de Assinantes, Planos (RN01) e Perfis (RN02) | `usuarios/` |
| Gustavo Nicolas Teixeira Pinheiro | 605004 | RF03: Avaliações (RN03), Favoritos, Histórico e Relatórios | `engajamento/` |
| Samuel Lucas Oliveira Santos | 599736 | RF04: Persistência e Carga de Dados em Arquivos Texto | `persistencia/` |

## Estrutura do Projeto

```text
CineTrinta/
├── docs/
│   ├── diagrama-de-classes.md       # Diagramas UML das classes por módulo (RF01-RF06 e exceções)
│   └── fluxogramas.md               # Fluxos de execução e máquina de estados do player
├── lib/
│   ├── vlcj-*.jar / jna-*.jar       # Bindings Java para libVLC
│   └── vlc-lite.zip                 # Runtime portátil do VLC extraído no primeiro uso
└── src/br/ufc/cinetrinta/
    ├── catalogo/                    # [RF01] Midia, Filme, Documentario, Serie, Temporada, Episodio, Genero, ClassificacaoIndicativa, RepositorioCatalogo, CatalogoDemonstracao
    ├── usuarios/                    # [RF02] ContaAssinante, TipoPlano, Perfil, PerfilAdulto, PerfilInfantil, GerenciadorUsuarios
    ├── engajamento/                 # [RF03] Avaliacao, ServicoAvaliacaoEFavoritos, GeradorRelatorios
    ├── persistencia/                # [RF04] PersistenciaService, PersistenciaArquivoTexto, DadosSistemaDTO
    ├── player/                      # [RF06] MotorReproducao, PlayerListener, EstadoPlayer
    ├── ui/
    │   ├── tema/                    # Paleta, tipografia e helpers visuais (TemaCineTrinta)
    │   ├── componentes/             # Cartões, botões, banner de destaque, arte procedural e layouts responsivos
    │   ├── reprodutor/              # Diálogo do player embutido, HUD e motor VLC portátil
    │   ├── telas/                   # Abertura, login, perfis, catálogo, detalhes, minhas mídias e administração
    │   └── TelaPrincipalController.java
    ├── exceptions/                  # Exceções das regras RN01, RN02 e RN03
    └── main/Main.java               # Ponto de entrada e carga inicial dos dados
```

## Regras de Negócio (RN01-RN03)

- **RN01 - Limite de Perfis por Plano:** Básico permite até 1 perfil, Padrão até 3 perfis e Premium até 5 perfis. Tentativas de exceder o limite ou fazer downgrade incompatível lançam `LimitePerfisExcedidoException`.
- **RN02 - Controle Parental (Perfil Infantil):** `PerfilInfantil` bloqueia o acesso e a reprodução de títulos com classificação indicativa superior a 12 anos, lançando `ClassificacaoIndicativaException`.
- **RN03 - Consumo Mínimo para Avaliação e Unicidade de Favoritos:** avaliar uma obra (1 a 5 estrelas) exige pelo menos 20% da duração assistida (`ConsumoMinimoInsuficienteException`). Caso o mesmo perfil avalie a mesma obra novamente, a avaliação anterior é atualizada sem duplicar registro. A lista de favoritos de cada perfil não permite títulos repetidos (`FavoritoDuplicadoException`).

## Documentação e Fluxo Geral

- [Diagramas de Classes UML (docs/diagrama-de-classes.md)](docs/diagrama-de-classes.md)
- [Fluxogramas e Máquina de Estados (docs/fluxogramas.md)](docs/fluxogramas.md)

```mermaid
flowchart TD
    ini(["Main.main()"]) --> carga["RF04: PersistenciaArquivoTexto.carregarDados()"]
    carga --> abertura["RF05: PainelAbertura"]
    abertura --> login["RF02 / RF05: PainelAutenticacao e PainelSelecaoPerfil"]
    login --> menu{"Área da Aplicação"}

    menu -->|"Catálogo (RF01)"| detalhe["Vitrine, Busca, Detalhes e Minhas Mídias"]
    menu -->|"Administração (RF01 / RF03)"| admin["CRUD do Catálogo, Top 10, Gêneros, Faturamento e Contas"]
    admin --> menu

    detalhe -->|"Favoritar (RN03)"| fav["ServicoAvaliacaoEFavoritos"]
    detalhe -->|"Avaliar >= 20% (RN03)"| aval["Registra ou atualiza avaliação e recalcula média"]
    detalhe -->|"Assistir (RN02 / RF06)"| player["MotorReproducao e DialogoReprodutorCineTrinta"]

    menu -->|"Encerrar"| salvar["RF04: PersistenciaArquivoTexto.salvarDados()"]
    salvar --> fim(["Fim"])
```

> **Aviso:** atualmente a aplicação funciona apenas no Windows x64 (utiliza JDK 21+ e o pacote portátil do VLC embutido em `lib/vlc-lite.zip`, extraído automaticamente na primeira execução).
