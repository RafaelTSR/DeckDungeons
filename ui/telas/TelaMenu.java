package ui.telas;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import ui.util.CarregadorImagem;

public class TelaMenu {

    private final Stage janela;

    public TelaMenu(Stage janela) {
        this.janela = janela;
    }

    public Scene criarCena() {

        // =====================================
        // COMPONENTES DO MENU
        // =====================================

        Label titulo = new Label("Deck Dungeons");

        Label subtitulo = new Label(
            "Roguelike de Cartas e Dados"
        );

        Button botaoJogar = new Button("Jogar");
        Button comoJogar = new Button("Como jogar");
        Button sair = new Button("Sair");

        // =====================================
        // EVENTOS DOS BOTÕES
        // =====================================

        botaoJogar.setOnAction(evento -> {
            janela.setScene(new TelaSelecao(janela).criarCena());
        });

        comoJogar.setOnAction(evento -> {
            TelaComoJogar tela = new TelaComoJogar(janela);
            janela.setScene(tela.criarCena());
        });

        sair.setOnAction(evento -> {
            janela.close();
        });

        // =====================================
        // ORGANIZAÇÃO DOS BOTÕES
        // =====================================

        VBox botoes = new VBox(15);

        botoes.setAlignment(Pos.CENTER);

        botoes.getChildren().addAll(
            botaoJogar,
            comoJogar,
            sair
        );

        // Define a mesma largura para os botões.
        botaoJogar.setPrefWidth(220);
        comoJogar.setPrefWidth(220);
        sair.setPrefWidth(220);

        // =====================================
        // LAYOUT DO MENU
        // =====================================

        VBox layout = new VBox(25);

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        layout.getChildren().addAll(
            titulo,
            subtitulo,
            botoes
        );

        // =====================================
        // CLASSES CSS
        // =====================================

        layout.getStyleClass().add("camada-menu");

        titulo.getStyleClass().add("titulo-menu");
        subtitulo.getStyleClass().add("subtitulo-menu");

        botaoJogar.getStyleClass().add("botao-menu");
        comoJogar.getStyleClass().add("botao-menu");
        sair.getStyleClass().add("botao-menu");

        // =====================================
        // IMAGEM DE FUNDO
        // =====================================

        ImageView fundo = CarregadorImagem.criarView(
            "/assets/cenarios/masmorra.png",
            1280,
            720
        );

        fundo.setPreserveRatio(false);

        // Impede que a imagem interfira nos cliques
        // ou determine o tamanho preferencial do layout.
        fundo.setMouseTransparent(true);
        fundo.setManaged(false);

        // =====================================
        // CAMADAS DA INTERFACE
        // =====================================

        StackPane raiz = new StackPane();

        // A imagem fica atrás dos componentes.
        raiz.getChildren().addAll(fundo, layout);

        // A imagem acompanha o tamanho da janela.
        fundo.fitWidthProperty().bind(
            raiz.widthProperty()
        );

        fundo.fitHeightProperty().bind(
            raiz.heightProperty()
        );

        // =====================================
        // CRIAÇÃO DA SCENE
        // =====================================

        Scene cena = new Scene(raiz, 1280, 720);

        cena.getStylesheets().add(
            getClass()
                .getResource("/ui/estilos/menu.css")
                .toExternalForm()
        );

        return cena;
    }
}