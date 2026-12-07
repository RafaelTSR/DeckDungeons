package ui.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.net.URL;

public final class CarregadorImagem {

    // Impede a criação de objetos desta classe utilitária.
    private CarregadorImagem() {
    }

    /**
     * Carrega uma imagem a partir dos arquivos do projeto.
     *
     * @param caminho caminho da imagem no classpath
     * @return imagem carregada
     */
    public static Image carregar(String caminho) {

        URL recurso = CarregadorImagem.class.getResource(caminho);

        // Verifica se a imagem existe.
        if (recurso == null) {
            throw new IllegalArgumentException(
                "Imagem não encontrada: " + caminho
            );
        }

        return new Image(recurso.toExternalForm());
    }

    /**
     * Cria um componente gráfico para exibir uma imagem.
     *
     * @param caminho caminho da imagem
     * @param largura largura de exibição
     * @param altura altura de exibição
     * @return componente gráfico configurado
     */
    public static ImageView criarView(
            String caminho,
            double largura,
            double altura) {

        ImageView view = new ImageView(carregar(caminho));

        view.setFitWidth(largura);
        view.setFitHeight(altura);
        view.setPreserveRatio(true);

        // Mantém a aparência da pixel art.
        view.setSmooth(false);

        return view;
    }
}