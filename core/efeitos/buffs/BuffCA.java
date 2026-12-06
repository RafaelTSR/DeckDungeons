package core.efeitos.buffs;

import core.atores.Ator;

// Estado temporário que contribui para a CA enquanto ativo.

public class BuffCA implements Buff {
    private final int valor;
    private int turnosRestantes;

    public BuffCA(int valor, int turnos) {
        this.valor = valor;
        if (turnos <= 0) 
            throw new IllegalArgumentException("Turnos devem ser positivos");
        this.turnosRestantes = turnos;
    }

    @Override
    public int bonusCA() {
        return valor;
    }

    @Override
    public void aoFinalizarTurno(Ator dono) {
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