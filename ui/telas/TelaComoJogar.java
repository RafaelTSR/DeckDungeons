package ui.telas;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/* Feita com IA */
public class TelaComoJogar {

    private final Stage janela;

    public TelaComoJogar(Stage janela) {
        this.janela = janela;
    }

    public Scene criarCena() {

        Label titulo = new Label("Como jogar");

        titulo.getStyleClass().add("titulo-menu");

        // Informações sobre as regras.
        Label objetivo = new Label(
            "Objetivo: sobreviva aos desafios da torre."
        );

        Label equipe = new Label(
            "Escolha dois heróis para formar sua equipe."
        );

        Label cartas = new Label(
            "Cada herói possui seu próprio deck de 30 cartas "
            + "e pode ter até 7 cartas na mão."
        );

        Label ataque = new Label(
            "Ataques utilizam D20 + modificador contra "
            + "a Classe de Armadura do alvo."
        );

        Label recursos = new Label(
            "Utilize seus pontos de ação para jogar cartas. Receba 5 PA por turno, até 10. A mão é completada até 7 no início do turno. Cartas gastas não retornam automaticamente. Passe o mouse para ver detalhes e clique na carta e no alvo."
        );

        Label iniciativa = new Label(
            "A ordem dos turnos é determinada pela Destreza, "
            + "com D20 para desempates."
        );

        // Permite quebrar textos longos em várias linhas.
        recursos.setWrapText(true);
        objetivo.setWrapText(true);
        equipe.setWrapText(true);
        cartas.setWrapText(true);
        ataque.setWrapText(true);
        iniciativa.setWrapText(true);

        // Organiza as regras verticalmente.
        VBox regras = new VBox(20);

        regras.setPadding(new Insets(30));
        regras.getStyleClass().add("regras");

        regras.getChildren().addAll(
            objetivo,
            new Separator(),
            equipe,
            cartas,
            recursos,
            new Separator(),
            ataque,
            iniciativa
        );

        // Cria uma área de rolagem para as regras.
        ScrollPane rolagem = new ScrollPane(regras);

        rolagem.setFitToWidth(true);

        // Cria o botão para retornar ao menu.
        Button voltar = new Button("Voltar");

        voltar.getStyleClass().add("botao-menu");

        voltar.setOnAction(evento -> {
            TelaMenu menu = new TelaMenu(janela);
            janela.setScene(menu.criarCena());
        });

        // Organiza o cabeçalho.
        HBox cabecalho = new HBox(titulo);

        cabecalho.setAlignment(Pos.CENTER);
        cabecalho.setPadding(new Insets(20));

        // Organiza o rodapé.
        HBox rodape = new HBox(voltar);

        rodape.setAlignment(Pos.CENTER);
        rodape.setPadding(new Insets(20));

        // Define as regiões da tela.
        BorderPane layout = new BorderPane();

        layout.getStyleClass().add("fundo-menu");

        layout.setTop(cabecalho);
        layout.setCenter(rolagem);
        layout.setBottom(rodape);

        Scene cena = new Scene(layout, 1280, 720);

        cena.getStylesheets().add(
            getClass()
                .getResource("/ui/estilos/menu.css")
                .toExternalForm()
        );

        return cena;
    }
}