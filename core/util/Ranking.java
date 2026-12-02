package core.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//Isso tudo foi a IA, vou depois montar o nosso em cima desse

// Guarda o histórico das partidas em um arquivo (ranking.csv) e mostra os melhores resultados.
public class Ranking {
    private static final Path ARQUIVO = Path.of("ranking.csv");

    // Acrescenta uma linha no arquivo: data;personagem;pontos;resultado;sala
    public static void registrar(String personagem, int pontos, boolean vitoria, int sala) {
        String nome = personagem.replace(';', ',');
        String linha = LocalDate.now() + ";" + nome + ";" + pontos + ";"
                + (vitoria ? "VITORIA" : "DERROTA") + ";" + sala;

        try (BufferedWriter escritor = Files.newBufferedWriter(ARQUIVO, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            escritor.write(linha);
            escritor.newLine();
        } catch (IOException e) {
            System.out.println("Não foi possível salvar o ranking: " + e.getMessage());
        }
    }

    // Mostra os melhores resultados, ordenados pelos maiores pontos.
    public static void mostrarTop(int quantidade) {
        System.out.println("\n--- Ranking (top " + quantidade + ") ---");

        List<String[]> registros = new ArrayList<>();
        try {
            if (Files.exists(ARQUIVO)) {
                for (String linha : Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8)) {
                    String[] partes = linha.split(";");
                    if (partes.length == 5 && ehNumero(partes[2])) {
                        registros.add(partes);   // linhas quebradas são ignoradas
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Não foi possível ler o ranking: " + e.getMessage());
            return;
        }

        if (registros.isEmpty()) {
            System.out.println("Ainda não há partidas registradas.");
            return;
        }

        registros.sort((a, b) -> Integer.compare(Integer.parseInt(b[2]), Integer.parseInt(a[2])));

        for (int i = 0; i < Math.min(quantidade, registros.size()); i++) {
            String[] r = registros.get(i);
            System.out.println((i + 1) + ". " + r[1] + " | " + r[2] + " pontos | "
                    + r[3] + " (sala " + r[4] + ") | " + r[0]);
        }
    }

    private static boolean ehNumero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
