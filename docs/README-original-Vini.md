# Deck Dungeons

Jogo de cartas por turnos para **2 jogadores**, em Java (console). Os dois formam uma dupla de aventureiros
e atravessam as 10 salas do **andar 1** de uma masmorra. Cada jogador escolhe um personagem diferente
(Guerreiro, Mago ou Clérigo) e joga com o seu baralho de 30 cartas. As regras de combate são inspiradas no
D&D 5e: d20 contra a CA, salvaguardas, vantagem e desvantagem, XP e níveis.

## Como rodar

Precisa do **JDK 11 ou mais novo**.

- Windows: `run.bat`
- Linux/Mac: `./run.sh`
- Qualquer sistema, na pasta do projeto (a que tem `core`, `jogo` e `testes`):
  ```
  javac -encoding UTF-8 -d out $(find . -name "*.java")     (Linux/Mac)
  java -cp out core.Main
  ```
  No Windows (PowerShell): `javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)`

Para demonstrar uma sala específica (por exemplo, o evento da sala 8): `java -cp out core.Main 8`.

Para rodar um teste: `run.bat testes.TesteFaseH` ou `./run.sh testes.TesteFaseH`.

## Como jogar

1. Cada jogador escolhe um personagem (1 a 3). Não pode repetir.
2. Em cada sala, os dois jogadores e o inimigo rolam **iniciativa** (d20 + bônus) e agem em ordem.
3. No seu turno você ganha PA (pontos de ação), compra 1 carta e joga quantas cartas puder pagar.
   Digite o número da carta, ou `0` para encerrar o turno.
4. O combate termina quando o inimigo cai (vitória) ou os dois jogadores caem (game over).

### Regras principais

- **PA:** começa com 5, ganha +5 a cada turno (a partir do segundo), acumula até 10.
- **Mão:** 5 cartas no início, compra 1 por turno, sem limite de mão.
- **Cartas:** as armas voltam ao baralho depois de usadas; as outras vão para o cemitério.
- **Ataque:** d20 + modificador + proficiência contra a CA do alvo.
- **Magias em área:** o alvo faz uma salvaguarda contra CD = 8 + proficiência + atributo de conjuração
  (sucesso = metade do dano). Quem tem proficiência naquela salvaguarda rola com vantagem.
- **Inimigos:** atacam um jogador vivo sorteado a cada ataque.
- **XP e níveis:** cada jogador de pé recebe o XP completo do inimigo; subir de nível aumenta a vida.
- **Sala 5 (mini Boss):** depois dele há um descanso curto (1/5 da vida e 6 cartas voltam ao baralho).
- **Sala 8:** evento do Corredor das Armadilhas (testes de atributo, com um baú recursivo de recompensa).
- **Sala 10 (Boss):** Arthur, Rei dos Goblinoides. Ao vencê-lo, o andar termina e todos se recuperam.

## Estrutura do projeto

```
jogo/                 interface Jogo e a classe DeckDungeons (o jogo em si)
core/
  Main.java           ponto de entrada
  atores/             Ator, Jogador (superclasse), Guerreiro/Mago/Clerigo (final), Inimigo e a fábrica Inimigos
  carta/              Carta, CatalogoCartas, Deck, Mao, Cemiterio e enums
  efeitos/            Efeito (interface) e os efeitos das cartas (dano, área, cura, buff, comprar...)
  combate/            Combate (uma sala) e Iniciativa
  andar/              Andar, Sala, EventoArmadilhas e Bau (recursão)
  dado/               Dados, Teste (d20, acerto, salvaguarda), Resultado, ModoRolagem
  stats/              Atributo e Atributos
  excecoes/           DeckVazioException e PAInsuficienteException
  util/               Entrada (leitura segura), Ranking (arquivo) e Som (Java Sound)
testes/               um teste por fase de desenvolvimento (B a H)
docs/                 UML, roteiro do trabalho, referências/IA, diário e roteiro do vídeo
```

## Onde está cada requisito do enunciado

| Requisito | Onde |
|---|---|
| Interface `Jogo` com `iniciarJogo`, `jogarTurno`, `jogoAcabou` e `criarNumeroAleatorio` estático | `jogo/Jogo.java` |
| Classe do jogo que implementa a interface + `pontuacao()` | `jogo/DeckDungeons.java` |
| Superclasse `Jogador` (`setPersonagem`, `pensarEstrategia`, `aplicarEstrategia`) | `core/atores/Jogador.java` |
| Personagens como subclasses `final` (`modificaRegra`, `contarHistoria`) | `core/atores/aventureiros/` |
| Herança, polimorfismo e métodos abstratos | `Ator` → `Jogador` → personagens; `Efeito` e suas implementações |
| Coleções | `ArrayList` (deck, mão, cemitério, salas), `HashSet` (personagens escolhidos), `EnumMap` (atributos) |
| Tratamento de exceções | `core/util/Entrada.java`, `core/excecoes/`, `Ranking` |
| Números aleatórios | `core/dado/Dados.java`, `Jogo.criarNumeroAleatorio` |
| Loop de turnos e condição de término | `DeckDungeons.jogarAndar` / `jogoAcabou` |
| Bônus: ranking em arquivo | `core/util/Ranking.java` (`ranking.csv`) |
| Bônus: efeitos sonoros (Java Sound) | `core/util/Som.java` |
| Bônus: recursão | `core/andar/Bau.java` (baú dentro de baú) |

## Ranking e som

- Ao fim de cada partida, o resultado de cada jogador é salvo em `ranking.csv` (na pasta onde o jogo roda) e o
  top 5 aparece na tela.
- Os sons são gerados na hora. Se o computador não tiver áudio, o jogo segue sem som.
  Para desligar: `Som.setAtivo(false)` no começo do `Main`.

## Documentação da entrega

Veja a pasta `docs/`: `UML.md`, `roteiro.md` (regras, personagens, turno e fim), `ia_e_referencias.md`,
`diario_de_desenvolvimento.md` e `roteiro_do_video.md`.
