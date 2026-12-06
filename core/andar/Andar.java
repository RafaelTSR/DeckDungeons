package core.andar;

import core.atores.inimigos.Inimigos;
import java.util.ArrayList;
import java.util.List;

// Agrupa as salas e cadastra a sequencia do primeiro andar.

public class Andar {
    private final int numero;
    private final List<Sala> salas = new ArrayList<>();

    public Andar(int numero) {
        this.numero = numero;
    }

    public void adicionar(Sala sala) {
        salas.add(sala);
    }

    //Andar 1: goblins, hobgoblins e bugbears, com o Goblin Chefe na sala 5 e o Arthur na sala 10.
    public static Andar andar1() {
        Andar a = new Andar(1);
        a.adicionar(new Sala(1, TipoSala.COMBATE, Inimigos.goblin()));
        a.adicionar(new Sala(2, TipoSala.COMBATE, Inimigos.goblin()));
        a.adicionar(new Sala(3, TipoSala.COMBATE, Inimigos.goblin()));
        a.adicionar(new Sala(4, TipoSala.COMBATE, Inimigos.hobgoblin()));
        a.adicionar(new Sala(5, TipoSala.MINI_BOSS, Inimigos.goblinChefe()));
        a.adicionar(new Sala(6, TipoSala.COMBATE, Inimigos.bugbear()));
        a.adicionar(new Sala(7, TipoSala.COMBATE, Inimigos.bugbear()));
        a.adicionar(new Sala(8, TipoSala.EVENTO, null));
        a.adicionar(new Sala(9, TipoSala.COMBATE, Inimigos.hobgoblin()));
        a.adicionar(new Sala(10, TipoSala.BOSS, Inimigos.arthur()));
        return a;
    }

    public int getNumero() { 
        return numero; 
    }

    public List<Sala> getSalas() { 
        return List.copyOf(salas); 
    }
    
    public int getTotalDeSalas() { 
        return salas.size(); 
    }
}
