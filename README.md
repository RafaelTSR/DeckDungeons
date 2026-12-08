# Deck Dungeons

Deck Dungeons é um jogo de cartas e dados desenvolvido em Java. O jogo mistura a ideia de montar uma equipe e usar cartas em combate, como em Slay the Spire, com os atributos e as rolagens de dados de Dungeons & Dragons.

O objetivo é escolher dois aventureiros e sobreviver às salas da torre até chegar ao chefe. Cada personagem tem suas próprias cartas, atributos e habilidades.

## Como jogar no Windows

Para executar a versão com interface gráfica, é necessário ter o JDK 25 instalado e o JavaFX SDK compatível com o Windows. Se o SDK já estiver no repositório, não é necessário baixá-lo novamente.

1. Baixe ou clone o repositório.
2. Confira se a pasta `javafx-sdk` está na raiz do projeto e contém a pasta `lib`.
3. Caso o SDK não esteja incluído, baixe a versão compatível em https://gluonhq.com/products/javafx/ e extraia nessa pasta.
4. Execute o arquivo `run-fx.bat`.

O script compila o código e abre o jogo. Não é necessário instalar o VS Code para jogar. Para conferir a instalação do Java, use `java -version` e `javac -version` no terminal.

Também existe a versão de terminal, que pode ser executada pelo `run.bat` no Windows ou pelo `bash run.sh` no Linux/macOS, quando esses scripts estiverem disponíveis.

## Regras básicas

- Escolha dois personagens entre Guerreiro, Mago e Clérigo.
- Cada herói possui um deck de 30 cartas e uma mão de até 7 cartas.
- Os heróis começam com 5 pontos de ação (PA), recebem mais 5 nos turnos seguintes e podem guardar até 10.
- As cartas usadas vão para o cemitério e não voltam automaticamente ao deck.
- Para acertar um ataque, é feita uma rolagem de D20 somada ao modificador do atributo da carta, comparada com a classe de armadura (CA) do alvo.
- Um 20 natural é um acerto crítico e um 1 natural é um erro automático nos testes de ataque.
- Existem cartas de dano, cura, proteção e outros efeitos temporários.
- A ordem dos turnos depende da Destreza, com uma rolagem de D20 em caso de empate.
- O primeiro andar tem 10 salas, incluindo combates, um evento de armadilhas e o chefe final.

## Interface e áudio

A versão gráfica utiliza JavaFX. É possível escolher os personagens, consultar as cartas, selecionar alvos e acompanhar o histórico do combate pela janela do jogo.

As músicas ficam em `assets/sons` e os efeitos sonoros em `assets/efeitos`. O `GerenciadorAudio` é responsável por reproduzir esses arquivos.

## Documentação

- [Arquitetura](ARQUITETURA.md): organização dos pacotes e classes.
- [Atores](GUIA_ATORES.md): personagens, inimigos e atributos.
- [Cartas](GUIA_CARTAS.md): funcionamento do deck, mão e cemitério.
- [Efeitos e buffs](GUIA_EFEITOS_E_BUFFS.md): dano, cura e efeitos temporários.
- [Combate e progressão](GUIA_COMBATE_E_PROGRESSAO.md): turnos, dados e salas.

## Autores

- Rafael (RafaelITSR)
- Vinicius Xavier (Vinix7341)
