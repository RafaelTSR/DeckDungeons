# Organização do projeto

O código do Deck Dungeons está dividido em pacotes. Cada pacote reúne classes relacionadas a uma parte do jogo, como personagens, cartas ou combate.

## Estrutura das pastas

```text
core/
  atores/       Personagens e inimigos
  carta/        Cartas, deck, mão e cemitério
  combate/      Turnos, iniciativa e resolução de ações
  dado/         Rolagens e testes
  efeitos/      Dano, cura, buffs e condições
  stats/        Atributos
  andar/        Salas, eventos e baús
  excecoes/     Exceções do jogo
  util/         Entrada, ranking e som do terminal
jogo/           Controle da partida no terminal
ui/             Interface gráfica JavaFX
assets/         Imagens e áudios
```

## Personagens

A classe `Ator` é a base dos personagens que participam do combate. Ela guarda informações como vida, atributos e buffs. A classe `Heroi` herda de `Ator` e acrescenta o deck, a mão, o cemitério, os pontos de ação e a experiência.

`Jogador` herda de `Heroi` e serve de base para Guerreiro, Mago e Clérigo. Já `Inimigo` herda diretamente de `Ator` e possui ataques próprios, sem precisar usar um deck.

## Cartas e combate

A classe `Carta` guarda os dados de uma carta, como nome, custo, atributo, tipo de alvo e efeitos. O `CatalogoCartas` reúne as cartas disponíveis no jogo.

O `ResolvedorAcao` verifica se o alvo é válido, realiza o teste de acerto quando necessário e aplica os efeitos. Os ataques dos inimigos também utilizam o sistema de testes, através de `AtaqueInimigo`.

Na versão de terminal, `Combate` controla os turnos e `DeckDungeons` organiza a passagem pelas salas, as recompensas e a progressão.

## Efeitos temporários

Cada ator possui uma lista de buffs ativos. Quando uma carta aplica um buff, uma nova instância é criada para o personagem que vai recebê-lo. O ator controla a duração e remove os efeitos quando acabam.

Os buffs comuns perdem duração ao final do turno do personagem que os possui. Já os efeitos de dano contínuo agem no início do turno. Ao terminar a batalha, os buffs são removidos.

## Interface gráfica

A pasta `ui` contém as classes JavaFX. `MainFX` abre a janela e a `TelaMenu` apresenta as opções iniciais. Existem telas para escolher os heróis, consultar as regras, jogar e visualizar o resultado.

O `ControladorCombate` faz a ligação entre a tela de combate e as regras do jogo. Os componentes `AtorView`, `CartaView` e `MaoView` mostram os personagens e as cartas. O `GerenciadorAudio` cuida da música e dos efeitos sonoros.

O núcleo ainda possui mensagens de console. A interface de combate aproveita essas mensagens para mostrar o histórico da partida.
