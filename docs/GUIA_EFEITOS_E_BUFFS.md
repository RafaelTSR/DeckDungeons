# Efeitos e buffs

Os efeitos representam o que uma carta faz quando é utilizada. Uma carta pode causar dano, recuperar vida, comprar cartas ou aplicar uma proteção temporária, por exemplo.

Um `Efeito` descreve uma ação. Já um `Buff` representa um estado que fica ativo em um personagem durante algum tempo ou até ser consumido.

## Interface Efeito

O método `aplicar(usuario, alvo, carta)` executa o efeito da carta. O método `descrever(usuario, carta)` gera um texto explicando o efeito, sem executá-lo.

### Efeitos de dano e cura

| Construtor | Funcionamento |
|---|---|
| `EfeitoDano(dados, tipoDano)` | Causa dano e soma o modificador do atributo da carta. |
| `EfeitoDano(dados, tipoDano, atributo)` | Permite informar o atributo usado no dano. `null` desativa esse modificador. |
| `EfeitoDano(dados, tipoDano, atributo, ataques)` | Define uma quantidade de ataques separados. |
| `EfeitoDano(dados, tipoDano, atributo, ataques, dadosExtra)` | Acrescenta dados adicionais em cada acerto. |
| `EfeitoDanoArea(dados, tipoDano, atributoSalvaguarda)` | Realiza uma salvaguarda e reduz o dano pela metade em caso de sucesso. Atualmente usa um alvo. |
| `EfeitoCura(dado)` | Recupera vida usando os dados e o atributo da carta, se houver. |
| `EfeitoCura(dado, atributo)` | Permite definir o atributo da cura. |
| `EfeitoCura(dado, atributo, bonusFixo)` | Acrescenta um valor fixo à cura. |
| `EfeitoCura(dado, atributo, bonusFixo, somaNivel)` | Pode acrescentar o nível do herói à cura. |

Exemplo de um efeito de ataque com 2d6 de dano:

```java
.atributo(Atributo.FORCA)
.efeito(new EfeitoDano(new Dados(2, 6), TipoDano.CONTUNDENTE))
```

Nesse exemplo, os dois dados pertencem ao mesmo ataque. Para fazer dois ataques separados de 1d6, podemos usar:

```java
.efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE, Atributo.FORCA, 2))
```

Cada ataque realiza seu próprio teste de acerto. Em um crítico, os dados de dano são rolados novamente, mas o modificador fixo não é dobrado.

### Outros efeitos

| Construtor | Funcionamento |
|---|---|
| `EfeitoBuffCA(valor, turnos)` | Aumenta a CA por uma quantidade de turnos. |
| `EfeitoBuff(tipo, valor, consumivel, noUsuario)` | Aplica uma condição por dois turnos. |
| `EfeitoBuff(tipo, valor, consumivel, noUsuario, turnos)` | Permite definir a duração da condição. |
| `EfeitoBuff(tipo, valor, atributoDoValor, consumivel, noUsuario)` | Soma um modificador ao valor, com duração de dois turnos. |
| `EfeitoBuff(tipo, valor, atributoDoValor, consumivel, noUsuario, turnos)` | Permite definir todos esses parâmetros. |
| `EfeitoAplicarBuff(fabrica)` | Cria e aplica uma nova instância de buff. |
| `EfeitoDanoExtra(dado, tipo, usos)` | Acrescenta dano por uma quantidade de usos. |
| `EfeitoDanoExtra(dado, tipo, usos, turnos)` | Limita o efeito por usos ou turnos. |
| `EfeitoDanoPorTurno(dano, tipoDano, turnos)` | Causa dano no início do turno do alvo. |
| `EfeitoComprar(quantidade)` | Compra cartas respeitando o limite da mão. |
| `EfeitoRelembrar()` | Recupera uma magia do cemitério. |
| `EfeitoDescanso()` | Aplica descanso curto ao usuário e ao alvo, sem repetir se forem o mesmo personagem. |

## Condições

A classe `Condicao` implementa a interface `Buff`. O `TipoCondicao` indica qual regra será usada enquanto a condição estiver ativa.

| Tipo | Funcionamento |
|---|---|
| `BONUS_CA` | Aumenta a classe de armadura. |
| `VANTAGEM_ACERTO` | Dá vantagem ao atacante. |
| `VANTAGEM_CONTRA` | Dá vantagem a quem ataca o personagem afetado. |
| `DESVANTAGEM_CONTRA` | Dá desvantagem a quem ataca o personagem afetado. |
| `BONUS_PROXIMA_MAGIA` | Aumenta o dano da próxima magia ofensiva. |
| `BENCAO` | Acrescenta 1d4 ao teste de acerto das cartas de ataque. |

Exemplo de uma proteção de +4 na CA durante dois turnos:

```java
.efeito(new EfeitoBuff(TipoCondicao.BONUS_CA, 4, false, true, 2))
```

O `false` indica que a condição não é consumida ao ser usada. O `true` indica que o efeito será aplicado no próprio usuário da carta.

## Classes de buff

| Classe | Funcionamento |
|---|---|
| `BuffCA` | Aumenta a CA durante alguns turnos. |
| `BuffAtributo` | Aumenta um atributo e retira o bônus quando expira. |
| `BuffDanoExtra` | Acrescenta dano até acabar seus usos ou sua duração. |
| `BuffDanoPorTurno` | Causa dano no início dos turnos. |
| `Condicao` | Controla condições como vantagem, proteção e Bênção. |

A interface `Buff` possui métodos como `aoAplicar`, `aoExpirar`, `aoIniciarTurno` e `aoFinalizarTurno`. Eles definem o que acontece em cada momento. O método `ativo()` verifica se o efeito ainda está funcionando. O valor `-1` indica ausência do limite correspondente de turnos ou usos.

Um buff comum perde duração no final do turno do personagem que o recebeu, desde que já estivesse ativo no início e não tenha sido renovado. Dano contínuo age e perde duração no início do turno. Quando a mesma carta reaplica um buff equivalente, sua duração é renovada sem somar novamente o bônus ou restaurar usos. Cartas diferentes podem acumular efeitos. Os buffs são removidos ao final da batalha.

### Criando um buff de atributo

```java
.efeito(new EfeitoAplicarBuff(() -> new BuffAtributo(Atributo.FORCA, 2, 3)))
```

Esse exemplo aumenta a Força em 2 durante três turnos. O `Supplier` recebe uma função que cria o buff quando o efeito é aplicado. Assim, cada personagem recebe sua própria instância, com sua própria duração.

## Organização dos efeitos

As classes ficam dentro de `core.efeitos` e seus subpacotes:

- `buffs`: estados temporários e a interface `Buff`.
- `condicoes`: tipos e implementação das condições.
- `imediatos`: dano, cura, compra de cartas e recuperação.
- `aplicadores`: efeitos que criam buffs e condições.

Ao cadastrar uma carta, é necessário importar as classes dos subpacotes usados. Por exemplo:

```java
import core.efeitos.imediatos.EfeitoDano;
import core.efeitos.aplicadores.EfeitoBuffCA;
import core.efeitos.buffs.BuffAtributo;
import core.efeitos.aplicadores.EfeitoAplicarBuff;
```

O import `core.efeitos.*` não inclui automaticamente os subpacotes.
