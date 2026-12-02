# Relatório de integração

## Fontes e método

- Base prioritária: `ProjetoGame.zip` (27 arquivos `.java`, além de um `main.Java` de rascunho inválido). Preservadas correções anteriores, campos privados do Ator, listas protegidas, Builder sem bonusCarta, definições do catálogo, atributos/PV e limite de mão.
- Complemento: `DeckDungeonsVini.zip` (47 arquivos `.java`, além de JDK Windows empacotado e ranking). Integrados sistemas de combate, dois jogadores, iniciativa, PA, cemitério, XP, inimigos, eventos, baú recursivo, andar, ranking e som.
- Não incluídos `.git`, JDK Windows de 217 MB, ranking pessoal e o `main.Java` inválido. O `core/Main.java` funcional de Vini substitui o rascunho. Nenhum repositório Git foi alterado.
- Comentários `MESCLA` ou `ALTERAÇÃO` identificam pontos principais. Documentos antigos preservados em `docs/`; GDD original mantido.

## Conflitos e escolhas (revisar em dupla)

| Tema | Base atual | Vini | Mescla |
|---|---|---|---|
| Heróis | Heroi; Guerreiro trabalhado | Jogador completo | Heroi contém recursos, Jogador herda (exigência do trabalho), 3 personagens completos |
| Vida e CA | 16/10/12, CA 10+mod DES | 13/7/9, CA Guerreiro 16, Clérigo 11+DES | Base atual; CA fixa de inimigos preservada |
| Armas duplicadas | Machado 1d10, Cajado FOR 1d6 contundente | Machado 1d12, Cajado INT 1d8 energia | Base atual; sem balanceamento novo |
| Cartas | 14 definições, 5 categorias | 31 definições, HABILIDADE adicional | 38 definições, IDs 1–14 preservados, novas 15–38; HABILIDADE vira TECNICA |
| Decks | Guerreiro com 7 cartas | 3 decks de 30 | Decks de Vini; trocas de uma cópia indicadas abaixo |
| Mão | Máximo 5 e completar | Sem limite, compra 1 | Base atual; compras extras respeitam limite |
| Destino de arma | GDD: não recicla | Retorna ao deck | Todas as cartas permanentes usadas vão ao cemitério |
| Proficiência | GDD: sem bônus | +2 no acerto/CD | Sem bônus; preservada vantagem de salvaguardas específicas de Vini |
| Iniciativa | GDD: DES e desempate d20 | d20 + bônus | DES e desempate d20; se empate também no d20, ordem de entrada |
| Buffs | Duração no início do turno do portador | Condição removida no início do turno da fonte | Um ciclo de vida; duração explícita por portador |
| Condições sem duração definida | — | Até próximo turno da fonte ou consumo | 2 inícios de turno do portador (provisório); consumíveis terminam também no uso |
| Concentração | 1 uso, sem limite de turnos | — | 1 uso ou 2 inícios do turno do portador (provisório, conforme pedido de duração) |
| Recompensa evento | Limite 30, mão 5 | Adiciona direto na mão sem limite | Poção temporária, aguarda espaço quando necessário, não aumenta deck permanente |
| Ataque reserva | Previsto no GDD | Armas recicladas, sem reserva | 1 PA, 1d4 + mod FOR, fora do deck, somente quando deck e mão vazios (provisório) |
| Recuperação | Semi boss: 1/5 PV e até 6 cartas; boss completa | Descanso e fim de andar | Mantido, cura mínima 1; XP/descanso/curas normais não revivem |

Decks: Guerreiro troca 1 Protetor por 1 Postura Defensiva e 1 Recuperar Fôlego por 1 Segundo Fôlego; Mago troca 1 Cajado por 1 Adaga e 1 Relembrar por 1 Concentração. Clérigo mantém quantidades de Vini. Cada deck tem 30 cartas permanentes. Guerreiro ainda não tem cartas da categoria MAGIA; completar essa variedade e testar as demais cartas da base é decisão futura. Não ajustei custos/dados das cartas exclusivas de Vini. Investida e Golpe Atordoante mantêm apenas o dano nesta versão.

