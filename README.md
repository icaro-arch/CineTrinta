# 🎬 CineTrinta — Sistema Integrado de Streaming e Gestão de Conteúdos Audiovisuais

Projeto final da disciplina **Programação Orientada a Objetos (TI0142)** — Curso de Engenharia da Computação — **Universidade Federal do Ceará (UFC)**.  
**Professor:** Fernando Antonio Mota Trinta

Sistema desktop desenvolvido em **Java 21 + Swing**, com catálogo polimórfico, controle de assinantes e perfis, sistema de avaliações/favoritos/relatórios, persistência em arquivos texto UTF-8 e reprodutor de vídeo embutido via **VLC portátil (`lib/vlc-lite.zip`)**, sem exigir instalação prévia do VLC no Windows x64.

---

## 👥 Equipe e Divisão de Responsabilidades

| Integrante | Matrícula | Módulo / Requisitos | Pacotes (`src/br/ufc/cinetrinta/...`) |
| :--- | :---: | :--- | :--- |
| **Paulo Ícaro Matias Franco** *(Líder)* | 601549 | **RF05 e RF06:** Interface Gráfica e Motor de Reprodução (Player) | `player/`, `ui/`, `main/` |
| **Davi Osugi Alencar Ferreira Gomes** | 604474 | **RF01:** Gestão do Catálogo de Conteúdos (Filmes, Docs, Séries e Episódios) | `catalogo/` |
| **João Cauã Barbosa Silva** | 598714 | **RF02:** Gestão de Assinantes, Planos (`RN01`) e Perfis (`RN02`) | `usuarios/` |
| **Gustavo Nicolas Teixeira Pinheiro** | 605004 | **RF03:** Avaliações (`RN03`), Favoritos, Histórico e Relatórios | `engajamento/` |
| **Samuel Lucas Oliveira Santos** | 599736 | **RF04:** Persistência e Carga de Dados em Arquivos Texto | `persistencia/` |

---

## 📂 Estrutura de Pastas

```text
CineTrinta/
├── docs/
│   ├── diagrama-de-classes.md       # Diagramas UML detalhados por módulo (RF01-RF06 e Exceções)
│   └── fluxogramas.md               # Fluxogramas por caso de uso e máquina de estados do Player
├── lib/
│   ├── vlcj-*.jar / jna-*.jar       # Bindings Java para libVLC
│   └── vlc-lite.zip                 # Runtime portátil do VLC (extraído automaticamente no 1º uso)
├── src/br/ufc/cinetrinta/
│   ├── catalogo/                    # [RF01] Midia, Filme, Documentario, Serie, Temporada, Episodio, RepositorioCatalogo
│   ├── usuarios/                    # [RF02] ContaAssinante, TipoPlano, Perfil, PerfilAdulto, PerfilInfantil, GerenciadorUsuarios
│   ├── engajamento/                 # [RF03] Avaliacao, ServicoAvaliacaoEFavoritos, GeradorRelatorios
│   ├── persistencia/                # [RF04] PersistenciaService, PersistenciaArquivoTexto, DadosSistemaDTO
│   ├── player/                      # [RF06] MotorReproducao, PlayerListener, EstadoPlayer
│   ├── ui/
│   │   ├── tema/                    # Paleta, tipografia e utilitários visuais (TemaCineTrinta)
│   │   ├── componentes/             # Cartões, botões, banner de destaque e layouts responsivos
│   │   ├── reprodutor/              # Diálogo do player embutido, HUD e motor libVLC portátil
│   │   ├── telas/                   # Login, seleção de perfis, catálogo, detalhes, minha lista e admin
│   │   └── TelaPrincipalController.java
│   ├── exceptions/                  # Exceções das regras RN01, RN02 e RN03
│   └── main/Main.java               # Ponto de entrada e carga de dados padrão
├── test/br/ufc/cinetrinta/
│   ├── ExecutorTestesCineTrinta.java         # Testes unitários e de integração (RF01-RF06 + VLC portátil)
│   └── TesteIntegracaoInterfaceSwing.java    # Smoke test completo de navegação na interface Swing
├── build.bat / run.bat / test.bat   # Scripts de compilação, execução e testes (Windows)
└── build.sh  / run.sh  / test.sh    # Scripts de compilação, execução e testes (macOS / Linux)
```

---

## ⚖️ Regras de Negócio (`RN01`–`RN03`)

* **RN01 — Limite de Perfis por Plano:**
  * **Básico:** até 1 perfil | **Padrão:** até 3 perfis | **Premium:** até 5 perfis.
  * Exceção: `LimitePerfisExcedidoException`.
* **RN02 — Controle Parental (Perfil Infantil):**
  * Perfis do tipo `PerfilInfantil` não podem acessar ou reproduzir títulos com classificação superior a **12 anos**.
  * Exceção: `ClassificacaoIndicativaException`.
* **RN03 — Avaliação Mínima e Unicidade de Favoritos:**
  * Avaliações (1 a 5 estrelas) exigem consumo mínimo de **20%** da duração da obra (`ConsumoMinimoInsuficienteException`).
  * A lista de favoritos de cada perfil não aceita títulos duplicados (`FavoritoDuplicadoException`).

---

## 🏗️ Arquitetura Geral

* 🧱 **[Diagramas de Classes UML Detalhados (`docs/diagrama-de-classes.md`)](docs/diagrama-de-classes.md)**
* 🔀 **[Fluxogramas e Máquina de Estados do Player (`docs/fluxogramas.md`)](docs/fluxogramas.md)**

```mermaid
flowchart TD
    ini(["Main.main()"]) --> carga["RF04: PersistenciaService.carregarDados()<br/>Catálogo, Contas/Perfis e Avaliações"]
    carga --> login["RF05 / RF02: Autenticação e Seleção de Perfil<br/>(RN01: limite 1 / 3 / 5 perfis por plano)"]
    login --> menu{"Área da Interface"}

    menu -->|"Vitrine (RF01)"| detalhe["Detalhes, Busca e Filtros"]
    menu -->|"Admin / Relatórios (RF01 / RF03)"| admin["CRUD do Catálogo + Top 10, Gêneros e Faturamento"]
    admin --> menu

    detalhe -->|"Favoritar (RN03)"| fav["ServicoAvaliacaoEFavoritos"]
    detalhe -->|"Avaliar >= 20% (RN03)"| aval["Salva Avaliação e recalcula média"]
    detalhe -->|"Assistir (RN02 + RF06)"| player["MotorReproducao + Player VLC Portátil<br/>(retoma progresso e notifica PlayerListener)"]

    menu -->|"Encerrar"| salvar["RF04: PersistenciaService.salvarDados()"]
    salvar --> fim(["Fim"])
```

---

## ▶️ Como Compilar, Executar e Testar

**Pré-requisito:** **JDK 21+** instalado (`javac` / `java` no `PATH` ou `JAVA_HOME` configurado).

### Windows
```bat
run.bat
```
Para rodar toda a suíte de testes (regras de negócio, persistência, VLC portátil e interface Swing):
```bat
test.bat
```

### macOS / Linux
```bash
./run.sh
```
Para rodar os testes:
```bash
./test.sh
```

> **Sobre o Player:** no Windows x64, o aplicativo utiliza o pacote portátil incluído em `lib/vlc-lite.zip` (extraído automaticamente para `lib/.vlc-runtime/` na primeira execução), não sendo necessário instalar o VLC previamente. Em macOS/Linux, o player utiliza o VLC do sistema caso disponível, com fallback automático quando ausente.
