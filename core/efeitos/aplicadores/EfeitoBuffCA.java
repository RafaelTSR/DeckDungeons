package core.efeitos.aplicadores;

import core.atores.Ator;
import core.carta.Carta;
import core.efeitos.Efeito;
import core.efeitos.buffs.BuffCA;

// Receita de bônus temporário de CA; cria um BuffCA novo quando aplicado.

public class EfeitoBuffCA implements Efeito {
    private final int valor;
    private final int turnos;

    public EfeitoBuffCA(int valor, int turnos) {
        if (turnos <= 0) throw new IllegalArgumentException("Turnos devem ser positivos");
        this.valor = valor;
        this.turnos = turnos;
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        // MESCLA: ResolvedorAcao já determina o alvo correto.
        alvo.adicionarBuff(new BuffCA(valor, turnos), carta);
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { return String.format("CA %+d | %d turnos",valor,turnos); }
}