package core.efeitos.buffs;

import core.atores.Ator;
import core.stats.Atributo;

// Soma bônus ao atributo ao entrar e desfaz o mesmo bônus ao expirar.

public class BuffAtributo implements Buff {
    private final Atributo atributo;
    private final int valor;
    private int turnosRestantes;

    public BuffAtributo(Atributo atributo, int valor, int turnos) {
        this.atributo = atributo;
        this.valor = valor;
        if (turnos <= 0) 
            throw new IllegalArgumentException("Turnos devem ser positivos");
        this.turnosRestantes = turnos;
    }

    @Override
    public void aoAplicar(Ator dono) {
        dono.getAtributos().adicionarBonus(atributo, valor);
    }

    @Override
    public void aoExpirar(Ator dono) {
        dono.getAtributos().removerBonus(atributo, valor);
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