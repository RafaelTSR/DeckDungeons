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

    public TelaCombate(Stage janela) { this.janela = janela; }

    /** Configura uma nova partida na janela existente. */
    public void iniciar(List<Heroi> equipe) {
        sessao = new ControladorCombate(equipe);
        tela.setPadding(new Insets(14));
        log.setEditable(false);
        log.setWrapText(true);
        log.setMinHeight(76);
        log.setPrefHeight(90);
        log.setMaxHeight(105);

        // A camada de detalhes não participa do cálculo de tamanho do StackPane.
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

    // Utilitários para não repetir a configuração de cada Label ou Button.
    private Label label(String texto, String classe) {
        Label l = new Label(texto);
        l.getStyleClass().add(classe);
        l.setWrapText(true);
        return l;
    }

    private Button botao(String texto, Runnable acao) {
        Button b = new Button(texto);
        b.setOnAction(e -> acao.run());
        return b;
    }

    private VBox coluna(double gap, Node... nodes) {
        VBox v = new VBox(gap, nodes);
        v.setAlignment(Pos.CENTER);
        return v;
    }

    private void menu() {
        if (ocupado) return;
        if (espera != null) espera.stop();
        janela.setScene(new TelaMenu(janela).criarCena());
    }

    // Adaptação temporária: o núcleo ainda escreve no console. Capturamos somente
    // durante uma ação síncrona e restauramos System.out no finally.
    private void executar(Runnable acao) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream anterior = System.out;
        try (PrintStream captura = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(captura);
            acao.run();
        } finally {
            System.setOut(anterior);
            String texto = buffer.toString(StandardCharsets.UTF_8);
            if (!texto.isBlank()) log.appendText(texto);
            if (log.getLength() > 24000) log.deleteText(0, log.getLength() - 20000);
            log.positionCaret(log.getLength());
        }
    }

    private void transicao(int numero) {
        ocupado = true;
        selecionada = null;
        detalhes.setVisible(false);
        TransicaoSala.executar(raiz, numero,
                () -> { executar(sessao::proximaSala); render(); },
                () -> { ocupado = false; render(); agendarInimigo(); });
    }

    private AtorView atorView(Ator ator) {
        AtorView view = new AtorView(ator);
        if (ator == sessao.atual()) view.getStyleClass().add("active-actor");
        if (selecionada != null && sessao.alvos(selecionada).contains(ator)) {
            view.getStyleClass().add("target");
            view.setOnMouseClicked(e -> jogar(ator));
        }
        vistas.put(ator, view);
        return view;
    }

    /** Reconstrói a representação visual. Os objetos do núcleo não são recriados. */
    private void render() {
        vistas.clear();
        detalhes.setVisible(false);
        tela.setTop(criarCabecalho());
        tela.setCenter(criarArena());
        tela.setBottom(criarControles());
    }

    private Node criarCabecalho() {
        Label titulo = label("ANDAR 1 / SALA " + sessao.sala().getNumero() + " DE "
                + sessao.totalSalas() + " • " + sessao.sala().getTipo(), "heading");
        Label mensagem = label(sessao.atual() != null ? "Vez de " + sessao.atual().getNome()
                + " | Rodada " + sessao.rodada() : "Sala encerrada", "subtitle");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(15, titulo, espaco, botao("Menu", this::menu));
        topo.setAlignment(Pos.CENTER_LEFT);
        return coluna(5, topo, mensagem);
    }

    private Node criarArena() {
        HBox arena = new HBox(20);
        arena.setAlignment(Pos.CENTER);
        arena.setFillHeight(false);
        arena.getStyleClass().add("arena");
        for (Heroi h : sessao.equipe()) arena.getChildren().add(atorView(h));
        Region meio = new Region();
        HBox.setHgrow(meio, Priority.ALWAYS);
        arena.getChildren().add(meio);
        if (sessao.sala().getInimigo() != null) arena.getChildren().add(atorView(sessao.sala().getInimigo()));
        else arena.getChildren().add(label("CORREDOR DAS ARMADILHAS", "heading"));
        VBox centro = coluna(8, arena, log);
        VBox.setVgrow(arena, Priority.ALWAYS);
        centro.setPadding(new Insets(8, 0, 8, 0));
        return centro;
    }

    private Node criarControles() {
        VBox inferior = coluna(6);
        switch (sessao.estado()) {
            case HEROI -> montarMao(inferior);
            case INIMIGO -> inferior.getChildren().add(label("O inimigo está preparando sua ação...", "heading"));
            case EVENTO -> montarEvento(inferior);
            case SALA_CONCLUIDA -> inferior.getChildren().addAll(
                    label("SALA CONCLUÍDA!", "heading"),
                    botao("Próxima sala", () -> {
                        if (!ocupado) transicao(sessao.sala().getNumero() + 1);
                    }));
            case VITORIA, DERROTA -> {
                boolean venceu = sessao.estado() == ControladorCombate.Estado.VITORIA;
                if (!rankingSalvo) {
                    rankingSalvo = true;
                    for (Heroi h : sessao.equipe()) {
                        Ranking.registrar(h.getNome(), h.getPontos(), venceu, sessao.sala().getNumero());
                    }
                }
                inferior.getChildren().add(new TelaResultado(venceu, sessao.equipe(), this::menu));
            }
        }
        return inferior;
    }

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
        // Passamos ações para o componente MaoView, sem lhe entregar a lógica da batalha.
        MaoView mao = new MaoView(cartas, h, selecionada == null ? -1 : indiceSelecionado,
                c -> !ocupado && c.getCustoPA() <= h.getPA() && !sessao.alvos(c).isEmpty(),
                indice -> {
                    if (ocupado) return;
                    if (selecionada != null && indice == indiceSelecionado) selecionada = null;
                    else { selecionada = cartas.get(indice); indiceSelecionado = indice; }
                    render();
                }, this::mostrarDetalhes, () -> detalhes.setVisible(false));
        inferior.getChildren().addAll(info,
                label(selecionada == null ? "Selecione uma carta para jogar."
                        : "Escolha um alvo destacado para " + selecionada.getNome(), "subtitle"), mao);
    }

    private void mostrarDetalhes(String texto) {
        if (ocupado) return;
        detalhes.setText(texto);
        detalhes.setVisible(true);
        // O Label não gerenciado é posicionado manualmente, acima da mão.
        double largura = Math.min(370, raiz.getWidth() - 30);
        detalhes.applyCss();
        double altura = detalhes.prefHeight(largura);
        detalhes.resize(largura, altura);
        detalhes.relocate((raiz.getWidth() - largura) / 2,
                Math.max(0, raiz.getHeight() - 175 - altura));
    }

    private void montarEvento(VBox inferior) {
        inferior.getChildren().add(label("Escolha um caminho para " + sessao.atual().getNome(), "heading"));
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

    private void verCartas(String nome, List<Carta> cartas, Heroi h) {
        if (ocupado) return;
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(janela);
        dialog.setTitle(nome);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        ListView<String> lista = new ListView<>();
        for (Carta c : cartas) {
            lista.getItems().add(c.getNome() + " | " + c.getCustoPA() + " PA | " + DescricaoCarta.descrever(c, h));
        }
        lista.setPrefSize(850, 420);
        dialog.getDialogPane().setContent(lista);
        dialog.showAndWait();
    }

    private void encerrarTurno() {
        if (ocupado) return;
        selecionada = null;
        executar(sessao::finalizarHeroi);
        render();
        agendarInimigo();
    }

    // Snapshot de PV só para descobrir quem sofreu dano ou cura na animação.
    private Map<Ator, Integer> vidas() {
        Map<Ator, Integer> mapa = new IdentityHashMap<>();
        for (Ator a : vistas.keySet()) mapa.put(a, a.getVida());
        return mapa;
    }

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

    private void animar(Ator usuario, Map<Ator, Integer> antes) {
        AtorView view = vistas.get(usuario);
        if (view != null) AnimacoesCombate.movimento(view, usuario instanceof Heroi);
        for (Map.Entry<Ator, Integer> item : antes.entrySet()) {
            Ator a = item.getKey();
            AtorView alvo = vistas.get(a);
            if (alvo != null && a.getVida() != item.getValue()) {
                AnimacoesCombate.destacar(alvo, a.getVida() < item.getValue());
            }
        }
    }

    // PauseTransition agenda a ação sem bloquear a interface gráfica.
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
