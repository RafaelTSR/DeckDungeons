package core.efeitos;

import core.atores.Ator;
import core.stats.Atributo;

public class BuffAtributo implements Buff {
    private final Atributo atributo;
    private final int valor;
    private int turnosRestantes;

    public BuffAtributo(Atributo atributo, int valor, int turnos) {
        this.atributo = atributo;
        this.valor = valor;
        // ALTERAÇÃO: duração inicial precisa ser positiva.
        if (turnos <= 0) throw new IllegalArgumentException("Turnos devem ser positivos");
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

    // ALTERAÇÃO: renova somente a duração; não acumula bônus nem recupera usos.
    @Override
    public void renovarDuracao(int turnos) { turnosRestantes = turnos; }
    @Override
    public int getTurnosRestantes() { return turnosRestantes; }

    @Override
    public boolean ativo() {
        return turnosRestantes > 0;
    }
}