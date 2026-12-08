
package ui.telas;

import core.atores.Ator;
import core.atores.Heroi;
import core.carta.Carta;
import core.carta.DescricaoCarta;
import core.excecoes.PAInsuficienteException;
import core.util.Ranking;

import ui.controladores.ControladorCombate;
import ui.componentes.*;
import ui.animacoes.*;
import ui.util.GerenciadorAudio;

import javafx.animation.PauseTransition;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Tela de combate: cria componentes, recebe eventos e consulta o controlador. */
public final class TelaCombate {

    private final Stage janela;
    private final StackPane raiz = new StackPane();
    private final BorderPane tela = new BorderPane();
    private final TextArea log = new TextArea();
    private final Label detalhes = new Label();
    private final Map<Ator, AtorView> vistas = new IdentityHashMap<>();

    private ControladorCombate sessao;
    private Carta selecionada;
    private int indiceSelecionado = -1;
    private boolean ocupado;
    private boolean rankingSalvo;
    private PauseTransition espera;

    public TelaCombate(Stage janela) {
        this.janela = janela;
    }

    /** Configura uma nova partida na janela existente. */
    public void iniciar(List<Heroi> equipe) {
        sessao = new ControladorCombate(equipe);

        tela.setPadding(new Insets(14));

        log.setEditable(false);
        log.setWrapText(true);
        log.setMinHeight(76);
        log.setPrefHeight(90);
        log.setMaxHeight(105);

        // Os detalhes não interferem no tamanho do StackPane.
        detalhes.setWrapText(true);
        detalhes.setManaged(false);
        detalhes.setMouseTransparent(true);
        detalhes.setVisible(false);
        detalhes.getStyleClass().add("detalhes-carta");

        raiz.getChildren().addAll(tela, detalhes);

        Scene cena = new Scene(raiz, 1280, 720);
        cena.getStylesheets().add(getClass().getResource("/ui/estilos/combate.css").toExternalForm());

        janela.setScene(cena);
        transicao(1);
    }

    // ==================================================
    // MÉTODOS AUXILIARES
    // ==================================================

    /** Cria um Label com uma classe CSS. */
    private Label label(String texto, String classe) {
        Label l = new Label(texto);
        l.getStyleClass().add(classe);
        l.setWrapText(true);
        return l;
    }

    /** Cria um botão com uma ação e um efeito sonoro. */
    private Button botao(String texto, Runnable acao) {
        Button b = new Button(texto);

        b.setOnAction(e -> {
            GerenciadorAudio.tocarEfeito("clique.wav");
            acao.run();
        });

        return b;
    }

    /** Cria um VBox com os componentes centralizados. */
    private VBox coluna(double gap, Node... nodes) {
        VBox v = new VBox(gap, nodes);
        v.setAlignment(Pos.CENTER);
        return v;
    }

    /** Retorna ao menu principal. */
    private void menu() {
        if (ocupado) return;

        if (espera != null) espera.stop();

        janela.setScene(new TelaMenu(janela).criarCena());
    }

    /** Captura as mensagens do console e as exibe no histórico. */
    private void executar(Runnable acao) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream anterior = System.out;

