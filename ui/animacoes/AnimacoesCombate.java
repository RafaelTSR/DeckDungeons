package ui.animacoes;

import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.util.Duration;

/** Efeitos visuais sem recalcular dano ou esperar com Thread.sleep. */
public final class AnimacoesCombate {
    private AnimacoesCombate() { }

    public static void movimento(Node ator, boolean heroi) {
        TranslateTransition movimento = new TranslateTransition(Duration.millis(100), ator);
        movimento.setByX(heroi ? 12 : -12);
        movimento.setAutoReverse(true);
        movimento.setCycleCount(2);
        movimento.play();
    }

    public static void destacar(Node ator, boolean dano) {
        String anterior = ator.getStyle();
        ator.setStyle("-fx-background-color: " + (dano ? "#673235" : "#28583d") + ";");
        PauseTransition pausa = new PauseTransition(Duration.millis(330));
        pausa.setOnFinished(e -> ator.setStyle(anterior));
        pausa.play();
    }
}
