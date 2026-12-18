# Histórico de versões

## 1.7.0
- Novo: **núcleo instável**. Toda fenda em andamento (com ondas) tem um núcleo que gira em volta dela e sobe e desce. Ele só aparece para quem usa o **Monóculo do Caçador** (mod Habilidades Fragmentadas), e só as flechas desse jogador acertam o núcleo.
- **Fendas aleatórias**: 5 acertos no núcleo fecham a fenda na hora, mesmo com ondas faltando. Os monstros que sobraram somem e a recompensa sai pela metade (quantidade dos itens e experiência). Uma mensagem na tela mostra os acertos (ex.: 3/5).
- **Fendas de território**: cada acerto no núcleo bane os monstros da onda atual e chama a próxima. O boss continua obrigatório.
- Novo na configuração: `acertosNoNucleo` (padrão 5) e `recompensaPeloNucleo` (padrão 0.5 = metade).

## 1.6.1
- Corrigido: na Fenda Gélida, os Trolls do Ice and Fire viravam Estátua de Pedra ao pegar sol, e os Strays pegavam fogo. A fenda contava isso como monstro derrotado, então de dia as ondas se venciam sozinhas.
- Agora os monstros e bosses que saem de uma fenda não queimam nem viram pedra no sol, e os trolls da fenda não fogem para a sombra: ficam lutando. Os trolls, zumbis e esqueletos normais do mundo continuam como antes.
- Vale também para monstros de fenda que já estavam no mundo antes desta versão.
- Os monstros da fenda não ganham mais Resistência ao Fogo (ela só existia para protegê-los do sol). Agora armas com Aspecto Flamejante e fogo funcionam neles.

## 1.6.0
- Novo: as fendas aleatórias só surgem nos biomas do tipo delas. O bioma do lugar sorteado decide o tipo da fenda:
  - **Ardente**: deserto, badlands e savana.
  - **Gélida**: biomas com neve e gelo (planícies e encostas nevadas, picos congelados, espinhos de gelo, bosque) e taigas.
  - **do Vazio**: planícies, prado, colinas ventosas, picos pedregosos, costa pedregosa e campos de cogumelos.
  - **Ancestral**: selvas, florestas (comum, de flores, de bétulas) e bosque de cerejeiras.
  - **Sombria**: floresta escura e pântanos.
- As fendas de território (Núcleo, `/fenda territorio` e `/fenda criar`) continuam abrindo em qualquer bioma.
- `/fenda aleatoria` também segue a regra. Com um tipo (ex.: `/fenda aleatoria gelida`), procura um bioma daquele tipo de 48 a 112 blocos de você e, se não houver, explica o motivo.
- Novo na configuração: lista `biomas` em cada tipo (ids como `minecraft:desert` ou tags como `#c:is_desert`; lista vazia = qualquer bioma) e `fendasAleatoriasPorBioma` (true/false) para ligar ou desligar a regra. As tags `c:` também pegam biomas de outros mods.
- JEI: a página da fenda aleatória mostra em que biomas ela surge. Passe o mouse no texto para ver a lista completa.

## 1.5.1
- Corrigido: na aba do JEI, o Dragão de Gelo aparecia vermelho, como se fosse o Dragão de Fogo. O Ice and Fire cria todo dragão com a cor vermelha e só sorteia a cor do tipo dele quando ele surge no mundo. Agora a aba mostra as cores do próprio tipo (no de gelo: azul, branco, safira e prata), trocando a cada 2 segundos. Na fenda de verdade nada muda: o boss já surgia com uma cor de gelo.
- Corrigido: monstros grandes (como o Frostmaw e os dragões) não saem mais da caixa deles na aba do JEI nem cobrem os textos da página.

## 1.5.0
- Novo: aba "Fendas do Colapso" no JEI. Cada tipo de fenda tem duas páginas: **território** (ondas + boss) e **aleatória** (ondas de monstros difíceis, sem boss).
- Cada página mostra os monstros das ondas e os bosses desenhados (eles olham para o mouse), a recompensa ao fechar a fenda (itens, quantidade, chance e experiência) e o Núcleo daquele tipo.
- Apertar U (ver usos) num Núcleo de Fenda mostra só as páginas do tipo daquele núcleo. Apertar R num item de recompensa mostra de quais fendas ele sai.
- Passar o mouse num monstro mostra o nome e se ele é boss ou monstro das ondas.
- A aba segue a configuração (`fendasdocolapso-common.toml`) e só mostra monstros e itens de mods instalados.
- Novo: o Núcleo de Fenda ganhou dica no balão do item (como usar e como ver os detalhes no JEI).
- O JEI continua opcional: sem ele, o mod funciona igual.