        try (PrintStream captura = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(captura);
            acao.run();

        } finally {
            System.setOut(anterior);
            String texto = buffer.toString(StandardCharsets.UTF_8);

            if (!texto.isBlank()) {
                log.appendText(texto);
            }

            if (log.getLength() > 24000) {
                log.deleteText(0, log.getLength() - 20000);
            }

            log.positionCaret(log.getLength());
        }
    }

    // ==================================================
    // TRANSIÇÃO ENTRE SALAS
    // ==================================================

    /** Realiza a transição visual e seleciona a música da sala. */
    private void transicao(int numero) {
        ocupado = true;
        selecionada = null;
        detalhes.setVisible(false);

        TransicaoSala.executar(raiz, numero, () -> {

            executar(sessao::proximaSala);

            // Seleciona a música de acordo com a sala.
            if (numero == 10) {
                GerenciadorAudio.tocarMusica("boss.mp3");
            } else {
                GerenciadorAudio.tocarMusica("combate.mp3");
            }

            render();

        }, () -> {
            ocupado = false;
            render();
            agendarInimigo();
        });
    }

    // ==================================================
    // CONSTRUÇÃO DA INTERFACE
    // ==================================================

    /** Cria a representação gráfica de um ator. */
    private AtorView atorView(Ator ator) {
        AtorView view = new AtorView(ator);

        // Destaca o personagem do turno atual.
        if (ator == sessao.atual()) {
            view.getStyleClass().add("active-actor");
        }

        // Destaca os alvos válidos da carta selecionada.
        if (selecionada != null && sessao.alvos(selecionada).contains(ator)) {
            view.getStyleClass().add("target");
            view.setOnMouseClicked(e -> jogar(ator));
        }

        vistas.put(ator, view);
        return view;
    }

    /** Reconstrói a interface sem recriar os objetos do núcleo. */
    private void render() {
        vistas.clear();
        detalhes.setVisible(false);

        tela.setTop(criarCabecalho());
        tela.setCenter(criarArena());
        tela.setBottom(criarControles());
    }

    /** Cria o cabeçalho com as informações da sala e do turno. */
    private Node criarCabecalho() {
        Label titulo = label("ANDAR 1 / SALA " + sessao.sala().getNumero() + " DE "
                + sessao.totalSalas() + " • " + sessao.sala().getTipo(), "heading");

        Label mensagem = label(sessao.atual() != null
                ? "Vez de " + sessao.atual().getNome() + " | Rodada " + sessao.rodada()
                : "Sala encerrada", "subtitle");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        HBox topo = new HBox(15, titulo, espaco, botao("Menu", this::menu));
        topo.setAlignment(Pos.CENTER_LEFT);

        return coluna(5, topo, mensagem);
    }

    /** Cria a arena com os personagens e o histórico de combate. */
    private Node criarArena() {
        HBox arena = new HBox(20);
        arena.setAlignment(Pos.CENTER);
        arena.setFillHeight(false);
        arena.getStyleClass().add("arena");

        // Adiciona os heróis.
        for (Heroi h : sessao.equipe()) {
            arena.getChildren().add(atorView(h));
        }

        // Cria um espaço entre os heróis e o inimigo.
        Region meio = new Region();
        HBox.setHgrow(meio, Priority.ALWAYS);
        arena.getChildren().add(meio);

        // Adiciona o inimigo ou apresenta a sala de armadilhas.
        if (sessao.sala().getInimigo() != null) {
            arena.getChildren().add(atorView(sessao.sala().getInimigo()));
        } else {
            arena.getChildren().add(label("CORREDOR DAS ARMADILHAS", "heading"));
        }

        VBox centro = coluna(8, arena, log);
        VBox.setVgrow(arena, Priority.ALWAYS);
        centro.setPadding(new Insets(8, 0, 8, 0));

        return centro;
    }

    /** Cria os controles de acordo com o estado da partida. */
    private Node criarControles() {
        VBox inferior = coluna(6);

        switch (sessao.estado()) {
            case HEROI -> montarMao(inferior);

            case INIMIGO -> inferior.getChildren().add(
                    label("O inimigo está preparando sua ação...", "heading"));

            case EVENTO -> montarEvento(inferior);

            case SALA_CONCLUIDA -> inferior.getChildren().addAll(
                    label("SALA CONCLUÍDA!", "heading"),
                    botao("Próxima sala", () -> {
                        if (!ocupado) {
                            transicao(sessao.sala().getNumero() + 1);
                        }
                    }));

            case VITORIA, DERROTA -> {
                boolean venceu = sessao.estado() == ControladorCombate.Estado.VITORIA;

                // Executa o resultado apenas uma vez.
                if (!rankingSalvo) {
                    rankingSalvo = true;

                    // Interrompe a música e reproduz o som do resultado.
                    GerenciadorAudio.pararMusica();

                    if (venceu) {
                        GerenciadorAudio.tocarEfeito("vitoria.wav");
                    } else {
                        GerenciadorAudio.tocarEfeito("derrota.wav");
                    }

                    // Registra a pontuação dos heróis.
                    for (Heroi h : sessao.equipe()) {
                        Ranking.registrar(h.getNome(), h.getPontos(), venceu, sessao.sala().getNumero());
                    }
                }

                inferior.getChildren().add(new TelaResultado(venceu, sessao.equipe(), this::menu));
            }
        }

        return inferior;
    }

    // ==================================================
    // MÃO E CARTAS
    // ==================================================

    /** Exibe a mão e os recursos do herói atual. */
    private void montarMao(VBox inferior) {
        Heroi h = (Heroi) sessao.atual();

        Label recursos = label("PA " + h.getPA() + " / " + Heroi.PA_MAXIMO
                + " • Deck " + h.getDeck().getRestanteDeck()
                + " • Cemitério " + h.getCemiterio().tamanho(), "heading");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        HBox info = new HBox(10, recursos, espaco,
                botao("Ver deck", () -> verCartas("Deck", h.getDeck().getCartas(), h)),
                botao("Ver cemitério", () -> verCartas("Cemitério", h.getCemiterio().getCartas(), h)),
                botao("Encerrar turno", this::encerrarTurno));

        info.setAlignment(Pos.CENTER_LEFT);

        List<Carta> cartas = sessao.cartas();

        // O componente recebe ações sem controlar a lógica do combate.
        MaoView mao = new MaoView(cartas, h, selecionada == null ? -1 : indiceSelecionado,
                c -> !ocupado && c.getCustoPA() <= h.getPA() && !sessao.alvos(c).isEmpty(),
                indice -> {
                    if (ocupado) return;

                    // Som ao selecionar ou desmarcar uma carta.
                    GerenciadorAudio.tocarEfeito("clique.wav");

                    if (selecionada != null && indice == indiceSelecionado) {
                        selecionada = null;
                    } else {
                        selecionada = cartas.get(indice);
                        indiceSelecionado = indice;
                    }

                    render();
                }, this::mostrarDetalhes, () -> detalhes.setVisible(false));

        inferior.getChildren().addAll(info,
                label(selecionada == null ? "Selecione uma carta para jogar."
                        : "Escolha um alvo destacado para " + selecionada.getNome(), "subtitle"), mao);
    }

    /** Exibe os detalhes da carta acima da mão. */
    private void mostrarDetalhes(String texto) {
        if (ocupado) return;

        detalhes.setText(texto);
        detalhes.setVisible(true);

        // Posiciona manualmente os detalhes acima das cartas.
        double largura = Math.min(370, raiz.getWidth() - 30);
        detalhes.applyCss();

        double altura = detalhes.prefHeight(largura);
        detalhes.resize(largura, altura);

        detalhes.relocate((raiz.getWidth() - largura) / 2,
                Math.max(0, raiz.getHeight() - 175 - altura));
    }

    /** Abre uma janela para consultar o deck ou o cemitério. */
    private void verCartas(String nome, List<Carta> cartas, Heroi h) {
        if (ocupado) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(janela);
        dialog.setTitle(nome);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        ListView<String> lista = new ListView<>();

        for (Carta c : cartas) {
            lista.getItems().add(c.getNome() + " | " + c.getCustoPA() + " PA | "
                    + DescricaoCarta.descrever(c, h));
        }

        lista.setPrefSize(850, 420);
        dialog.getDialogPane().setContent(lista);
        dialog.showAndWait();
    }

    // ==================================================
    // EVENTOS
    // ==================================================

    /** Apresenta as opções do evento de armadilhas. */
    private void montarEvento(VBox inferior) {
        inferior.getChildren().add(label("Escolha um caminho para "
                + sessao.atual().getNome(), "heading"));

        List<String> caminhos = sessao.caminhos();

        for (int i = 0; i < caminhos.size(); i++) {
            final int indice = i;

            inferior.getChildren().add(botao(caminhos.get(i), () -> {
                if (ocupado) return;

                executar(() -> sessao.escolherCaminho(indice));
                render();
            }));
        }
    }

    // ==================================================
    // AÇÕES DE COMBATE
    // ==================================================

    /** Finaliza o turno do herói atual. */
    private void encerrarTurno() {
        if (ocupado) return;

        selecionada = null;

        executar(sessao::finalizarHeroi);
        render();
        agendarInimigo();
    }

    /** Guarda a vida dos atores antes de uma ação. */
    private Map<Ator, Integer> vidas() {
        Map<Ator, Integer> mapa = new IdentityHashMap<>();

        for (Ator a : vistas.keySet()) {
            mapa.put(a, a.getVida());
        }

        return mapa;
    }

    /** Executa a carta selecionada contra o alvo escolhido. */
    private void jogar(Ator alvo) {
        if (ocupado || selecionada == null) return;

        Carta carta = selecionada;
        Ator usuario = sessao.atual();
        Map<Ator, Integer> antes = vidas();

        selecionada = null;

        executar(() -> {
            try {
                System.out.println(usuario.getNome() + " → " + carta.getNome() + " → " + alvo.getNome());
                sessao.jogar(carta, alvo);

            } catch (PAInsuficienteException e) {
                System.out.println(e.getMessage());
            }
        });

        render();
        animar(usuario, antes);
        agendarInimigo();
    }

    /** Executa as animações e os efeitos sonoros de dano e cura. */
    private void animar(Ator usuario, Map<Ator, Integer> antes) {
        AtorView view = vistas.get(usuario);

        if (view != null) {
            AnimacoesCombate.movimento(view, usuario instanceof Heroi);
        }

        boolean houveDano = false;
        boolean houveCura = false;

        // Compara a vida anterior com a vida atual dos atores.
        for (Map.Entry<Ator, Integer> item : antes.entrySet()) {
            Ator a = item.getKey();
            AtorView alvo = vistas.get(a);

            int vidaAnterior = item.getValue();
            int vidaAtual = a.getVida();

            if (vidaAtual < vidaAnterior) {
                houveDano = true;
            } else if (vidaAtual > vidaAnterior) {
                houveCura = true;
            }

            if (alvo != null && vidaAtual != vidaAnterior) {
                AnimacoesCombate.destacar(alvo, vidaAtual < vidaAnterior);
            }
        }

        // Reproduz cada efeito apenas uma vez por ação.
        if (houveDano) {
            GerenciadorAudio.tocarEfeito("ataque.wav");
        }

        if (houveCura) {
            GerenciadorAudio.tocarEfeito("cura.wav");
        }
    }

    /** Agenda a ação do inimigo sem bloquear a interface. */
    private void agendarInimigo() {
        if (ocupado || sessao.estado() != ControladorCombate.Estado.INIMIGO) return;

        ocupado = true;
        espera = new PauseTransition(Duration.millis(650));

        espera.setOnFinished(e -> {
            Ator inimigo = sessao.atual();
            Map<Ator, Integer> antes = vidas();

            executar(sessao::executarInimigo);

            ocupado = false;

            render();
            animar(inimigo, antes);
            agendarInimigo();
        });

        espera.play();
    }
}
