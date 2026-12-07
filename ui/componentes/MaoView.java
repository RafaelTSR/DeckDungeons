package ui.componentes;

import core.atores.Heroi;
import core.carta.Carta;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import java.util.ArrayList;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Predicate;

/** Mão gráfica. Não compra, remove nem executa cartas do núcleo. */
public final class MaoView extends HBox {
    private final List<CartaView> vistas = new ArrayList<>();
    private final Map<CartaView, ScaleTransition> animacoes = new IdentityHashMap<>();

    /** Os callbacks (Consumer) são ações fornecidas pela tela que usa este componente. */
    public MaoView(List<Carta> cartas, Heroi usuario, int selecionada,
                   Predicate<Carta> podeJogar, IntConsumer selecionar,
                   Consumer<String> mostrarDetalhes, Runnable ocultarDetalhes) {
        super(8);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(14));
        for (int i = 0; i < cartas.size(); i++) {
            final int indice = i;
            Carta carta = cartas.get(i);
            CartaView vista = new CartaView(carta);
            vistas.add(vista);
            boolean jogavel = podeJogar.test(carta);
            if (!jogavel) vista.setOpacity(.55);
            if (i == selecionada) vista.getStyleClass().add("selected-card");

            // Slot: espaço fixo da carta. Não é afetado pela escala da vista.
            StackPane slot = new StackPane(vista);
            slot.setMinSize(120, 112);
            slot.setPrefSize(120, 112);
            slot.setMaxSize(120, 112);
            slot.setPickOnBounds(true);
            // O mouse interage com o slot estável, não com o filho que muda de escala.
            vista.setMouseTransparent(true);
            slot.setOnMouseEntered(e -> {
                destacar(vista);
                mostrarDetalhes.accept(vista.detalhes(usuario));
            });
            slot.setOnMouseExited(e -> {
                destacar(null);
                ocultarDetalhes.run();
            });
            vista.setOnAction(e -> { if (jogavel) selecionar.accept(indice); });
            slot.setOnMouseClicked(e -> { if (jogavel) vista.fire(); });
            // A navegação por teclado também pode revelar os detalhes.
            vista.focusedProperty().addListener((obs, antes, agora) -> {
                if (agora) mostrarDetalhes.accept(vista.detalhes(usuario));
                else ocultarDetalhes.run();
            });
            getChildren().add(slot);
        }
    }

    // A escala modifica o desenho; a largura e altura do HBox continuam iguais.
    private void destacar(CartaView alvo) {
        for (CartaView vista : vistas) {
            double escala = alvo == null ? 1.0 : vista == alvo ? 1.25 : .80;
            // Cancela a animação anterior para o mouse rápido não acumular transições.
            ScaleTransition anterior = animacoes.get(vista);
            if (anterior != null) anterior.stop();
            ScaleTransition transicao = new ScaleTransition(Duration.millis(120), vista);
            transicao.setToX(escala);
            transicao.setToY(escala);
            animacoes.put(vista, transicao);
            transicao.play();
        }
    }
}
