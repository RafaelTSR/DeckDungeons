# 2 — Cartas, mão e cemitério

## Carta e Builder

`Carta` guarda dados fixos. `Builder` é a prancheta: `.atributo`, `.descricao`, `.alvo`, `.resolucao` substituem campos; `.efeito` adiciona à lista. `return this` permite encadear métodos. `build` cria a carta; alvo e resolução não podem ser null. O atributo é opcional. A descrição começa vazia. A lista de efeitos é protegida por List.copyOf.

`CatalogoCartas` contém 38 definições, com IDs preservados. `Deck.adicionar(carta, 3)` insere três referências à mesma definição, não três buffs. Cada deck é uma lista separada. Estados mutáveis são criados no momento da aplicação do efeito.

| Enum | Para que serve |
|---|---|
| TipoCarta | ARMA, ITEM, TECNICA, MAGIA, EVENTO |
| TipoAlvo | SI_MESMO, INIMIGO, ALIADO (inclui o próprio usuário) |
| TipoResolucao | AUTOMATICA, ATAQUE, SALVAGUARDA |
| TipoDano | Identifica a natureza do dano; não significa resistência implementada |

### Ataque e salvaguarda

O campo resolução aceita um valor por carta. Atualmente ResolvedorAcao trata ATAQUE de forma especial e delega as outras resoluções aos efeitos. EfeitoDanoArea realiza a salvaguarda: CD = 8 + modificador do atributo da carta no usuário. O alvo rola d20 + modificador do atributo passado ao EfeitoDanoArea; se ele possui essa salvaguarda cadastrada, rola com vantagem. Sucesso reduz o dano pela metade (divisão inteira). 1/20 naturais são especiais em ataque, não na salvaguarda.

Mãos Flamejantes: INT do Mago determina CD; DES do alvo determina defesa. Uma carta futura pode ter ataque e efeito secundário com salvaguarda mantendo ATAQUE como resolução principal. O efeito secundário precisa implementar o teste; não é suficiente adicionar outro `.resolucao`, pois isso sobrescreve o primeiro. Golpe Atordoante atual não aplica atordoamento.

## Deck, Mao, Cemiterio

Deck tem capacidade 30. `comprar` sorteia uma posição (dado de 1 a N, menos 1 para índice Java) e remove. `devolver` recoloca explicitamente uma carta, lança exceção se cheio. Não há reciclagem automática.

Mao tem limite 7. `completar(deck)` preenche os espaços disponíveis enquanto houver cartas. `comprar(deck)` tenta comprar uma e retorna boolean; `comprar(deck, quantidade)` repete até atingir quantidade ou não poder comprar. `adicionar(carta)` recebe uma carta externa, por exemplo recompensa, sem mexer no deck. `usar(carta)` remove uma ocorrência. `get` acessa índice, `tamanho` conta, `estaVazia` verifica. `getCartas` dá lista não modificável.

`retirarTodas` na mão copia a lista com `List.copyOf`, limpa a original e retorna a cópia. No cemitério cria ArrayList e limpa a original. A diferença é que a cópia do cemitério é modificável; nenhuma das duas clona objetos Carta. Heroi.devolverTudoAoBaralho usa ambos para restaurar o deck após o boss.

Cemitério é a pilha de cartas usadas. `adicionar` armazena; `sortear()` remove uma aleatória; `sortear(tipo)` filtra candidatas e retira uma do tipo pedido; `retirarTodas` transfere tudo; `tamanho` e `getCartas` consultam. As cartas permanentes usadas vão ao cemitério inclusive quando erram. Recompensas temporárias são exceção. Descanso curto devolve até 6; Relembrar devolve uma magia; fim do andar recupera tudo. Ataque de reserva é fora do deck.

### Exemplo de turno com limite 7

| Momento | Deck | Mão | Cemitério |
|---|---:|---:|---:|
| Após completar primeiro turno | 23 | 7 | 0 |
| Usa três | 23 | 4 | 3 |
| Próximo início de turno | 20 | 7 | 3 |

A compra inicial de Heroi continua em 5 antes da complementação do primeiro turno. Não foi alterada nesta revisão.

## DescricaoCarta.java

É uma classe de apresentação estática. `mod` formata o modificador atual com sinal e nome do atributo. `descrever` concatena alvo, resolução, teste de acerto (se ATAQUE), e os textos dos efeitos. `stream().map(...)` transforma cada efeito em uma String, `Collectors.joining("; ")` une todas. Não executa `aplicar` e não rola dados. O método padrão Efeito.descrever devolve o nome da classe quando não sobrescrito.

O atributo `Carta.descricao` é outro conceito: texto fixo escrito no catálogo. Atualmente Combate.mostrarSituacao chama DescricaoCarta.descrever, não getDescricao. Portanto, as descrições cadastradas ainda não são exibidas pelo terminal. Isso foi preservado; em uma alteração funcional futura, basta decidir como combinar ambos os textos na apresentação.
