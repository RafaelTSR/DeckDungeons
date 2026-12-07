package ui.telas;

import core.atores.Heroi;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.List;

/** Painel final de vitória/derrota, mantendo o histórico da batalha visível. */
public final class TelaResultado extends VBox {
    public TelaResultado(boolean venceu, List<Heroi> equipe, Runnable voltar) {
        super(8);
        setAlignment(Pos.CENTER);
        Label titulo = new Label(venceu ? "VITÓRIA — ANDAR CONCLUÍDO" : "DERROTA");
        titulo.getStyleClass().add("heading");
        getChildren().add(titulo);
        for (Heroi h : equipe) {
            getChildren().add(new Label(h.getNome() + " | XP " + h.getXp() + " | Pontos " + h.getPontos()));
        }
        Button menu = new Button("Voltar ao menu");
        menu.setOnAction(e -> voltar.run());
        getChildren().add(menu);
    }
}
