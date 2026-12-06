package core.efeitos.aplicadores;

import core.atores.Ator;
import core.carta.Carta;
import core.carta.TipoDano;
import core.dado.Dados;
import core.efeitos.Efeito;
import core.efeitos.buffs.BuffDanoPorTurno;

// Receita de dano contínuo; cria um buff que executa no início dos turnos do alvo.

public class EfeitoDanoPorTurno implements Efeito {
    private final Dados dano;
    private final TipoDano tipoDano;
    private final int turnos;

    public EfeitoDanoPorTurno(Dados dano, TipoDano tipoDano, int turnos) {
        if (turnos <= 0) 
            throw new IllegalArgumentException("Turnos devem ser positivos");
        this.dano = java.util.Objects.requireNonNull(dano);
        this.tipoDano = java.util.Objects.requireNonNull(tipoDano);
        this.turnos = turnos;
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        alvo.adicionarBuff(new BuffDanoPorTurno(dano, tipoDano, turnos, usuario), carta);
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { 
        return "Dano contínuo: " + dano + " | TipoDano: " + tipoDano + " | " + turnos + " turnos"; }
}