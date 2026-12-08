# Atores e personagens

No jogo, chamamos de ator qualquer personagem que participa de um combate. Tanto os heróis quanto os inimigos possuem vida, atributos e podem receber efeitos.

## Hierarquia das classes

```text
Ator
├── Heroi
│   └── Jogador
│       ├── Guerreiro
│       ├── Mago
│       └── Clerigo
└── Inimigo
```

## Ator.java

É a classe que guarda as informações em comum entre os personagens.

| Método | Funcionamento |
|---|---|
| `getCA()` | Calcula a classe de armadura, incluindo os bônus ativos. |
| `receberDano()` | Diminui a vida sem deixar o valor ficar negativo. |
| `curar()` | Recupera vida até o máximo, sem reviver personagens. |
| `restaurarVida()` | Restaura a vida, inclusive de personagens caídos. |
| `getBonusAcerto()` | Retorna o modificador do atributo usado no ataque. |
| `estaVivo()` | Verifica se o personagem ainda está vivo. |
| `getPontos()` | Retorna os pontos de dano e cura registrados. |

A CA base dos heróis é 10 mais o modificador de Destreza. Os inimigos possuem uma CA base cadastrada. O tipo de dano existe no código, mas as resistências por tipo ainda não estão implementadas.

### Buffs no ator

Os buffs ficam em uma lista dentro de `Ator`. O método `adicionarBuff` aplica o efeito ou renova sua duração quando já existe um buff equivalente da mesma carta.

O `fontesBuff` é um `IdentityHashMap` que associa cada instância à sua origem. O conjunto `buffsDoInicio` guarda os efeitos que estavam ativos quando o turno começou. Assim, um buff recebido no próprio turno não perde duração imediatamente.

No início do turno, `iniciarTurno()` executa os efeitos que precisam agir nesse momento, como dano contínuo. No final, `finalizarTurno()` atualiza os buffs comuns. Os efeitos expirados são removidos e seus bônus desfeitos. `limparBuffs()` remove todos ao final do combate.

As condições são um tipo de buff. Métodos como `getCondicoes`, `usarCondicao` e `valorCondicoes` permitem consultar, consumir ou somar seus valores.

## Heroi.java

Além das informações herdadas de `Ator`, o herói tem cartas, pontos de ação (PA), experiência e nível.

| Método | Funcionamento |
|---|---|
| `iniciarTurno()` | Processa os buffs, recupera PA e completa a mão. |
| `jogarCarta()` | Verifica a carta e o alvo, gasta PA e resolve a ação. |
| `ganharXP()` | Adiciona experiência e verifica a subida de nível. |
| `relembrarMagia()` | Recupera uma magia usada para o deck. |
| `descansoCurto()` | Recupera um quinto da vida máxima e até seis cartas usadas. |
| `receberCarta()` | Recebe uma recompensa temporária na mão ou na fila. |
| `devolverTudoAoBaralho()` | Recupera as cartas permanentes da mão e do cemitério. |
| `fimDoAndar()` | Restaura os recursos do herói para a progressão. |

O herói começa com 5 PA e recebe mais 5 nos turnos seguintes, até o limite de 10. A mão comporta até 7 cartas. Mesmo que um ataque erre, a carta e os PA são gastos.

## Aventureiros

Os três personagens possuem atributos e decks diferentes. A ordem dos atributos é Força, Destreza, Constituição, Inteligência, Sabedoria e Carisma.

| Herói | PV | FOR/DES/CON/INT/SAB/CAR | Salvaguardas | Dado de vida |
|---|---:|---|---|---:|
| Guerreiro | 16 | 18/12/16/8/12/8 | FOR, CON | 10 |
| Mago | 10 | 8/12/12/18/14/10 | INT, SAB | 6 |
| Clérigo | 12 | 12/10/12/10/18/12 | SAB, CAR | 8 |

Cada construtor define os atributos e monta o deck inicial de 30 cartas através de `modificaRegra()`. O dado de vida é usado no cálculo do aumento de PV ao subir de nível.

## Inimigos

A classe `Inimigos` reúne métodos que criam os inimigos, como Goblin, Hobgoblin, Bugbear, Goblin Chefe e Arthur. Cada chamada cria um inimigo novo.

`Inimigo` guarda informações como CA, XP concedido e quantidade de ataques por turno. O método `agir()` escolhe um herói vivo e uma ação disponível.

`AtaqueInimigo` guarda os dados de cada ataque, como bônus de acerto, dados de dano e tipo de dano. Diferentemente dos heróis, os inimigos não precisam de cartas nem de PA para atacar.
