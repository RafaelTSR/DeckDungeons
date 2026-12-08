
package ui;

import javafx.application.Application;
import javafx.stage.Stage;

import core.combate.ResolvedorAcao;
import ui.telas.TelaMenu;
import ui.util.GerenciadorAudio;

/* Refeita com IA */
public class MainFX extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage janela) {

        // Configura a janela principal.
        janela.setTitle("Deck Dungeons");

        janela.setMinWidth(1100);
        janela.setMinHeight(700);

        // Desativa o áudio bloqueante da versão de terminal.
        core.util.Som.setAtivo(false);

        // ADICIONADO COM IA:
        // Recebe os resultados de ataque e reproduz o som de erro.
        ResolvedorAcao.setOuvinteRolagem(resultado -> {
            if (!resultado.isSucesso()) {
                GerenciadorAudio.tocarEfeito("erro.wav");
            }
        });

        // Cria e exibe o menu principal.
        TelaMenu menu = new TelaMenu(janela);
        janela.setScene(menu.criarCena());

        janela.show();
    }

    // ADICIONADO COM IA:
    // Remove o ouvinte e libera os recursos sonoros.
    @Override
    public void stop() {
        ResolvedorAcao.setOuvinteRolagem(null);
        GerenciadorAudio.encerrar();
    }
}
