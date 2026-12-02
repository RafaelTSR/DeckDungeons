package core.atores.inimigos;

import core.carta.TipoDano;
import core.dado.Dados;

public class Inimigos {

    // nome, vida, CA, iniciativa, destreza, XP, ataques por turno
    public static Inimigo goblin() {
        Inimigo i = new Inimigo("Goblin", 10, 15, 2, 15, 50, 1);
        i.adicionarAtaque(new AtaqueInimigo("Cimitarra", 4, new Dados(1, 6), 2, TipoDano.CORTANTE));
        i.adicionarAtaque(new AtaqueInimigo("Arco Curto", 4, new Dados(1, 6), 2, TipoDano.PERFURANTE));
        return i;
    }

    public static Inimigo hobgoblin() {
        Inimigo i = new Inimigo("Hobgoblin", 11, 18, 3, 12, 100, 1);
        i.adicionarAtaque(new AtaqueInimigo("Espada Longa", 3, new Dados(2, 10), 1, TipoDano.CORTANTE));
        i.adicionarAtaque(new AtaqueInimigo("Arco Longo", 3, new Dados(1, 8), 1, new Dados(3, 4), TipoDano.PERFURANTE));
        return i;
    }

    public static Inimigo bugbear() {
        Inimigo i = new Inimigo("Bugbear", 33, 14, 2, 14, 200, 1);
        i.adicionarAtaque(new AtaqueInimigo("Martelo Leve", 4, new Dados(3, 4), 2, TipoDano.CONTUNDENTE));
        return i;
    }

    public static Inimigo goblinChefe() {
        Inimigo i = new Inimigo("Goblin Chefe", 21, 17, 2, 15, 200, 2);
        i.adicionarAtaque(new AtaqueInimigo("Cimitarra", 4, new Dados(1, 6), 2, TipoDano.CORTANTE));
        i.adicionarAtaque(new AtaqueInimigo("Arco Curto", 4, new Dados(1, 6), 2, TipoDano.PERFURANTE));
        return i;
    }

    public static Inimigo arthur() {
        Inimigo i = new Inimigo("Arthur, Rei dos Goblinoides", 45, 13, 3, 16, 700, 2);
        i.adicionarAtaque(new AtaqueInimigo("Hex Stick", 5, new Dados(2, 8), 3, TipoDano.PSIQUICO));
        return i;
    }
}
