// Responsável pelo código e apresentação: Paulo Ícaro Matias Franco (Catálogo de Demonstração)
package br.ufc.cinetrinta.catalogo;

import java.util.List;

public final class CatalogoDemonstracao {

        private CatalogoDemonstracao() {
        }

        /**
         * @param repositorio repositorio de destino do catalogo
         * @return quantidade de novos titulos adicionados
         */
        public static int popular(RepositorioCatalogo repositorio) {
                if (repositorio == null) {
                        return 0;
                }

                List<Midia> midiasDemonstracao = List.of(
                                new Filme(
                                                "TRINTA-F1", "O Poderoso Trintão",
                                                "Uma oferta que você não pode recusar: o patriarca da família Trinta comanda o império do cinema.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024, "Capas/opoderosotrintao.jpg", "",
                                                "Francis Trintolla", 135),
                                new Filme(
                                                "TRINTA-F2", "Clube do Trinta",
                                                "A primeira regra do Clube do Trinta é nunca falar sobre códigos sem orientação a objetos.",
                                                Genero.ACAO, ClassificacaoIndicativa.DEZOITO_ANOS, 2025, "Capas/clubedotrinta.jpg", "",
                                                "David Trintcher", 122),
                                new Filme(
                                                "TRINTA-F3", "De Volta para os Trinta",
                                                "Um estudante aciona um DeLorean em Java e volta trinta anos no tempo para corrigir seu diagrama UML.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.LIVRE, 2025, "Capas/devoltaparaostrinta.jpg", "",
                                                "Robert Zetrinta", 116),
                                new Filme(
                                                "TRINTA-F4", "O Senhor dos Trintas",
                                                "Uma sociedade improváveis de heróis parte em jornada épica para destruir o Bug Supremo no Monte Trinta.",
                                                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024, "Capas/osenhordostrintas.jpeg", "",
                                                "Peter Trintson", 148),
                                new Filme(
                                                "TRINTA-F5", "Trintanic",
                                                "Um romance inesquecível a bordo do maior transatlântico já compilado em trinta classes.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DOZE_ANOS, 2023, "Capas/trintanic.jpg", "",
                                                "James Trinteron", 130),
                                new Filme(
                                                "TRINTA-F7", "Harry Potter e a Pedra do Trinta",
                                                "Um jovem bruxo descobre que sua varinha só compila feitiços exatamente às 30 horas da noite.",
                                                Genero.ACAO, ClassificacaoIndicativa.DEZ_ANOS, 2024, "Capas/harrypottereapedradotrinta.jpg", "",
                                                "Chris Trintumbus", 152),
                                new Filme(
                                                "TRINTA-F8", "Trinta & Furiosos",
                                                "Racha clandestino de algoritmos onde cada carro precisa atingir trinta mil requisições por segundo.",
                                                Genero.ACAO, ClassificacaoIndicativa.QUATORZE_ANOS, 2025, "Capas/trintaefuriosos.jpg", "",
                                                "Rob Trinthen", 118),
                                new Filme(
                                                "TRINTA-F9", "O Trinta de Wall Street",
                                                "Um corretor ambicioso fica milionário vendendo ações de trinta centavos em plena bolsa.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZOITO_ANOS, 2024, "Capas/otrintadewallstreet.jpg", "",
                                                "Martin Trintese", 165),
                                new Filme(
                                                "TRINTA-F10", "Trintapool",
                                                "O anti-herói mais tagarela dos quadrinhos quebra a quarta parede trinta vezes por minuto.",
                                                Genero.ACAO, ClassificacaoIndicativa.DEZOITO_ANOS, 2025, "Capas/trintapool.jpg", "",
                                                "Tim Trinter", 120),
                                new Filme(
                                                "TRINTA-F11", "Trinta-Aranha",
                                                "Com grandes poderes vêm trinta tarefas pendentes no backlog antes do fim de semana.",
                                                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024, "Capas/trintaaranha.jpg", "",
                                                "Sam Trintaimi", 128),
                                new Filme(
                                                "TRINTA-F12", "Trinta Tons de Cinza",
                                                "Um mistério elegante envolvendo uma paleta minimalista de trinta variações monocromáticas.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZOITO_ANOS, 2023, "Capas/trintatonsdecinza.jpg", "",
                                                "Sam Trinta-Johnson", 125),
                                new Filme(
                                                "TRINTA-F13", "O Fabuloso Destino de Trinta",
                                                "Uma sonhadora decide transformar a vida de trinta desconhecidos com pequenos gestos cotidianos.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "Capas/ofabulosodestinodetrinta.jpg", "",
                                                "Jean-Pierre Trintet", 122),
                                new Filme(
                                                "TRINTA-F14", "Tropa de Trinta",
                                                "Um esquadrão de elite tem trinta dias para eliminar todos os bugs críticos de produção.",
                                                Genero.ACAO, ClassificacaoIndicativa.DEZOITO_ANOS, 2024, "Capas/tropadetrinta.jpg", "",
                                                "José Trintilha", 115),
                                new Filme(
                                                "TRINTA-F15", "Minha Mãe é O Trinta",
                                                "Dona Hermínia descobre que seus filhos esqueceram seu aniversário de trinta anos de casada.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2025, "", "",
                                                "André Trintão", 98),
                                new Filme(
                                                "TRINTA-F16", "Diário de uma Trintona",
                                                "Cartas perdidas por trinta verões revelam uma história de amor que resistiu ao tempo.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024, "", "",
                                                "Nick Trintavetes", 123),
                                new Filme(
                                                "TRINTA-F17", "De Repente Trinta",
                                                "Uma adolescente faz um pedido e acorda misteriosamente com trinta anos e boletos para pagar.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "", "",
                                                "Gary Trintick", 98),
                                new Filme(
                                                "TRINTA-F18", "Trintarbie",
                                                "Após crise existencial na Trintalândia, a boneca mais famosa do mundo parte para o mundo real.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2025, "", "",
                                                "Greta Trintwig", 114),
                                new Filme(
                                                "TRINTA-F19", "Trintanheimer",
                                                "O físico teórico corre contra o tempo para concluir o projeto secreto em exatos trinta meses.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2025, "Capas/trintaheimer.jpg", "",
                                                "Christopher Trintolan", 180),
                                new Filme(
                                                "TRINTA-F20", "Trintastelar",
                                                "Exploradores atravessam um buraco de minhoca onde cada hora equivale a trinta anos na Terra.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "",
                                                "", "Christopher Trintolan", 169),
                                new Filme(
                                                "TRINTA-F21", "Piratas do Trinta",
                                                "Um capitão excêntrico navega pelos sete mares em busca do lendário baú dos trinta dobrões.",
                                                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024, "", "",
                                                "Gore Trintbinski", 143),
                                new Filme(
                                                "TRINTA-F22", "Trinta em Pânico",
                                                "Uma sátira escrachada de terror onde o telefone sempre toca depois de trinta segundos de silêncio.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024, "", "",
                                                "Keenen Trintwayans", 92),
                                new Filme(
                                                "TRINTA-F23", "O Diabo Veste Trinta",
                                                "Uma recém-formada sobrevive a trinta dias infernais trabalhando para a editora mais temida da moda.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "", "",
                                                "David Trintel", 109),
                                new Filme(
                                                "TRINTA-F24", "As Branquelas do Trinta",
                                                "Dois agentes disfarçados precisam proteger herdeiras durante um evento de trinta milhões.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024, "", "",
                                                "Keenen Trintwayans", 109),
                                new Filme(
                                                "TRINTA-F25", "Meninas Trintonas",
                                                "Às quartas-feiras o grupo inteiro usa rosa e segue trinta regras rígidas de popularidade.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "", "",
                                                "Mark Trintwaters", 97),
                                new Filme(
                                                "TRINTA-F26", "Trinta a Qualquer Custo",
                                                "Dois irmãos planejam trinta golpes calculados para salvar a fazenda da família no Texas.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2025, "", "",
                                                "David Trintkenzie", 102),
                                new Filme(
                                                "TRINTA-F27", "Missão Impossível: Efeito Trinta",
                                                "Um agente secreto tem apenas trinta segundos antes da mensagem se autodestruir.",
                                                Genero.ACAO, ClassificacaoIndicativa.QUATORZE_ANOS, 2025, "", "",
                                                "Christopher McTrinta", 147),
                                new Filme(
                                                "TRINTA-F28", "Vingadores: Guerra do Trinta",
                                                "Os maiores heróis da galáxia se reúnem para impedir que trinta por cento do universo desapareça.",
                                                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2025, "", "",
                                                "Irmãos Trintusso", 149),
                                new Filme(
                                                "TRINTA-F29", "Cidade do Trinta",
                                                "Um jovem fotógrafo registra durante trinta anos as transformações e conflitos de sua comunidade.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024, "", "",
                                                "Fernando Trintelles", 130),
                                new Filme(
                                                "TRINTA-F30", "O Auto da Trintadecida",
                                                "João Grilo e Chicó aprontam trinta confusões pelo sertão até encararem o julgamento final.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "Capas/oautodatrintadecidade.jpg", "",
                                                "Guel Trintaes", 104),
                                new Filme(
                                                "TRINTA-F31", "Trintacurau",
                                                "Um vilarejo no interior desaparece do mapa e seus moradores defendem o território por trinta dias.",
                                                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024, "", "",
                                                "Kleber Trintaço", 131),
                                new Filme(
                                                "TRINTA-F32", "Ainda Estou nos Trinta",
                                                "Uma família brasileira enfrenta tempos difíceis mantendo a memória viva por mais de trinta anos.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2025, "", "",
                                                "Walter Trintalles", 135),
                                new Filme(
                                                "TRINTA-F33", "Trintarassic Park",
                                                "Cientistas clonam dinossauros em uma ilha remota, mas a energia cai por trinta minutos fatais.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.DOZE_ANOS, 2024, "",
                                                "", "Steven Trintberg", 127),
                                new Filme(
                                                "TRINTA-F34", "Star Wars: Episódio XXX: A Vingança do Trinta",
                                                "Na galáxia muito distante, a Ordem dos Trinta enfrenta o retorno sombrio dos Sith.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.DOZE_ANOS, 2025, "",
                                                "", "George Trintcas", 140),
                                new Filme(
                                                "TRINTA-F35", "Shrek para Sempre Trinta",
                                                "O ogro assina um contrato mágico por um dia e tem trinta horas para desfazer o acordo.",
                                                Genero.ANIMACAO, ClassificacaoIndicativa.LIVRE, 2024, "", "",
                                                "Mike Trintchell", 93),
                                new Filme(
                                                "TRINTA-F36", "Trinta Story",
                                                "Quando o quarto fica vazio, trinta brinquedos ganham vida para resgatar seu amigo perdido.",
                                                Genero.ANIMACAO, ClassificacaoIndicativa.LIVRE, 2024, "", "",
                                                "John Trintseter", 92),
                                new Filme(
                                                "TRINTA-F37", "Procurando Trinta",
                                                "Um peixe-palhaço cruza trinta mil léguas oceânicas para reencontrar o filho desaparecido.",
                                                Genero.ANIMACAO, ClassificacaoIndicativa.LIVRE, 2024, "", "",
                                                "Andrew Trintanton", 100),
                                new Filme(
                                                "TRINTA-F38", "O Rei dos Trinta",
                                                "Um jovem leão precisa superar o passado para assumir o trono da savana dos trinta reinos.",
                                                Genero.ANIMACAO, ClassificacaoIndicativa.LIVRE, 2024, "", "",
                                                "Roger Trintallers", 90),
                                new Filme(
                                                "TRINTA-F39", "Trinta de Neve e os Trinta Anões",
                                                "Em um reino encantado, o herói mais justo do semestre precisa coordenar trinta anões para entregar o trabalho antes da maçã envenenada.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.LIVRE, 2025, "Capas/trintadeneveeostrintaanoes.jpg", "",
                                                "Walt Trintney", 105),
                                comTemporada(
                                                criarSerieDemo(
                                                                "TRINTA-S1", "Breaking Trinta",
                                                                "Um professor de POO descobre que precisa entregar trinta trabalhos finais em uma única semana.",
                                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS,
                                                                2025, "Vince Trintigan",
                                                                "Trinta Linhas de Código",
                                                                "O primeiro commit antes da meia-noite.", 45,
                                                                "Eu Sou o Trinta",
                                                                "A defesa do projeto começa sem bugs.", 48),
                                                2,
                                                new Episodio(1, "Trinta Por Cento",
                                                                "A regra RN03 entra em ação na última hora.", 50, "")),
                                criarSerieDemo(
                                                "TRINTA-S2", "Stranger Trinta",
                                                "Jovens descobrem um laboratório secreto onde todos os relógios param exatamente aos trinta minutos.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.DOZE_ANOS, 2026,
                                                "Irmãos Trinter",
                                                "O Portal dos Trinta",
                                                "Sinais estranhos surgem no bloco da computação.", 42,
                                                "Mundo Trinvertido",
                                                "A equipe encontra a sala oculta no subsolo.", 44),
                                criarSerieDemo(
                                                "TRINTA-S3", "Game of Trinta",
                                                "Sete reinos disputam o Trono de Trinta enquanto o inverno se aproxima.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024,
                                                "D. B. Trintweiss",
                                                "O Inverno dos Trinta",
                                                "As grandes casas recebem o chamado para a capital.", 55,
                                                "A Batalha dos Trinta",
                                                "Dragões sobrevoam a muralha em noite decisiva.", 58),
                                criarSerieDemo(
                                                "TRINTA-S4", "Trinta's Anatomy",
                                                "Residentes de cirurgia enfrentam plantões de trinta horas entre casos raros e dramas pessoais.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024,
                                                "Shonda Trintmes",
                                                "Primeiro Plantão",
                                                "Os novos internos chegam ao Hospital Trinta Grace.", 44,
                                                "Código Trinta", "Uma emergência simultânea testa toda a equipe.", 45),
                                criarSerieDemo(
                                                "TRINTA-S5", "La Casa de Trinta",
                                                "Um gênio misterioso recruta especialistas para imprimir trinta bilhões sem deixar rastros.",
                                                Genero.ACAO, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024,
                                                "Álex Trintina",
                                                "Plano Trinta", "Os codinomes são revelados na casa de treinamento.",
                                                48,
                                                "Bella Trinta", "A polícia cerca o prédio e começa a negociação.", 50),
                                criarSerieDemo(
                                                "TRINTA-S6", "The Trinta",
                                                "O cotidiano absurdo dos funcionários de uma distribuidora de papel com trinta metas impossíveis.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024,
                                                "Greg Trintiels",
                                                "Dia de Avaliação",
                                                "O gerente anuncia a semana da produtividade trinta.", 24,
                                                "O Treinamento",
                                                "Uma simulação de incêndio sai completamente do controle.", 25),
                                criarSerieDemo(
                                                "TRINTA-S7", "How I Met Your Trinta",
                                                "Um pai leva trinta temporadas para contar aos filhos como conheceu a mãe deles.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2023,
                                                "Carter Trintbays",
                                                "O Guarda-Chuva Amarelo", "Tudo começa em uma mesa do bar MacTrinta's.",
                                                22,
                                                "A Regra dos Trinta", "Barney apresenta mais um teorema infalível.",
                                                23),
                                criarSerieDemo(
                                                "TRINTA-S8", "Trinta Blindados",
                                                "Uma família ambiciosa expande seu império pelas ruas industriais usando boinas com lâminas.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024,
                                                "Steven Trintight",
                                                "Ordem dos Trinta", "Thomas negocia uma remessa perigosa no porto.", 54,
                                                "Aposta Dobrada", "Um novo inspetor chega à cidade para investigar.",
                                                56),
                                criarSerieDemo(
                                                "TRINTA-S9", "Black Trinta",
                                                "Histórias independentes sobre o impacto sombrio de telas e algoritmos no cotidiano moderno.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2025,
                                                "Charlie Trintoker",
                                                "Trinta Estrelas", "A reputação social decide tudo em um aplicativo.",
                                                52,
                                                "Memória em Loop", "Um implante grava os últimos trinta dias em HD.",
                                                58),
                                criarSerieDemo(
                                                "TRINTA-S10", "Trinta Friends",
                                                "Seis amigos dividem cafés gigantes e perrengues adultos tentando pagar trinta contas por mês.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2023,
                                                "Marta Trintauffman",
                                                "Aquele do Sofá", "O grupo reserva a mesma mesa do Central Trinta.", 23,
                                                "Aquele dos Trinta Anos", "Todos entram em crise ao virar a década.",
                                                24),
                                criarSerieDemo(
                                                "TRINTA-S11", "A Casa do Trintão",
                                                "Séculos antes do trono cair, a dinastia dos dragões se divide por trinta sucessores.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2025,
                                                "Ryan Trintdal",
                                                "Herdeiros do Fogo",
                                                "Um torneio real define o novo equilíbrio na corte.", 56,
                                                "Dança dos Dragões", "Alianças antigas se rompem em Pedra do Trinta.",
                                                60),
                                criarSerieDemo(
                                                "TRINTA-S12", "Trintinha",
                                                "Uma estudante gótica investiga trinta desaparecimentos misteriosos na Academia Nunca Mais.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2025,
                                                "Alfred Trintough",
                                                "Mãozinha em Ação", "A chegada ao internato rende atritos imediatos.",
                                                46,
                                                "Baile das Sombras", "Uma pista oculta aparece na biblioteca secreta.",
                                                48),
                                criarSerieDemo(
                                                "TRINTA-S13", "The Last of Trinta",
                                                "Sobreviventes cruzam um país devastado em uma jornada de trinta semanas para salvar a humanidade.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2025,
                                                "Craig Trintzin",
                                                "Zona de Quarentena", "Joel aceita escoltar Ellie além dos muros.", 55,
                                                "Sinais no Rádio", "A dupla enfrenta infectados em um prédio antigo.",
                                                52),
                                criarSerieDemo(
                                                "TRINTA-S14", "Trinta Kai",
                                                "Antigos rivais do caratê reabrem dojôs concorrentes e preparam jovens para o campeonato.",
                                                Genero.ACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024, "Jon Trintwitz",
                                                "Sem Compaixão", "Johnny decide treinar o vizinho contra valentões.",
                                                32,
                                                "O Torneio do Vale", "Os alunos entram no tatame sob pressão total.",
                                                35),
                                criarSerieDemo(
                                                "TRINTA-S15", "The Walking Trinta",
                                                "Um grupo de sobreviventes procura abrigo seguro em um mundo dominado por zumbis.",
                                                Genero.TERROR, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024,
                                                "Frank Trintabont",
                                                "Dias Passados", "Rick acorda no hospital e encontra a cidade deserta.",
                                                48,
                                                "Cercados", "A fazenda deixa de ser segura durante a noite.", 45),
                                criarSerieDemo(
                                                "TRINTA-S16", "Trintagerton",
                                                "Bailes suntuosos e fofocas anônimas agitam a alta sociedade londrina durante trinta noites.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2024,
                                                "Chris Trintdusen",
                                                "Diamante da Temporada",
                                                "Lady Whistledown publica sua primeira coluna.", 52,
                                                "Valsa Proibida", "Um pacto de conveniência vira sentimento real.", 54),
                                criarSerieDemo(
                                                "TRINTA-S17", "Emily em Trinta",
                                                "Uma profissional de marketing muda de país com trinta ideias ousadas e nenhum francês.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024,
                                                "Darren Trintar",
                                                "Bonjour Paris", "Primeiro dia caótico na nova agência europeia.", 29,
                                                "Campanha Viral", "Uma postagem improvisada conquista milhares de fãs.",
                                                30),
                                criarSerieDemo(
                                                "TRINTA-S18", "Round Trinta",
                                                "Competidores endividados encaram brincadeiras infantis valendo um prêmio de trinta bilhões.",
                                                Genero.DRAMA, ClassificacaoIndicativa.DEZESSEIS_ANOS, 2025,
                                                "Hwang Trint-hyuk",
                                                "Batatinha Frita 123",
                                                "A primeira prova revela o verdadeiro risco do jogo.", 54,
                                                "Cabo de Guerra", "Estratégia supera força bruta na plataforma.", 56),
                                criarSerieDemo(
                                                "TRINTA-S19", "Trinta Nine-Nine",
                                                "Detetives brilhantes e excêntricos resolvem casos absurdos na delegacia do 30º distrito.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2024,
                                                "Michael Trintschur",
                                                "Novo Capitão", "Holt impõe disciplina rígida ao esquadrão de Peralta.",
                                                22,
                                                "Roubo de Halloween",
                                                "Começa a disputa anual pelo título de melhor detetive.", 23),
                                criarSerieDemo(
                                                "TRINTA-S20", "The Trinta Academy",
                                                "Irmãos adotivos com poderes peculiares se reúnem para impedir o apocalipse em trinta dias.",
                                                Genero.FICCAO_CIENTIFICA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024,
                                                "Steve Trintman",
                                                "Número Cinco", "O viajante do tempo retorna com um aviso urgente.", 49,
                                                "Fim do Mundo", "Segredos da família ameaçam dividir a equipe.", 51),
                                criarSerieDemo(
                                                "TRINTA-S21", "Todo Mundo Odeia o Trinta",
                                                "As desventuras hilárias de um adolescente tentando sobreviver ao colégio e à família.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.LIVRE, 2023, "Chris Trintock",
                                                "O Primeiro Emprego",
                                                "Julius calcula cada centavo gasto dentro de casa.", 22,
                                                "O Biscoito da Sorte",
                                                "Rochelle não aceita ser desrespeitada no bairro.", 22),
                                criarSerieDemo(
                                                "TRINTA-S22", "Eu, a Patroa e o Trinta",
                                                "Um pai moderno inventa lições mirabolantes para ensinar responsabilidade aos três filhos.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.LIVRE, 2023, "Damon Trintayans",
                                                "É Tudo Minha Culpa",
                                                "Michael testa a paciência de Júnior com um desafio.", 22,
                                                "Férias em Família",
                                                "A viagem programada vira uma sequência de confusões.", 23),
                                criarSerieDemo(
                                                "TRINTA-S23", "Chaves dos Trinta",
                                                "Moradores de uma vila humilde vivem situações inesquecíveis entre sanduíches de presunto.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.LIVRE, 2023,
                                                "Roberto Trintolaños",
                                                "O Desjejum",
                                                "Seu Madruga tenta escapar do aluguel pela trigésima vez.", 24,
                                                "Acapulco", "Toda a vila embarca para um feriado ensolarado.", 25),
                                criarSerieDemo(
                                                "TRINTA-S24", "A Grande Trinta",
                                                "Lineu, Nenê e família enfrentam confusões diárias no subúrbio carioca há trinta temporadas.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DOZE_ANOS, 2023,
                                                "Cláudio Trintova",
                                                "Agostinho Empreendedor",
                                                "Mais um negócio genial coloca a casa em apuros.", 32,
                                                "Jantar de Domingo", "A repartição inteira aparece sem avisar.", 34),
                                criarSerieDemo(
                                                "TRINTA-S25", "Sob Pressão do Trinta",
                                                "Médicos de um hospital público salvam vidas em condições extremas sem perder a humanidade.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024,
                                                "Jorge Trintado",
                                                "Emergência Lotada", "Evandro e Carolina lidam com falta de insumos.",
                                                46,
                                                "Escolha Difícil",
                                                "Um acidente grave mobiliza todo o centro cirúrgico.", 48),
                                criarSerieDemo(
                                                "TRINTA-S26", "Os Trinta",
                                                "Uma família amarela de Springfield prevê o futuro em mais de trinta temporadas seguidas.",
                                                Genero.ANIMACAO, ClassificacaoIndicativa.DOZE_ANOS, 2024,
                                                "Matt Trintening",
                                                "Rosquinhas Infinitas",
                                                "Homer assume o turno noturno na usina nuclear.", 22,
                                                "Pegadinha de Bart", "A escola inteira cai em mais uma travessura.",
                                                22),
                                criarSerieDemo(
                                                "TRINTA-S27", "Gossip Trinta",
                                                "Um blog misterioso expõe segredos da elite estudantil de Manhattan em tempo real.",
                                                Genero.DRAMA, ClassificacaoIndicativa.QUATORZE_ANOS, 2024,
                                                "Josh Trintwartz",
                                                "Beijinhos, Garota",
                                                "O retorno de Serena agita os corredores da escola.", 42,
                                                "Baile de Máscaras",
                                                "Mensagens anônimas mudam todos os casais da noite.", 43),
                                criarSerieDemo(
                                                "TRINTA-S28", "The Trinta Diaries",
                                                "Dois irmãos vampiros disputam o mesmo destino em uma cidade cheia de mistérios sobrenaturais.",
                                                Genero.TERROR, ClassificacaoIndicativa.QUATORZE_ANOS, 2024,
                                                "Kevin Trintamson",
                                                "Mystic Trinta",
                                                "Elena conhece o aluno novo de comportamento enigmático.", 42,
                                                "Noite do Cometa",
                                                "Antigos diários revelam a história da fundação local.", 43),
                                criarSerieDemo(
                                                "TRINTA-S29", "Supertrinta",
                                                "Dois irmãos cruzam as estradas em um Impala preto caçando lendas urbanas e criaturas.",
                                                Genero.TERROR, ClassificacaoIndicativa.QUATORZE_ANOS, 2024,
                                                "Eric Trintpke",
                                                "Na Estrada", "Sam e Dean investigam o desaparecimento na rodovia 30.",
                                                44,
                                                "O Diário do Pai", "Um símbolo antigo aponta para um demônio poderoso.",
                                                45),
                                criarSerieDemo(
                                                "TRINTA-S30", "Sex and the Trinta",
                                                "Quatro amigas compartilham conquistas, carreiras e desventuras amorosas em Nova York.",
                                                Genero.COMEDIA, ClassificacaoIndicativa.DEZOITO_ANOS, 2024,
                                                "Darren Trintar",
                                                "Coluna Semanal",
                                                "Carrie transforma um encontro desastroso em crônica.", 30,
                                                "Brunch de Domingo",
                                                "O grupo debate as novas regras dos relacionamentos.", 31),
                                new Documentario(
                                                "TRINTA-D1", "Planeta Trinta",
                                                "Uma expedição por ecossistemas fascinantes filmada inteiramente a trinta quadros por segundo.",
                                                Genero.DOCUMENTARIO, ClassificacaoIndicativa.LIVRE, 2025, "", "",
                                                "Natureza em 30 FPS", 78));

                int adicionados = 0;
                for (Midia midia : midiasDemonstracao) {
                        if (repositorio.buscarPorId(midia.getId()) == null) {
                                repositorio.cadastrarMidia(midia);
                                adicionados++;
                        }
                }
                return adicionados;
        }

        private static Serie criarSerieDemo(
                        String id, String titulo, String sinopse, Genero genero,
                        ClassificacaoIndicativa classificacao, int ano, String criador,
                        String ep1Titulo, String ep1Sinopse, int ep1Duracao,
                        String ep2Titulo, String ep2Sinopse, int ep2Duracao) {
                Serie serie = new Serie(id, titulo, sinopse, genero, classificacao, ano, "", "", criador);
                Temporada temporada = new Temporada(1);
                temporada.adicionarEpisodio(new Episodio(1, ep1Titulo, ep1Sinopse, ep1Duracao, ""));
                temporada.adicionarEpisodio(new Episodio(2, ep2Titulo, ep2Sinopse, ep2Duracao, ""));
                serie.adicionarTemporada(temporada);
                return serie;
        }

        private static Serie comTemporada(Serie serie, int numeroTemporada, Episodio... episodios) {
                Temporada temporada = new Temporada(numeroTemporada);
                for (Episodio ep : episodios) {
                        temporada.adicionarEpisodio(ep);
                }
                serie.adicionarTemporada(temporada);
                return serie;
        }
}
