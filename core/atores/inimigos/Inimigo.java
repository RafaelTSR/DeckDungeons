package core.atores.inimigos;

import core.atores.Ator;
import core.atores.Heroi;
import core.dado.Dados;
import core.stats.Atributos;
import java.util.ArrayList;
import java.util.List;

public class Inimigo extends Ator {
    private final int ca;
    private final int bonusIniciativa;
    private final int xp;
    private final int ataquesPorTurno;
    private final List<AtaqueInimigo> ataques = new ArrayList<>();

    // Ator n jogavel com atributos proprios.

    public Inimigo(String nome, int vida, int ca, int bonusIniciativa, int destreza, int xp, int ataquesPorTurno) {
        super(nome, vida, new Atributos(10, destreza, 10, 10, 10, 10));
        this.ca = ca;
        this.bonusIniciativa = bonusIniciativa;
        this.xp = xp;
        this.ataquesPorTurno = ataquesPorTurno;
    }

    public void adicionarAtaque(AtaqueInimigo ataque) {
        ataques.add(ataque);
    }

    @Override
    public int getCABase() {
        return ca;
    }

    @Override
    public int getBonusIniciativa() {
        return bonusIniciativa;
    }

    //Turno do inimigo a cada ataque sorteia um jogador vivo e um dos ataques
    public void agir(List<Heroi> jogadores) {
        if (!estaVivo() || ataques.isEmpty()) 
            return;
        for (int i = 0; i < ataquesPorTurno; i++) {
            List<Heroi> vivos = new ArrayList<>();
            for (Heroi j : jogadores) {
                if (j.estaVivo()) 
                    vivos.add(j);
            }
            if (vivos.isEmpty()) 
                return;

            Heroi alvo = vivos.get(Dados.rolar(vivos.size()) - 1);
            AtaqueInimigo ataque = ataques.get(Dados.rolar(ataques.size()) - 1);
            ataque.executar(this, alvo);
        }
    }

    public int getXp() { 
        return xp; 
    }

    public int getAtaquesPorTurno() { 
        return ataquesPorTurno; 
    }
    
    public List<AtaqueInimigo> getAtaques() {
        return List.copyOf(ataques); 
    }
}
