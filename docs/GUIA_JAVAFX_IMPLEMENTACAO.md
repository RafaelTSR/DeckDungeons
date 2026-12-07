# Deck Dungeons — instalação da interface e retomada dos estudos

**Ponto de retomada: Aula 4 — imagens, ImageView, sprites e binding.**
A introdução a CartaView e AtorView já foi apresentada, mas os componentes completos e as animações ainda devem ser estudados. A prioridade atual é a apresentação. Não é necessário fazer os exercícios antes de usar a interface.

## Instalação (sem Maven)

Este pacote contém só os arquivos novos ou alterados em relação ao ZIP Deck Dungeons enviado em 07/12/2026. Não contém `.git`, JavaFX SDK, classes compiladas nem cópias de todo o núcleo. Faça um commit/backup antes de copiar.

1. Renomeie `ui/util/Carregadorimagem.java` para `CarregadorImagem.java` (I maiúsculo). No Windows, se necessário use um nome intermediário, como `CarregadorTemp.java`, antes de renomear. Não deixe dois arquivos com a mesma classe pública.
2. Extraia este pacote em uma pasta temporária e copie as pastas `core`, `ui`, `assets`, `docs` e, se quiser os testes, `testes`, para a raiz do seu projeto, mesclando as pastas e substituindo apenas os arquivos presentes no pacote. Substitua também `run-fx.bat`. Não exclua as pastas existentes: elas contêm arquivos que não fazem parte do patch.
3. Preserve `javafx-sdk`, `.vscode`, `.git` e todas as imagens existentes. A imagem de fundo é `assets/cenarios/masmorra.png`. A única imagem adicionada é uma cópia do Clérigo em `assets/personagens/clerigo.png`.
4. Abra o PowerShell na raiz do projeto e execute `.\run-fx.bat`. O script compila e executa a interface. Use o JDK compatível com o SDK que já funcionava no seu Windows. Não precisa instalar Maven.
5. Primeiro teste menu, Como jogar, Voltar e Sair. Depois selecione dois heróis, inicie a partida, passe o mouse nas cartas, selecione uma carta e um alvo, encerre o turno e teste a passagem de sala.

## Ordem para copiar ou estudar os arquivos

| Ordem | Arquivos | O que fazem |
|---|---|---|
| 1 | `core/andar/EventoArmadilhas.java`, `core/combate/CatalogoReserva.java` | Expõem a escolha do evento e a carta de reserva para a interface; não alteram os valores das regras. |
| 2 | `assets/personagens/clerigo.png`, `ui/util/CarregadorImagem.java` | Recursos e carregamento de sprites. |
| 3 | `ui/controladores/ControladorCombate.java` | Estado da partida, turnos, alvos, cartas, salas e recompensas. |
| 4 | `ui/componentes/AtorView.java`, `CartaView.java`, `MaoView.java` | Componentes visuais reutilizáveis. |
| 5 | `ui/animacoes/AnimacoesCombate.java`, `TransicaoSala.java` | Movimentos, destaque e fade. |
| 6 | `ui/estilos/combate.css`, `menu.css` | Cores, bordas, tamanhos e cenário. |
| 7 | `ui/telas/TelaResultado.java`, `TelaCombate.java`, `TelaSelecao.java`, `TelaComoJogar.java`, `TelaMenu.java` | Telas e navegação. |
| 8 | `ui/MainFX.java`, `run-fx.bat` | Entrada da aplicação e compilação. |

Copie todos os arquivos necessários antes de compilar: telas e componentes referenciam uns aos outros. As classes vazias `BarraVida.java` e arquivos CSS vazios que já existiam não precisam ser preenchidos agora; a barra é criada diretamente em AtorView.

## Como o JavaFX se comunica com o núcleo

