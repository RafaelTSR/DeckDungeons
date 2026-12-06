package core.efeitos.buffs;

import core.atores.Ator;
import core.carta.TipoDano;
import core.dado.Dados;

// Rola dano contínuo no início do turno do portador; desconta uma ocorrência.

public class BuffDanoPorTurno implements Buff {
    private final Dados dano;
    private final TipoDano tipoDano;
    private int turnosRestantes;
    private final Ator fonte;

    public BuffDanoPorTurno(Dados dano, TipoDano tipoDano, int turnos) {
        this(dano, tipoDano, turnos, null);
    }
    public BuffDanoPorTurno(Dados dano, TipoDano tipoDano, int turnos, Ator fonte) {
        this.fonte = fonte;
        this.dano = java.util.Objects.requireNonNull(dano);
        this.tipoDano = java.util.Objects.requireNonNull(tipoDano);
        if (turnos <= 0) 
            throw new IllegalArgumentException("Turnos devem ser positivos");
        this.turnosRestantes = turnos;
    }

    @Override
    public void aoIniciarTurno(Ator dono) {
        int antes = dono.getVida();
        dono.receberDano(dano.rolar(), tipoDano);
        if (fonte != null) fonte.registrarDanoCausado(antes - dono.getVida());
        System.out.println(dono.getNome() + " sofre " + (antes - dono.getVida()) + " de dano contínuo " + tipoDano);
        turnosRestantes--;
    }


    @Override
    public void renovarDuracao(int turnos) { turnosRestantes = turnos; }
    @Override
    public int getTurnosRestantes() { return turnosRestantes; }

    @Override
    public boolean ativo() {
        return turnosRestantes > 0;
    }
}