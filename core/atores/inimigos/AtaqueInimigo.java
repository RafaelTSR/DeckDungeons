package core.atores.inimigos;

import core.atores.Ator;
import core.carta.TipoDano;
import core.dado.Dados;
import core.dado.ModoRolagem;
import core.dado.Resultado;
import core.dado.Teste;

public class AtaqueInimigo {
    private final String nome;
    private final int bonusAcerto;
    private final Dados dano;
    private final int bonusDano;
    private final Dados danoExtra;
    private final TipoDano tipoDano;

    public AtaqueInimigo(String nome, int bonusAcerto, Dados dano, int bonusDano, Dados danoExtra, TipoDano tipoDano) {
        this.nome = nome;
        this.bonusAcerto = bonusAcerto;
        this.dano = dano;
        this.bonusDano = bonusDano;
        this.danoExtra = danoExtra;
        this.tipoDano = tipoDano;
    }

    public AtaqueInimigo(String nome, int bonusAcerto, Dados dano, int bonusDano, TipoDano tipoDano) {
        this(nome, bonusAcerto, dano, bonusDano, null, tipoDano);
    }

    public String getNome() { 
        return nome; 
    }

    // Rola acerto contra CA com vantagem/desvantagem; crítico dobra dados, não bônus fixo.
    // Aplica dano extra

    public void executar(Ator atacante, Ator alvo) {
        ModoRolagem modo = Teste.modoDeAtaque(atacante, alvo);
        Resultado resultado = Teste.acerto(bonusAcerto, alvo.getCA(), modo);
        System.out.println(atacante.getNome() + " ataca " + alvo.getNome() + " com " + nome + " -> " + resultado);

        if (resultado.isSucesso()) {
            int total = dano.rolar() + (resultado.isCriticoNatural() ? dano.rolar() : 0) + bonusDano;
            if (danoExtra != null) {
                total += danoExtra.rolar() + (resultado.isCriticoNatural() ? danoExtra.rolar() : 0);
            }
            alvo.receberDano(total, tipoDano);
            atacante.aplicarDanoExtra(alvo, resultado.isCriticoNatural());
            System.out.println("  Acertou! " + total + " de dano " + tipoDano + " (" + alvo.getNome() + ": " + alvo.getVida() + "/" + alvo.getVidaMaxima() + " PV)");
        } else {
            System.out.println("  Errou.");
        }
    }
}
