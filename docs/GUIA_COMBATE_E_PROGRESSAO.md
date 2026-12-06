# 4 — Consulte depois de estudar os atores e efeitos

## Fluxo geral

`core.Main` escolhe modo normal, automático (--auto) ou sala inicial. `jogo.DeckDungeons` implementa `Jogo`, escolhe dois personagens, percorre salas do primeiro andar, chama Combate ou evento, distribui XP, descanso e resultado final. `Jogo` é a interface acadêmica com iniciarJogo, jogarTurno, jogoAcabou e método de dado estático.

## core.combate

- `Iniciativa`: empacota ator, DES inteiro e d20 de desempate; Comparator ordena maior primeiro. Empates inclusive no d20 mantêm ordem da lista, pela ordenação estável. Ordem definida no início da batalha.
- `Combate`: rola iniciativa, executa rodadas (limite 100), chama iniciarTurnoDe, pula mortos, executa turno do herói ou inimigo, chama finalizarTurno, limpa buffs ao encerrar. `turnoDoJogador` usa leitura do console; `mostrarSituacao` mostra cartas e condições; `escolherAlvo` seleciona inimigo, próprio ou aliado vivo. Modo automático sorteia cartas que cabem nos PA.
- `CatalogoReserva`: ataque de 1 PA, 1d4 contundente + FOR, disponível quando mão e deck vazios; não entra no cemitério.
- `ResolvedorAcao`: valida atores vivos e equipes. Se ATAQUE, consome eventual bônus de próxima magia, filtra efeitos de dano, usa o maior número de ataques, executa uma rolagem por ataque e somente componentes correspondentes. Bênção adiciona d4. Após acerto aplica dano extra; outros efeitos só se houve acerto e alvo vive. Para outras resoluções chama aplicar de cada efeito, inclusive salvaguarda implementada em EfeitoDanoArea.

## core.dado e stats

`Dados`: quantidade e lados, Random compartilhado; `rolar` soma resultados. `Atributos`: EnumMap base e bônus; `merge` soma valor, `floorDiv(valor-10,2)` arredonda para baixo mesmo com negativos. `Teste`: vantagem usa maior de dois d20, desvantagem menor; se ambas as condições ocorrem, rolagem normal. `Resultado`: guarda dado, bônus, alvo e sucesso. 20/1 naturais só decidem automaticamente no ataque.

## core.andar

`Andar.andar1` cadastra 10 salas: 1–3 Goblin, 4 Hobgoblin, 5 Goblin Chefe, 6–7 Bugbear, 8 evento, 9 Hobgoblin, 10 Arthur. `Sala` guarda número, TipoSala e inimigo (null no evento). `EventoArmadilhas` percorre heróis vivos, escolhe caminho, testa atributo/CD, dá dano d6 em falha ou possível recompensa em sucesso. `Bau` usa recursão para modelar baús internos, com limite de profundidade.

## core.util e exceções

`Entrada.lerInteiro`: Scanner, repete até entrada numérica no intervalo; fim da entrada encerra com exceção. `Ranking`: arquivo ranking.csv com data, personagem, pontos, resultado e sala; lê e ordena por pontos. `Som`: gera amostras de áudio e toca por Java Sound; pode desativar para testes. `PAInsuficienteException`: custo excede saldo; `DeckVazioException`: tipo de exceção específico preservado (Deck.comprar atual retorna null no vazio).

## JavaFX futuramente

O núcleo ainda contém System.out e algumas entradas bloqueantes. Não foi separado nesta revisão. Para interface gráfica, estudar Stage, Scene, layouts, Button e eventos; depois adaptar o controle dos turnos sem bloquear o JavaFX Application Thread. Preserve as regras em Heroi, Ator, efeitos e ResolvedorAcao.
