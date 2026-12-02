package core.efeitos;

import core.carta.TipoDano;
import core.dado.Dados;

public class BuffDanoExtra implements Buff {
    private final Dados dado;
    private final TipoDano tipo;
    private int usosRestantes;
    private int turnosRestantes;


    public BuffDanoExtra(Dados dado, TipoDano tipo, int usos) {
        this(dado, tipo, usos, -1);
    }
    // MESCLA: pode limitar por usos E turnos. -1 preserva o comportamento antigo.
    public BuffDanoExtra(Dados dado, TipoDano tipo, int usos, int turnos) {
        if (turnos == 0 || turnos < -1) throw new IllegalArgumentException("Duração inválida");
        this.turnosRestantes = turnos;
        // ALTERAÇÃO: valida os dados do buff antes de utilizá-lo.
        if (usos <= 0) throw new IllegalArgumentException("Usos devem ser positivos");
        this.dado = java.util.Objects.requireNonNull(dado, "dado");
        this.tipo = java.util.Objects.requireNonNull(tipo, "tipo");
        this.usosRestantes = usos;
    }

    @Override
    public int bonusAoCausarDano() {
        return bonusAoCausarDano(false);
    }
    @Override
    public int bonusAoCausarDano(boolean critico) {
        // ALTERAÇÃO: um buff gasto não pode causar dano novamente.
        if (!ativo()) return 0;
        usosRestantes--;
        return dado.rolar() + (critico ? dado.rolar() : 0);
    }

    @Override
    public boolean ativo() {
        return usosRestantes > 0 && turnosRestantes != 0;
    }

    // ALTERAÇÃO: sobrescreve o método que EfeitoDano realmente consulta.
    @Override
    public TipoDano tipoDanoAdicional() { return tipo; }

    // ALTERAÇÃO: renova somente a duração; não acumula bônus nem recupera usos.
    @Override
    public void renovarDuracao(int turnos) { turnosRestantes = turnos; }
    @Override
    public int getTurnosRestantes() { return turnosRestantes; }
    @Override
    public int getUsosRestantes() { return usosRestantes; }
    @Override
    public void aoFinalizarTurno(core.atores.Ator dono) { if (turnosRestantes > 0) turnosRestantes--; }
    public TipoDano getTipoDano(){ return tipo; }
}