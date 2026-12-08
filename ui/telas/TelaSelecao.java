
package ui.telas;

import core.atores.Heroi;
import core.atores.aventureiros.*;
import java.util.*;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import ui.componentes.AtorView;
import ui.util.GerenciadorAudio;

/** Cria os heróis reais e permite escolher exatamente dois. */
public class TelaSelecao {

    private final Stage janela;

    public TelaSelecao(Stage janela) {
        this.janela = janela;
    }

    public Scene criarCena() {
        List<Heroi> opcoes = List.of(new Guerreiro(), new Mago(), new Clerigo());
        Set<Heroi> escolhidos = new LinkedHashSet<>();

        HBox linha = new HBox(20);
        linha.setAlignment(Pos.CENTER);

        Button iniciar = new Button("Entrar na torre");
        iniciar.setDisable(true);

        // Cria um painel para cada herói disponível.
        for (Heroi heroi : opcoes) {
            ToggleButton escolha = new ToggleButton("Selecionar");

            // Atualiza os heróis escolhidos quando o botão muda de estado.
            escolha.selectedProperty().addListener((obs, antes, agora) -> {
                if (agora && escolhidos.size() == 2) {
                    escolha.setSelected(false);
                    return;
                }

                if (agora) {
                    escolhidos.add(heroi);
                } else {
                    escolhidos.remove(heroi);
                }

                iniciar.setDisable(escolhidos.size() != 2);
            });

            // Reproduz o som quando o jogador aciona o botão.
            escolha.setOnAction(e -> {
                GerenciadorAudio.tocarEfeito("clique.wav");
            });

            Label quantidade = new Label("Deck: " + heroi.getDeck().getRestanteDeck() + " cartas");

            VBox painel = new VBox(12, new AtorView(heroi), quantidade, escolha);
            painel.setAlignment(Pos.CENTER);

            linha.getChildren().add(painel);
        }

        // Inicia o combate com os dois heróis escolhidos.
        iniciar.setOnAction(e -> {
            GerenciadorAudio.tocarEfeito("clique.wav");
            new TelaCombate(janela).iniciar(new ArrayList<>(escolhidos));
        });

        Button voltar = new Button("Voltar");

        voltar.setOnAction(e -> {
            GerenciadorAudio.tocarEfeito("clique.wav");
            janela.setScene(new TelaMenu(janela).criarCena());
        });

        Label titulo = new Label("Escolha dois aventureiros");
        titulo.getStyleClass().add("logo");

        VBox raiz = new VBox(24, titulo, linha, iniciar, voltar);
        raiz.setAlignment(Pos.CENTER);
        raiz.getStyleClass().add("menu");

        Scene cena = new Scene(raiz, 1280, 720);
        cena.getStylesheets().add(getClass().getResource("/ui/estilos/combate.css").toExternalForm());

        return cena;
    }
}
