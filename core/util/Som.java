package core.util;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

//Isso tudo foi a IA, vou depois montar o nosso em cima desse (De novo)

// Efeitos sonoros simples gerados na hora (Java Sound API), sem arquivos de áudio.
// Se o computador não tiver áudio, o jogo segue normalmente, só que sem som.
public class Som {
    private static boolean ativo = true;
    private static boolean disponivel = true;

    public static void setAtivo(boolean valor) {
        ativo = valor;
    }

    // Toca uma nota (onda senoidal) com a frequência e a duração indicadas.
    public static void tocar(int frequenciaHz, int duracaoMs) {
        if (!ativo || !disponivel) return;

        try {
            float taxa = 8000f;
            byte[] dados = new byte[(int) (taxa * duracaoMs / 1000)];
            for (int i = 0; i < dados.length; i++) {
                double angulo = 2.0 * Math.PI * i * frequenciaHz / taxa;
                dados[i] = (byte) (Math.sin(angulo) * 60);
            }

            AudioFormat formato = new AudioFormat(taxa, 8, 1, true, false);
            try (SourceDataLine linha = AudioSystem.getSourceDataLine(formato)) {
                linha.open(formato);
                linha.start();
                linha.write(dados, 0, dados.length);
                linha.drain();
            }
        } catch (Exception e) {
            disponivel = false;   // sem áudio: desliga o som para o resto do jogo
        }
    }

    public static void nivelNovo() {
        tocar(660, 120);
        tocar(880, 180);
    }

    public static void vitoria() {
        tocar(523, 150);
        tocar(659, 150);
        tocar(784, 350);
    }

    public static void derrota() {
        tocar(220, 400);
        tocar(165, 600);
    }
}
