# Arquitetura — versão mesclada

```
core/
  Main.java
  atores/          Ator, Heroi, Jogador, aventureiros/, inimigos/
  carta/           Carta, CatalogoCartas, Deck, Mao, Cemiterio, enums
  combate/         Combate, Iniciativa, ResolvedorAcao, CatalogoReserva
  dado/            Dados, Teste, Resultado, ModoRolagem
  efeitos/         Interface Efeito
    buffs/         Interface Buff e estados temporários
    condicoes/     Condicao e TipoCondicao
    imediatos/     Dano, cura, compra e recuperação
    aplicadores/   Criação e aplicação de buffs
  stats/           Atributo, Atributos
  andar/           Andar, Sala, TipoSala, Bau, EventoArmadilhas
  excecoes/        PAInsuficienteException, DeckVazioException (legada)
  util/            Entrada, Ranking, Som
jogo/              Jogo, DeckDungeons
testes/            TesteMescla
```

## Hierarquia e responsabilidades

`Ator` guarda vida, atributos, buffs e pontuação. `Heroi` adiciona deck, mão, cemitério, PA, XP e estratégia. `Jogador extends Heroi` mantém o nome da superclasse exigido no trabalho acadêmico; Guerreiro, Mago e Clerigo herdam de Jogador. `Inimigo extends Ator` possui ataques próprios, CA base fixa e IA simples.

`Carta` é a definição compartilhada (Builder, efeitos imutáveis, alvo e resolução obrigatórios). `TipoCarta` classifica; `TipoAlvo` indica receptor; `TipoResolucao` determina a regra de sucesso. `ResolvedorAcao` valida alvo, faz rolagem dos ataques e executa efeitos. `EfeitoDanoArea` ainda resolve salvaguarda internamente, por compatibilidade com Vini. `AtaqueInimigo` usa o mesmo Teste de acerto, mas mantém sua implementação própria. A batalha possui apenas um loop principal (`Combate.iniciar`). `DeckDungeons` coordena salas, XP, restauração e pontuação.

## Buffs e duração

`Ator` possui uma única lista de `Buff`. `Condicao implements Buff` representa as condições vindas de Vini. Cartas armazenam a receita do efeito; o `new Buff...` acontece na aplicação, jamais em um objeto mutável do catálogo. `Combate.iniciarTurnoDe` chama `Ator.iniciarTurno`, inclusive nos inimigos; `Heroi.iniciarTurno` chama `super.iniciarTurno()` antes de PA/compra. Morte causada pelo buff impede ações. `removerBuffsExpirados()` desfaz o bônus através de `aoExpirar` uma só vez. `limparBuffs()` desfaz tudo ao fim da batalha.

Buffs comuns descontam ao final do turno do portador, se estavam ativos no início e não foram renovados durante esse turno. Dano contínuo age e desconta no início. Reaplicar a mesma carta ao mesmo alvo renova a duração sem somar bônus ou restaurar usos de um buff ainda ativo. Cartas distintas podem acumular. Buffs consumíveis também expiram ao uso.

## Pendências

Afinidades tipadas ainda não implementadas. Um inimigo por combate; área ainda representa salvaguarda de alvo único. O sistema de resolução de salvaguardas deve migrar para um contexto de ação ao expandir. Separação completa de regras e console (há System.out e som no core), balanceamento, progressão para mais andares, definição geral de acúmulo, novas cartas e JSON continuam pendentes. Ver decisões no MESCLA.md. A arquitetura anterior completa foi preservada em docs/ARQUITETURA-original.md.
