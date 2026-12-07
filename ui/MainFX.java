package ui;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.telas.TelaMenu;

/* Refeita com IA */
public class MainFX extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage janela) {

        // Configura a janela principal.
        janela.setTitle("Deck Dungeons");

        // Define as dimensões mínimas da janela.
        janela.setMinWidth(1100);
        janela.setMinHeight(700);
        // Áudio do terminal é bloqueante; não executar na thread gráfica.
        core.util.Som.setAtivo(false);

        // Cria o objeto responsável pelo menu.
        TelaMenu menu = new TelaMenu(janela);

        // Exibe a Scene construída pelo menu.
        janela.setScene(menu.criarCena());

        janela.show();
    }
}