package core.atores;
import core.stats.Atributos;

// MESCLA: nome exigido no trabalho de Vini. Herda recursos de Heroi sem duplicá-los.
public abstract class Jogador extends Heroi {
    protected Jogador(String nome, int vida, Atributos atributos) { 
        super(nome, vida, atributos); 
    }
}
