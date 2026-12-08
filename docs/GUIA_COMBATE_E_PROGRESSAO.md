# Combate e progressão

O combate acontece por turnos. Os dois heróis enfrentam um inimigo e cada personagem realiza suas ações de acordo com a ordem de iniciativa.

## Ordem dos turnos

A classe `Iniciativa` organiza os atores pela Destreza. Caso dois personagens tenham o mesmo valor, uma rolagem de D20 serve para desempatar. A ordem é definida no início da batalha e permanece durante o combate.

Na versão de terminal, `Combate` controla as rodadas. No início de cada turno são processados os efeitos ativos do personagem. Se ele ainda estiver vivo, poderá realizar suas ações. Ao finalizar o turno, os buffs comuns têm sua duração atualizada. Personagens mortos não realizam ações.

Os heróis utilizam cartas e pontos de ação. Os inimigos escolhem ataques da sua própria lista. Quando um herói fica sem cartas na mão e no deck, existe um ataque de reserva que custa 1 PA e causa 1d4 de dano contundente mais o modificador de Força.

## ResolvedorAcao.java

O resolvedor é responsável por verificar o alvo e executar os efeitos das cartas.

Em uma carta de ataque, primeiro é calculado o bônus de acerto. Caso o personagem tenha Bênção, é acrescentado um D4. Depois é feita a rolagem contra a CA do alvo. Se o ataque acertar, os efeitos de dano são aplicados. Se errar, o ataque não causa esse dano.

Algumas cartas possuem mais de um ataque. Nesse caso, cada ataque tem sua própria rolagem. Os efeitos secundários de uma carta de ataque só são aplicados se pelo menos um ataque acertar e o alvo continuar vivo.

Cartas que não utilizam a resolução de ataque executam seus efeitos diretamente. Quando existe uma salvaguarda, o próprio efeito correspondente realiza o teste.

O resolvedor também permite cadastrar um ouvinte que recebe o resultado da rolagem. A interface usa esse resultado para reproduzir o som de erro, sem precisar colocar código JavaFX dentro do núcleo.

## Dados e atributos

`Dados` representa uma quantidade de dados e o número de lados de cada um. Por exemplo, `new Dados(2, 6)` representa 2d6, ou seja, a soma de dois dados de seis lados.

`Atributos` guarda os valores base e os bônus de cada atributo. O modificador é calculado por `(valor - 10) / 2`, arredondado para baixo. Um atributo de 18 possui modificador +4, enquanto um atributo de 9 possui modificador -1.

A classe `Teste` realiza as rolagens. Com vantagem, são rolados dois D20 e usado o maior. Com desvantagem, é usado o menor. Quando as duas condições estão presentes, a rolagem é normal.

`Resultado` guarda as informações da rolagem e indica se o teste teve sucesso. Nos ataques, um 20 natural é crítico e um 1 natural é erro automático.

## Salas e progressão

O primeiro andar possui 10 salas. A classe `Andar` monta a sequência e `Sala` guarda seu número, tipo e inimigo, quando houver.

| Sala | Encontro |
|---|---|
| 1 a 3 | Goblin |
| 4 | Hobgoblin |
| 5 | Goblin Chefe |
| 6 e 7 | Bugbear |
| 8 | Evento de armadilhas |
| 9 | Hobgoblin |
| 10 | Arthur |

O `EventoArmadilhas` permite escolher caminhos e realizar testes de atributos. Uma falha pode causar dano, enquanto um sucesso pode conceder uma recompensa. `Bau` representa baús que podem conter outros baús, usando recursividade com um limite de profundidade.

A experiência recebida permite subir de nível e aumentar a vida máxima dos heróis. A pontuação é calculada a partir do dano e da cura registrados.

## Arquivos auxiliares

`Entrada` recebe e valida as escolhas do jogador na versão de terminal. `Ranking` salva as informações da partida em `ranking.csv`. `Som` cuida do áudio do terminal.

A exceção `PAInsuficienteException` é utilizada quando o custo de uma carta ultrapassa os PA disponíveis.

## Combate na interface gráfica

Na versão JavaFX, o `ControladorCombate` organiza os estados da partida e a `TelaCombate` apresenta as ações disponíveis. O jogador seleciona uma carta, escolhe um alvo e acompanha o resultado pelo histórico e pelas animações.

As músicas e os efeitos são reproduzidos pelo `GerenciadorAudio`. O áudio antigo do terminal é desativado ao iniciar a interface gráfica.
