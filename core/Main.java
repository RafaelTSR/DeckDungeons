package core;

import jogo.DeckDungeons;

public class Main {
    // Uso normal: sem argumentos. Para demonstração, dá para começar em uma sala: java -cp out core.Main 8
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--auto")) {
            new DeckDungeons().jogarAutomatico();
            return;
        }
        int salaInicial = 1;
        if (args.length > 0) {
            try {
                salaInicial = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Sala inicial inválida (\"" + args[0] + "\"). Começando na sala 1.");
            }
        }

        if (salaInicial < 1 || salaInicial > 10) salaInicial = 1;
        try {
            new DeckDungeons().jogar(salaInicial);
        } catch (IllegalStateException e) {
            //Pros engraçadinhos q apertam cntrl + d
            System.out.println("\nJogo encerrado: " + e.getMessage());
        }
    }
}
