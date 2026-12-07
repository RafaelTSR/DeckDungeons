package ui;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public class MainFX extends Application {

    // Inicia a aplicação JavaFX.
    public static void main(String[] args) {
        launch(args);
    }

    // Método chamado automaticamente pelo JavaFX.
    // O Stage recebido representa a janela principal.
    @Override
    public void start(Stage janela) {

        // Cria um texto para o título do jogo.
        Label titulo = new Label("Deck Dungeons");
        Label subtitulo = new Label("Roguelike de Cartas e Dados");

        // Cria um botão.
        Button botaoJogar = new Button("Jogar");
        Button comoJogar = new Button("Como jogar");
        Button sair = new Button("Sair");

        // Define o que acontece quando o botão é clicado.
        botaoJogar.setOnAction(evento -> {
            // setText altera o texto do objeto.
            //existe o getText q trás o texto atual
            titulo.setText("A aventura começou!"); 
        });

        sair.setOnAction(evento -> {
            janela.close();
        });

        // HBox organiza componentes horizontalmente.
        HBox menuPrincial = new HBox(20);
        menuPrincial.setAlignment(Pos.CENTER);
        menuPrincial.getChildren().addAll(
            botaoJogar, comoJogar, sair
        );
        
        // VBox organiza os componentes verticalmente, 
        VBox layout = new VBox(20);

        // Centraliza os componentes.
        layout.setAlignment(Pos.CENTER);

        // Adiciona o título e o botão ao layout.
        layout.getChildren().addAll(
            titulo, subtitulo, menuPrincial
        );

        //CSS
        layout.getStyleClass().add("fundo-menu");

        titulo.getStyleClass().add("titulo-menu");

        subtitulo.getStyleClass().add("subtitulo-menu");

        botaoJogar.getStyleClass().add("botao-menu");
        comoJogar.getStyleClass().add("botao-menu");
        sair.getStyleClass().add("botao-menu");

        // Cria uma cena de 1280 x 720.
        Scene cena = new Scene(layout, 1280, 720);

        // Carrega o arquivo CSS.
        cena.getStylesheets().add(
            getClass()
                .getResource("/ui/estilos/menu.css")
                .toExternalForm()
        );


        // Configura a janela.
        janela.setTitle("Deck Dungeons");
        janela.setScene(cena);

        // Torna a janela visível.
        janela.show();
    }
}