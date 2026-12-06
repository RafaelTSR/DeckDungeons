# 1 — Atores e personagens

Leia `Ator.java`, `Heroi.java`, `Jogador.java`, depois `aventureiros` e `inimigos`.

## Hierarquia

```text
Ator
├── Heroi
│   └── Jogador
│       ├── Guerreiro
│       ├── Mago
│       └── Clerigo
└── Inimigo
```

`Ator` representa quem participa do combate, não necessariamente quem usa cartas. `Heroi` acrescenta recursos jogáveis. `Jogador` é uma classe abstrata intermediária preservada na mescla; somente chama `super`. A interface `jogo.Jogo` e `DeckDungeons` usam o tipo Jogador. Não removemos essa classe, nem confirmamos o enunciado acadêmico atual.

## Ator.java — leitura por blocos

- Estado: nome, vida atual/máxima, atributos, lista de buffs, lista de salvaguardas, dano e cura registrados.
- `getCABase`: 10 + modificador de DES; `Inimigo` sobrescreve para usar CA cadastrada. `getCA` soma bônus de buffs ativos.
- `receberDano`: não aceita dano negativo como cura, limita PV a zero. A sobrecarga com TipoDano ainda delega à versão simples; afinidades não foram implementadas.
- `curar`: limita cura a PV máximo, não revive. `restaurarVida` restaura inclusive caídos; `aumentarVidaMaxima` não revive.
- `getBonusAcerto`: modificador do atributo, ou zero para null. `getProficiencia` retorna zero. `adicionarSalvaguarda` cadastra vantagem (não proficiência). `getBonusIniciativa` existe, mas a iniciativa atual usa DES inteiro em Teste.iniciativa.
- `registrarDanoCausado`, `registrarCura`, `getPontos`: pontuação é dano + cura efetivamente registrados pelos chamadores.

### Buffs e estruturas mais difíceis

`fontesBuff` é um IdentityHashMap: as chaves são as instâncias dos buffs. O valor é uma String com ID da carta, classe do buff e, se Condicao, seu tipo. Essa chave textual permite renovar um buff equivalente; a origem não inclui o ator lançador. `buffsDoInicio` guarda as instâncias presentes no início do turno, também por identidade.

`adicionarBuff(buff, carta)` procura um buff ativo de mesma chave. Se existe, renova apenas a duração e o tira do conjunto de buffs que serão descontados no fim do turno. Senão chama a outra sobrecarga para aplicar o novo buff. `adicionarBuff(buff)` valida e aplica a instância, sem chave de carta.

`iniciarTurno` guarda os buffs presentes, chama `aoIniciarTurno` dos ativos enquanto o ator estiver vivo e remove expirados. `finalizarTurno` chama `aoFinalizarTurno` dos que estavam presentes e não foram renovados. Assim, uma proteção aplicada durante o próprio turno não expira imediatamente. Dano contínuo desconta no início. `limparBuffs` desfaz todos ao final da luta.

`removeIf`: o lambda retorna true para remover um buff expirado. Antes disso, limpa as estruturas auxiliares e executa `aoExpirar`, que desfaz bônus de atributos. `List.copyOf` protege a estrutura da lista, não clona seus objetos.

`getCondicoes` usa stream: `filter(Condicao.class::isInstance)` mantém somente Condicao; `map(Condicao.class::cast)` converte; `filter(Condicao::ativo)` exclui expirados; `toList` produz a lista. `usarCondicao` encontra a primeira do tipo e consome somente se consumível. `valorCondicoes` soma valores; `consumirBonusProximaMagia` consome todas as desse tipo. `adicionarCondicao` é um caminho de compatibilidade que substitui por nome e tipo; não é a mesma regra de renovação do caminho com Carta.

## Heroi.java — leitura por blocos

| Método/estado | O que faz |
|---|---|
| PA_INICIAL / PA_POR_TURNO / PA_MAXIMO | 5 / 5 / 10 |
| CARTAS_MAO_INICIAL | 5, separado do limite 7 da Mao |
| personagensEscolhidos | HashSet estático; add retorna false se ID repetido |
| pensarEstrategia / aplicarEstrategia | Guarda carta e alvo e depois executa a escolha, limpando-a |
| iniciarTurno | super primeiro; se vivo, PA, recompensas e completar mão |
| jogarCarta | Valida presença e alvo, desconta PA, remove da mão, resolve, guarda carta permanente no cemitério |
| ganharXP / subirDeNivel | XP acumulado, compara tabela; aumenta nível e PV por valor fixo getDadoDeVida + CON (mínimo 1) |
| relembrarMagia | Sorteia magia usada e devolve ao deck |
| descansoCurto | Cura 1/5 dos PV máximos, mínimo 1; recupera até 6 cartas usadas, só se vivo |
| receberCarta | Recompensa temporária entra na mão ou na fila |
| entregarRecompensasPendentes | peekFirst consulta; removeFirst retira após sucesso da inclusão na mão |
| devolverTudoAoBaralho | Transfere mão e cemitério, exclui recompensas temporárias |
| fimDoAndar | Limpa buffs, restaura PA e vida, recupera cartas, compra mão inicial |

O primeiro turno não acrescenta PA aos 5 iniciais. O PA não gasto permanece. A carta errada em ataque também é gasta. A recompensa temporária não entra no cemitério; cópias iguais priorizam gastar a recompensa.

## Aventureiros

Cada construtor chama `super(nome, PV, atributos)`; a ordem é FOR, DES, CON, INT, SAB, CAR. Depois cadastra vantagens de salvaguarda e chama `modificaRegra`, que monta o deck inicial de 30 cartas (não chame novamente para reinicializar sem entender o estado do deck). `contarHistoria` imprime apresentação. `getDadoDeVida` devolve um número fixo usado na progressão.

| Classe | PV | Atributos FOR/DES/CON/INT/SAB/CAR | Salvaguardas | Dado de vida |
|---|---:|---|---|---:|
| Guerreiro | 16 | 18/12/16/8/12/8 | FOR, CON | 10 |
| Mago | 10 | 8/12/12/18/14/10 | INT, SAB | 6 |
| Clerigo | 12 | 12/10/12/10/18/12 | SAB, CAR | 8 |

## Inimigos

- `Inimigos`: catálogo de métodos estáticos que criam instâncias novas (`goblin`, `hobgoblin`, `bugbear`, `goblinChefe`, `arthur`). Não reutiliza o mesmo inimigo vivo em várias salas.
- `Inimigo`: recebe nome, PV, CA, bônus de iniciativa legado, DES, XP e ataques por turno. Os demais atributos começam em 10. `agir` sorteia a cada ataque um herói ainda vivo e uma ação da lista. Chefes são configurados com mais ataques, sem nova classe.
- `AtaqueInimigo`: recebe nome, bônus fixo de acerto, Dados, bônus fixo de dano, Dados extras opcionais e TipoDano. `executar` consulta vantagem/desvantagem, rola contra CA, dobra dados em crítico e aplica dano extra de buff. Ataques inimigos não usam deck nem PA.

Exercício: compare Goblin e Goblin Chefe em Inimigos.java; identifique os argumentos que mudam sem executar nada.
