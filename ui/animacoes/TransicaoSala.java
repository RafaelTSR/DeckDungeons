package ui.animacoes;

import javafx.animation.*;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** Escurece a cena, executa a troca da sala e depois clareia a tela. */
public final class TransicaoSala {
    private TransicaoSala() { }

    public static void executar(StackPane raiz, int numero, Runnable carregar, Runnable concluir) {
        StackPane cortina = new StackPane();
        cortina.setStyle("-fx-background-color: black;");
        cortina.setPickOnBounds(true);
        Label titulo = new Label("SALA " + numero);
        titulo.getStyleClass().add("room-title");
        titulo.setOpacity(0);
        cortina.getChildren().add(titulo);
        cortina.setOpacity(0);
        raiz.getChildren().add(cortina);

        FadeTransition escurecer = new FadeTransition(Duration.millis(400), cortina);
        escurecer.setToValue(1);
        // setOnFinished é um evento: só roda quando a animação termina.
        escurecer.setOnFinished(e -> {
            carregar.run();
            FadeTransition aparecer = new FadeTransition(Duration.millis(250), titulo);
            aparecer.setToValue(1);
            PauseTransition pausa = new PauseTransition(Duration.millis(650));
            FadeTransition clarear = new FadeTransition(Duration.millis(600), cortina);
            clarear.setToValue(0);
            SequentialTransition sequencia = new SequentialTransition(aparecer, pausa, clarear);
            sequencia.setOnFinished(fim -> {
                raiz.getChildren().remove(cortina);
                concluir.run();
            });
            sequencia.play();
        });
        escurecer.play();
    }
}
