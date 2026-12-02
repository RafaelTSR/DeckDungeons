package core.combate;

import core.atores.Ator;
import core.dado.Teste;

import java.util.ArrayList;
import java.util.List;

public class Iniciativa {

    private static class Participante {
        final Ator ator;
        final int total;
        final int desempate;

        Participante(Ator ator, int total) {
            this.ator = ator;
            this.total = total;
            this.desempate = core.dado.Dados.rolar(20);
        }
    }

    public static List<Ator> definirOrdem(List<Ator> atores) {
        List<Participante> lista = new ArrayList<>();

        for (Ator a : atores) {
            int total = Teste.iniciativa(a);
            System.out.println(a.getNome() + " iniciativa (DES): " + total);
            lista.add(new Participante(a, total));
        }

        lista.sort((x, y) -> x.total == y.total ? Integer.compare(y.desempate, x.desempate) : Integer.compare(y.total, x.total));

        List<Ator> ordem = new ArrayList<>();
        for (Participante p : lista) {
            ordem.add(p.ator);
        }
        return ordem;
    }
}
