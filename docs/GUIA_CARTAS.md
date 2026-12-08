# Cartas, deck, mão e cemitério

As cartas representam as ações que os heróis podem realizar durante o combate. Cada herói possui seu próprio deck, mas as definições das cartas ficam no catálogo.

## Carta.java e Builder

A classe `Carta` guarda as informações de uma carta, como seu nome, custo em PA, atributo, descrição, alvo e efeitos.

O `Builder` permite configurar uma carta aos poucos. Métodos como `.atributo()`, `.alvo()` e `.resolucao()` definem suas características, enquanto `.efeito()` acrescenta um efeito. O método `.build()` cria a carta. Como os métodos retornam `this`, podemos encadear as chamadas.

O `CatalogoCartas` reúne as definições das cartas. Quando usamos `deck.adicionar(carta, 3)`, colocamos três referências da mesma carta no deck. Os efeitos temporários de cada personagem são criados separadamente durante o combate.

| Enum | Função |
|---|---|
| `TipoCarta` | Classifica a carta como arma, item, técnica, magia ou evento. |
| `TipoAlvo` | Indica se a carta pode ser usada no próprio usuário, em um aliado ou em um inimigo. |
| `TipoResolucao` | Define se a ação é automática, um ataque ou uma salvaguarda. |
| `TipoDano` | Identifica o tipo de dano causado. |

O tipo `ALIADO` também permite que o personagem seja alvo da própria carta.

## Ataques e salvaguardas

Uma carta de ataque precisa passar por um teste de acerto. O `ResolvedorAcao` compara o D20 mais o modificador do atacante com a CA do alvo.

Na salvaguarda, quem realiza o teste é o alvo. A dificuldade é calculada com 8 mais o modificador do atributo da carta. O alvo rola o D20 e soma o modificador do atributo usado para se defender. Caso tenha vantagem naquela salvaguarda, utiliza o maior resultado de dois D20.

Por exemplo, em Mãos Flamejantes, a Inteligência do Mago define a dificuldade e a Destreza do alvo é usada na defesa. Se o alvo passar no teste, recebe metade do dano. Essa regra é aplicada pelo `EfeitoDanoArea`, que atualmente trabalha com um alvo por vez.

## Deck.java

O deck comporta 30 cartas. O método `comprar()` sorteia uma posição e remove a carta escolhida. O método `devolver()` coloca uma carta de volta no deck, respeitando sua capacidade.

Quando o deck fica vazio, ele não é preenchido automaticamente com as cartas do cemitério.

## Mao.java

A mão contém as cartas que estão disponíveis para o jogador naquele momento. Seu limite é de 7 cartas.

| Método | Função |
|---|---|
| `completar(deck)` | Compra cartas até preencher a mão ou acabar o deck. |
| `comprar(deck)` | Tenta comprar uma carta. |
| `comprar(deck, quantidade)` | Tenta comprar a quantidade informada. |
| `adicionar(carta)` | Coloca uma carta diretamente na mão. |
| `usar(carta)` | Remove uma ocorrência da carta usada. |
| `retirarTodas()` | Retira todas as cartas da mão e devolve uma lista com elas. |
| `getCartas()` | Permite consultar as cartas da mão. |

## Cemiterio.java

O cemitério guarda as cartas permanentes que já foram usadas, mesmo quando um ataque erra. O método `sortear()` retira uma carta aleatória, e também existe uma versão que permite escolher o tipo da carta.

Algumas ações recuperam cartas do cemitério. O descanso curto recupera até seis cartas, Relembrar recupera uma magia e o fim do andar recupera todas as cartas permanentes. Recompensas temporárias e o ataque de reserva não entram no cemitério.

### Exemplo de uma partida

| Momento | Deck | Mão | Cemitério |
|---|---:|---:|---:|
| Primeiro turno com a mão completa | 23 | 7 | 0 |
| Depois de usar três cartas | 23 | 4 | 3 |
| Início do próximo turno | 20 | 7 | 3 |

## DescricaoCarta.java

Essa classe monta o texto que explica o funcionamento de uma carta. O método `descrever()` mostra informações como alvo, resolução, modificadores e efeitos, levando em conta os atributos do personagem que vai utilizá-la.

Ela apenas gera texto. Não realiza rolagens de dados, não aplica efeitos e não modifica o personagem. Existe também a descrição fixa cadastrada na própria classe `Carta`.
