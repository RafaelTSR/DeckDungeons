
package ui.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/** Responsável pelas músicas e efeitos sonoros da interface. */
public final class GerenciadorAudio {

    private static final String PASTA_MUSICAS = "/assets/sons/";
    private static final String PASTA_EFEITOS = "/assets/efeitos/";

    private static MediaPlayer musica;
    private static String musicaAtual;

    private static final Map<String, AudioClip> efeitos = new HashMap<>();

    private static double volumeMusica = 0.30;
    private static double volumeEfeitos = 0.60;

    private GerenciadorAudio() {
    }

    /** Reproduz uma música continuamente. */
    public static void tocarMusica(String nome) {
        String caminho = PASTA_MUSICAS + nome;

        // Evita reiniciar a música atual.
        if (musica != null && caminho.equals(musicaAtual)) {
            return;
        }

        URL recurso = GerenciadorAudio.class.getResource(caminho);

        if (recurso == null) {
            System.err.println("Música não encontrada: " + caminho);
            return;
        }

        try {
            Media media = new Media(recurso.toExternalForm());
            MediaPlayer novoPlayer = new MediaPlayer(media);

            novoPlayer.setVolume(volumeMusica);
            novoPlayer.setCycleCount(MediaPlayer.INDEFINITE);

            novoPlayer.setOnError(() -> {
                System.err.println("Erro na música: " + novoPlayer.getError());
            });

            pararMusica();

            musica = novoPlayer;
            musicaAtual = caminho;

            musica.play();

        } catch (RuntimeException e) {
            System.err.println("Erro ao reproduzir música: " + e.getMessage());
        }
    }

    /** Interrompe a música e libera seus recursos. */
    public static void pararMusica() {
        if (musica != null) {
            musica.stop();
            musica.dispose();

            musica = null;
            musicaAtual = null;
        }
    }

    /** Reproduz um efeito sonoro curto. */
    public static void tocarEfeito(String nome) {
        String caminho = PASTA_EFEITOS + nome;

        try {
            AudioClip efeito = efeitos.get(caminho);

            // Carrega o efeito apenas na primeira utilização.
            if (efeito == null) {
                URL recurso = GerenciadorAudio.class.getResource(caminho);

                if (recurso == null) {
                    System.err.println("Efeito não encontrado: " + caminho);
                    return;
                }

                efeito = new AudioClip(recurso.toExternalForm());
                efeitos.put(caminho, efeito);
            }

            efeito.play(volumeEfeitos);

        } catch (RuntimeException e) {
            System.err.println("Erro ao reproduzir efeito: " + e.getMessage());
        }
    }

    /** Altera o volume da música. */
    public static void setVolumeMusica(double volume) {
        volumeMusica = Math.max(0, Math.min(1, volume));

        if (musica != null) {
            musica.setVolume(volumeMusica);
        }
    }

    /** Altera o volume dos efeitos sonoros. */
    public static void setVolumeEfeitos(double volume) {
        volumeEfeitos = Math.max(0, Math.min(1, volume));
    }

    /** Encerra todos os áudios ao fechar o jogo. */
    public static void encerrar() {
        pararMusica();

        for (AudioClip efeito : efeitos.values()) {
            efeito.stop();
        }

        efeitos.clear();
    }
}
