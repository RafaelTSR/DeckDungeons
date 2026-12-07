package ui.componentes;

import core.carta.Carta;
import core.carta.DescricaoCarta;
import core.atores.Heroi;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Botão compacto; os detalhes são mostrados em outra camada, sem aumentar a mão. */
public final class CartaView extends Button {
    private final Carta carta;
    public CartaView(Carta carta) {
        this.carta = carta;
        Label custo = new Label(carta.getCustoPA() + " PA");
        custo.getStyleClass().add("card-cost");
        Label nome = new Label(carta.getNome());
        nome.setWrapText(true);
        nome.setMaxWidth(100);
        nome.getStyleClass().add("card-title");
        Label tipo = new Label(carta.getTipoCarta().toString());
        VBox conteudo = new VBox(5, custo, nome, tipo);
        conteudo.setAlignment(Pos.CENTER);
        setGraphic(conteudo);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        setMinSize(120, 112);
        setPrefSize(120, 112);
        setMaxSize(120, 112);
        getStyleClass().add("card-button");
        getStyleClass().add("carta-" + carta.getTipoCarta().name().toLowerCase(java.util.Locale.ROOT));
        setAccessibleText(carta.getNome() + " " + carta.getCustoPA() + " PA");
    }
    public Carta getCarta() { return carta; }
    public String detalhes(Heroi usuario) {
        return carta.getNome() + " — " + carta.getCustoPA() + " PA\n"
                + (carta.getDescricao() == null ? "" : carta.getDescricao()) + "\n"
                + DescricaoCarta.descrever(carta, usuario).replace(" | ", "\n");
    }
}
