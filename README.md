# ProjetoGame / Deck Dungeons — versão mesclada

Roguelike de cartas e dados em Java, para dois jogadores no console. Esta versão une o núcleo atual do GitHub (`ProjetoGame.zip`) ao combate e demais sistemas de `DeckDungeonsVini.zip`.

## Executar

Requer JDK 17 ou superior. Compilado e testado com JDK 21, usando `--release 17`. Não precisa de bibliotecas externas. Abra a pasta que contém `core/` e `jogo/` no VS Code e execute `core/Main.java`, ou use um dos comandos abaixo.

Windows PowerShell:

```powershell
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem core,jogo,testes -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out core.Main
```

Linux/macOS:

```bash
javac --release 17 -encoding UTF-8 -d out $(find core jogo testes -name '*.java')
java -cp out core.Main
```

Scripts: `run.bat` (Windows), `bash run.sh` (Linux/macOS). Aceitam os argumentos do Main. Ex.: `bash run.sh 8` inicia na sala 8; `bash run.sh --auto` testa uma partida automática com Guerreiro e Clérigo. `java -cp out testes.TesteMescla` executa as verificações com semente fixa.

## Regras nesta versão

- Dois personagens distintos; três opções. Cada herói tem 30 cartas permanentes e mão de até 5. Completa a mão no início do turno.
- 5 PA iniciais, +5 nos turnos seguintes, teto 10. Carta jogada vai ao cemitério, inclusive arma. Compra de cartas, descanso e Relembrar são exceções explícitas à circulação normal.
- Ataques: d20 + modificador da carta contra CA. 20 natural acerta e dobra dados, 1 natural erra. Salvaguarda: d20 + modificador do alvo contra CD 8 + modificador de quem usa; dano pela metade quando resiste nas duas cartas existentes de área. Sem proficiência numérica nesta versão. Salvaguardas favorecidas de Vini dão vantagem.
- Iniciativa por valor de Destreza, desempate por d20, fixa por batalha.
- Buffs comuns avançam no fim do turno de quem os recebeu, sem descontar no próprio turno de aplicação ou renovação. Dano contínuo age e desconta no início. Mesma carta/tipo renova duração sem acumular. Condições com usos podem expirar antes. O console mostra os contadores. Buffs não atravessam batalhas.
- Sala 5: descanso; sala 8: evento; sala 10: boss. Um andar implementado. Ataque de reserva provisório quando mão e deck estão vazios.

Veja [MESCLA.md](MESCLA.md) para conflitos, escolhas de integração e limitações; [ARQUITETURA.md](ARQUITETURA.md) para a estrutura atual. O GDD original foi preservado como referência histórica, não atualizado silenciosamente. Os READMEs originais estão em `docs/`.

## Autores

- Rafael (RafaelITSR)
- Vinicius Xavier (Vinix7341)
