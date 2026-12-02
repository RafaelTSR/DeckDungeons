package core.andar;

import core.carta.Carta;
import core.carta.CatalogoCartas;
import core.dado.Dados;

// Um baú que pode conter outro baú menor, e assim por diante, até achar o item.
// Usa recursão: criar() monta a cadeia de baús e abrir() abre um por um.
public class Bau {
    private final Bau interno;   // outro baú dentro deste (null = é o último)
    private final Carta item;    // só o último baú guarda a carta

    private Bau(Bau interno, Carta item) {
        this.interno = interno;
        this.item = item;
    }

    // Cada baú tem 50% de chance de conter outro baú, até o limite de níveis.
    public static Bau criar(int niveisRestantes) {
        if (niveisRestantes <= 1 || Dados.rolar(2) == 1) {
            return new Bau(null, CatalogoCartas.POCAO_DE_CURA);   // caso base: achou o item
        }
        return new Bau(criar(niveisRestantes - 1), null);         // caso recursivo: baú dentro de baú
    }

    // Abre este baú e, se houver, o baú de dentro. Devolve a carta do último baú.
    public Carta abrir(int nivel) {
        String recuo = "  ".repeat(nivel);
        System.out.println(recuo + "Abriu um baú...");

        if (interno != null) {
            System.out.println(recuo + "...e dentro havia outro baú, menor!");
            return interno.abrir(nivel + 1);
        }

        System.out.println(recuo + "...e achou " + item.getNome() + "!");
        return item;
    }
}