## Buffs — exemplo de configuração

```java
.efeito(new EfeitoBuffCA(2, 2))
// +2 CA; expira no segundo início de turno do receptor
.efeito(new EfeitoDanoExtra(new Dados(1, 4), TipoDano.ENERGIA, 1, 2))
// 1 uso OU 2 inícios de turno, o que acontecer primeiro
.efeito(new EfeitoBuff(TipoCondicao.BENCAO, 0, false, false, 2))
// Condição da versão Vini, duração de 2 turnos
.efeito(new EfeitoDanoPorTurno(new Dados(1, 4), TipoDano.FOGO, 3))
// Aplica dano no início de 3 turnos do receptor
```

Todos os exemplos são receitas a usar em cartas com alvo/resolução definidos. Para buff de atributo genérico, `new EfeitoAplicarBuff(() -> new BuffAtributo(Atributo.FORCA, 2, 2))` cria nova instância a cada aplicação. Os exemplos não adicionam novas cartas ao catálogo.

## Validação executada

- Compilação de todos os fontes com `javac --release 17 -encoding UTF-8 -Xlint:all` no JDK 21.
- `testes.TesteMescla`: 45 verificações, incluindo execução das 38 definições e 12 combates automáticos com dois heróis. Testa buffs independentes, duração, morte por dano contínuo, gasto de PA, erros de alvo, crítico, cemitério, recompensas, restauração e limites.
- Testes automáticos de partida no console também executados. A IA aleatória não garante vitória; balanceamento do andar não foi validado.

## Limitações e pontos para confirmar

- Duração segue a regra original do núcleo, no início do turno do receptor. Uma condição de 1 turno pode expirar antes de um aliado agir, portanto escolhi 2 para condições antigas sem duração. Buffs limpos no fim de cada batalha.
- Grimório mantém a regra de bônus para a próxima magia ofensiva, consumido na tentativa (incluindo erro), conforme código de Vini. Concentração só é gasta em acerto de ataque direto; salvaguarda não conta como ataque.
- Condições de mesma carta/tipo renovam, buffs independentes de CA/atributo acumulam. Ainda não há regra geral de não acúmulo por fonte.
- Ainda existe um inimigo por combate. `EfeitoDanoArea` faz salvaguarda de um alvo, não dano real em múltiplos alvos. O resolvedor centraliza ataques e alvos, mas salvaguarda e ações inimigas mantêm parte da lógica nas classes herdadas de Vini.
- Para futuras cartas com efeitos mistos, efeitos de dano de um mesmo ataque compartilham acerto; efeitos secundários ocorrem após a sequência de ataques, se ao menos um acertar e o alvo continuar vivo. Refinar a ordem quando existirem cartas que dependam de efeitos anteriores ao dano.
- Recompensa temporária é escolha de integração para evitar que a regra de 30 cartas bloqueie o evento da sala 8. A mão pode receber a poção quando houver espaço; ela não volta ao deck depois de usada. Recompensas não usadas somem no fim do andar. Quantidades permanentes não mudam.
- Bônus de iniciativa fixo dos inimigos de Vini não participa da regra DES atual. O código mantém o getter para possível mudança posterior.
- A tabela de XP e ganho fixo de PV por nível vieram de Vini; XP é atribuído aos dois mesmo se um estiver caído, sem revivê-lo. Revisar a regra. Descanso por Oração Divina/Relembrar mantém exceção de restauração explícita.
- `DeckVazioException` mantida por compatibilidade de fonte, mas `Deck.comprar()` segue contrato atual de retornar null. A exceção efetivamente usada no fluxo é PAInsuficienteException.
- Não há afinidades de dano, torre completa, GUI, testes de interação humana em todos os caminhos, nem avaliação do enunciado acadêmico original (somente README disponível). Console e som ainda dentro de algumas classes core.
