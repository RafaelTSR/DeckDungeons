package core.util;

import java.util.Scanner;

public class Entrada {
    private static final Scanner scanner = new Scanner(System.in);

    //Lê um número inteiro entre min e max, repetindo até o jogador digitar algo válido.
    public static int lerInteiro(String mensagem, int min, int max) {
        while (true) {
            System.out.print(mensagem);

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("A entrada de dados foi encerrada.");
            }
            String linha = scanner.nextLine().trim();

            try {
                int valor = Integer.parseInt(linha);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.println("Digite um número entre " + min + " e " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite apenas números.");
            }
        }
    }
}