- `MainFX` configura o Stage. Cada tela usa o mesmo Stage e instala uma Scene.
- `TelaSelecao` cria Guerreiro, Mago e Clerigo reais. O `ToggleButton` mantém seleção, e `selectedProperty().addListener` reage às mudanças. Um `Set` impede duplicidade de objetos escolhidos.
- `ControladorCombate` não importa JavaFX. `proximaSala`, `jogar`, `finalizarHeroi` e `executarInimigo` executam passos curtos sem Scanner. `Estado` permite à tela decidir quais controles mostrar. `Combate`, `Heroi` e `ResolvedorAcao` continuam aplicando as regras existentes. A orquestração de XP/descanso é adaptada do fluxo de terminal; uma unificação futura pode evitar que mudanças de progressão precisem ser feitas em dois locais.
- `AtorView` herda VBox e guarda uma referência a Ator. `atualizar()` consulta os PV, CA, PA, buffs e XP, sem recalcular regras. `ProgressBar.setProgress(double)` recebe vida/vida máxima em ponto flutuante.
- `CartaView` herda Button e guarda uma referência a Carta. Mostra nome, custo e tipo. `detalhes(Heroi)` combina `getDescricao()` com `DescricaoCarta.descrever()`.
- `MaoView` herda HBox. Cada slot StackPane mede 120 x 112. O botão desenhado dentro dele muda de escala, mas o slot mantém o espaço. `setMouseTransparent(true)` no botão faz o mouse usar a área estável do slot; `fire()` dispara o evento do botão ao clicar. Ao destacar, a carta cresce para 125%, as demais ficam em 80%, e ao sair voltam a 100%.
- O texto detalhado é um Label separado na camada de cima: `setManaged(false)` exclui o elemento do cálculo de layout; `setMouseTransparent(true)` impede que ele roube eventos. `resize` define largura e altura e `relocate` posiciona o painel acima da mão. Assim não existe caixa de descrição expandindo a altura de todas as cartas.
- `Consumer<String>`, `IntConsumer`, `Predicate<Carta>` e `Runnable` são interfaces funcionais: recebem uma ação ou teste que a tela fornece. `accept(valor)`, `test(valor)` e `run()` executam essas ações. Isso permite reutilizar MaoView sem acoplá-la ao controlador.
- `ScaleTransition(Duration, Node)` anima a escala; `setToX/Y(double)` define a escala final. `stop()` cancela a animação em andamento e `play()` inicia a nova.
- `TranslateTransition(Duration, Node)` move o desenho do ator. `setByX(double)` define deslocamento relativo, `setAutoReverse(boolean)` inverte o movimento e `setCycleCount(int)` define repetições. `PauseTransition` aguarda sem bloquear a interface. `setOnFinished(EventHandler<ActionEvent>)` registra o que deve ocorrer ao terminar.
- `TransicaoSala` usa uma cortina preta em StackPane, `FadeTransition` e `SequentialTransition`. A sala é carregada quando a cortina fica opaca; o título aparece e a cortina desaparece.
- `TelaCombate.render()` reconstrói os componentes usando o estado atual. Não recria as cartas ou atores reais. O log reutiliza as mensagens do núcleo com captura síncrona e restauração de System.out. Essa adaptação é provisória; no futuro é melhor emitir eventos de combate estruturados.
- `TelaResultado` mostra vitória/derrota, XP e pontos na própria tela de combate, preservando o histórico.

## Validação e limitações

- Núcleo e controlador compilados no JDK 21, com `-Xlint:all`.
- 40 verificações do controlador aprovadas, incluindo mão 7, PA, buffs, evento e progressão de 10 salas. Os testes de progressão usam heróis artificiais e derrota forçada de inimigos; não medem balanceamento.
- O fluxo de terminal foi executado em uma partida automática que terminou normalmente com derrota na sala 7.
- O SDK enviado é JavaFX 27.0.1.1, com classes de versão 69 (Java 25) e bibliotecas nativas de Windows. O ambiente de revisão tem JDK 21/Linux. Para conferir tipos/assinaturas da interface, foram usadas cópias temporárias dos JARs apenas para verificação estática com o compilador; não se trata de uma compilação válida para execução do SDK original. Nenhuma biblioteca modificada é distribuída. A compilação real com seu JDK e a abertura da janela precisam ser verificadas no Windows.
- Não foram adicionadas ilustrações individuais de cartas (a pasta estava vazia); o estilo usa o cenário e os sprites existentes, cartas com cores por categoria. O áudio gráfico está desligado porque o áudio do núcleo é síncrono. Nenhum valor do catálogo, deck ou atributos foi alterado.
- A compra inicial permanece 5 como no núcleo enviado; no primeiro turno é completada até 7.
- A implementação do controlador preserva a progressão do primeiro andar; o limite de rodadas e demais regras do núcleo continuam os mesmos.

## Teste opcional do controlador (PowerShell)

```powershell
New-Item -ItemType Directory -Force out-fx | Out-Null
$arquivos = Get-ChildItem -Path core,jogo -Recurse -Filter *.java
javac -encoding UTF-8 -d out-fx $arquivos.FullName ui/controladores/ControladorCombate.java testes/TesteControladorGrafico.java
java -cp out-fx testes.TesteControladorGrafico
```

## Retomada da Aula 4

Quando houver tempo, estudar nesta ordem: carregamento de imagens e `getResource`, `ImageView`, `bind`, AtorView/ProgressBar, CartaView, MaoView, callbacks, ScaleTransition, FadeTransition, ControladorCombate e TelaCombate. Não é preciso recomeçar a Aula 1.
