# Histórico de versões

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
