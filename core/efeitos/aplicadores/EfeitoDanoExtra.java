package core.efeitos.aplicadores;
import core.efeitos.buffs.BuffDanoExtra;
import core.efeitos.Efeito;

import core.atores.Ator;
import core.carta.Carta;
import core.carta.TipoDano;
import core.dado.Dados;
import java.util.Objects;



// Receita de dano adicional futuro; cria um BuffDanoExtra por aplicação.

public class EfeitoDanoExtra implements Efeito {
    private final Dados dado;
    private final TipoDano tipo;
    private final int usos;
    private final int turnos;

    public EfeitoDanoExtra(Dados dado, TipoDano tipo, int usos) {
        this(dado, tipo, usos, -1);
    }

    public EfeitoDanoExtra(Dados dado, TipoDano tipo, int usos, int turnos) {
        if (turnos == 0 || turnos < -1)
            throw new IllegalArgumentException("Duração inválida");
        this.turnos = turnos;
        this.dado = Objects.requireNonNull(dado, "dado");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        if (usos <= 0)
            throw new IllegalArgumentException("Usos devem ser positivos");
        this.usos = usos;
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        // Cada aplicação tem seu próprio contador de usos.
        alvo.adicionarBuff(new BuffDanoExtra(dado, tipo, usos, turnos), carta);
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override
    public String descrever(Ator usuario, Carta carta) {
        return "Dano extra: " + dado + " | TipoDano: " + tipo + " | " + usos + " uso(s)" + (turnos>0 ? " | até " + turnos + " turnos" : "");
    }
}