## 1.4.0
- Novo: barra de vida da fenda, no topo da tela de quem está a até 64 blocos. Durante as ondas, ela mostra o progresso ("Onda 2/3 · 4 restantes"). Quando o boss sai, mostra a vida dele.
- Cada tipo tem cor e formato próprios: Ardente (vermelha, 10 divisões), Gélida (azul, 6 divisões), do Vazio (roxa, lisa), Ancestral (verde, 12 divisões) e Sombria (branca, 20 divisões).
- Novo: configuração `barraDeVida` (true/false) para ligar ou desligar a barra.

## 1.3.0
- Novo: monstros da fenda (ondas e boss) ganham um contorno brilhante na cor do tipo da fenda (dourado, azul, roxo, verde ou cinza), para você achá-los fácil.
- Mudou: fendas aleatórias não têm mais boss. Elas trazem 3 ondas de monstros mais difíceis (5 por onda) e, quando a última onda morre, dão uma recompensa menor (`recompensasAleatorias`) e um terço da experiência.
- Mudou: o boss agora só aparece nas fendas de território. Por enquanto elas são abertas com `/fenda territorio [tipo]`, `/fenda criar <boss>` ou com um Núcleo de Fenda.
- Novo: 5 itens, os Núcleos de Fenda (Ardente, Gélida, do Vazio, Ancestral e Sombria). Usar o núcleo num bloco abre uma fenda de território daquele tipo, e o núcleo é consumido (menos no criativo).
- Novo: aba "Fendas do Colapso" no inventário criativo. No JEI, digite `@fendasdocolapso` para ver os itens do mod.
- Novo: configuração `elites` e `recompensasAleatorias` por tipo, e `ondasAleatorias` e `monstrosPorOndaAleatoria`.

## 1.2.2
- Mudou: o aviso de fenda aberta (e o `/fenda lista`) agora mostra as coordenadas clicáveis, como no `/locate`. Clicar coloca `/tp @s x ~ z` no chat, pronto para um operador usar.

## 1.2.1
- Novo: `/fenda tp [tipo]` (só operadores) leva você até a fenda carregada mais próxima, logo fora do raio que ativa as ondas. O tipo é opcional (ardente, gelida, do_vazio, ancestral, sombria).
- Novo: `/fenda lista` mostra o tipo e as coordenadas das fendas carregadas na sua dimensão.

## 1.2.0
- Novo: 5 tipos de fenda, cada um com seus bosses, monstros, corrupção e recompensa:
  - **Ardente** (Cataclysm: Ignis, Netherite Monstrosity; Ice and Fire: Dragão de Fogo): corrupção de blackstone e magma.
  - **Gélida** (Mowzie's: Frostmaw; Ice and Fire: Dragão de Gelo): corrupção de gelo.
  - **do Vazio** (Cataclysm: Ender Guardian, The Harbinger, Ender Golem): corrupção de sculk e obsidiana chorosa.
  - **Ancestral** (Mowzie's: Ferrous Wroughtnaut, Umvuthi): corrupção de musgo e lama.
  - **Sombria** (Ice and Fire: Dread Lich, Dread Knight): corrupção de terra e areia das almas.
- Novo: ao derrotar o boss, a fenda solta uma recompensa ligada ao tipo (itens do mod do boss, mais experiência) e avisa quem está por perto.
- Novo: as ondas de monstros agora usam os monstros do tipo da fenda (Cataclysm, Mowzie's, Ice and Fire e vanilla).
- Novo: o aviso de fenda aberta mostra o tipo ("Uma Fenda Gélida se abriu perto de...").
- Novo: `/fenda aleatoria [tipo]` (ardente, gelida, do_vazio, ancestral, sombria). Sem o tipo, sorteia um.
- Novo: configuração por tipo em `fendasdocolapso-common.toml` (bosses, monstros e recompensas no formato `id*min-max@chance`) e `experienciaDaRecompensa`.
- Mudou: os bosses de teste (ravager, evoker) e os monstros de teste (zombie, skeleton, enderman) deixaram de ser o padrão. Se o seu `fendasdocolapso-common.toml` antigo tiver `bosses` e `monstros`, essas linhas são ignoradas.
- Fendas só sorteiam bosses de mods instalados. Itens de recompensa que não existirem são ignorados e avisados no log.

## 1.1.0
- Novo: fendas aparecem sozinhas no Overworld (a cada 10 minutos, de 48 a 112 blocos de um jogador).
- Novo: comando `/fenda aleatoria` para abrir uma fenda sorteada perto de você.
- Novo: corrupção (sculk e obsidiana chorosa) se espalha em volta da fenda e some quando ela fecha.
- Novo: ondas de monstros antes do boss (2 ondas de 4 por padrão).
- Novo: arquivo de configuração `fendasdocolapso-common.toml` (intervalo, distâncias, bosses, ondas, raio da corrupção).
- Fendas não visitadas somem sozinhas depois de 30 minutos.

## 1.0.0
- Primeira versão: comando `/fenda criar <boss> [raio]`.
- O boss sai da fenda quando um jogador se aproxima, e a fenda fecha quando ele morre.
