
package core.dado;

import core.atores.Ator;
import core.efeitos.condicoes.TipoCondicao;
import core.stats.Atributo;

public class Teste {

    public static int rolarD20(ModoRolagem modo) {
        int primeiro = Dados.rolar(20);

        if (modo == ModoRolagem.NORMAL) {
            return primeiro;
        }

        int segundo = Dados.rolar(20);

        if (modo == ModoRolagem.VANTAGEM) {
            return Math.max(primeiro, segundo);
        }

        return Math.min(primeiro, segundo);
    }

    public static Resultado acerto(int bonus, int ca, ModoRolagem modo) {
        int primeiro = Dados.rolar(20);
        int segundo = primeiro;

        if (modo != ModoRolagem.NORMAL) {
            segundo = Dados.rolar(20);
        }

        return new Resultado(primeiro, segundo, bonus, ca, true, modo);
    }

    public static Resultado acerto(int bonus, int ca, ModoRolagem modo, int bonusBencao) {
        int primeiro = Dados.rolar(20);
        int segundo = primeiro;

        if (modo != ModoRolagem.NORMAL) {
            segundo = Dados.rolar(20);
        }

        return new Resultado(primeiro, segundo, bonus, ca, true, modo, bonusBencao);
    }

    public static Resultado salvaguarda(Ator alvo, Atributo atributo, int cd) {
        ModoRolagem modo = alvo.temSalvaguarda(atributo)
                ? ModoRolagem.VANTAGEM
                : ModoRolagem.NORMAL;

        int bonus = alvo.getAtributos().modificador(atributo);

        int primeiro = Dados.rolar(20);
        int segundo = primeiro;

        if (modo != ModoRolagem.NORMAL) {
            segundo = Dados.rolar(20);
        }

        return new Resultado(primeiro, segundo, bonus, cd, false, modo);
    }

    public static int iniciativa(Ator ator) {
        return ator.getAtributos().get(Atributo.DESTREZA);
    }

    // Decide se um ataque tem vantagem, desvantagem ou nada.
    public static ModoRolagem modoDeAtaque(Ator atacante, Ator alvo) {

        boolean vantagem = false;

        if (atacante.usarCondicao(TipoCondicao.VANTAGEM_ACERTO)) {
            vantagem = true;
        }

        if (alvo.usarCondicao(TipoCondicao.VANTAGEM_CONTRA)) {
            vantagem = true;
        }

        boolean desvantagem = alvo.usarCondicao(TipoCondicao.DESVANTAGEM_CONTRA);

        if (vantagem == desvantagem) {
            return ModoRolagem.NORMAL;
        }

        return vantagem ? ModoRolagem.VANTAGEM : ModoRolagem.DESVANTAGEM;
    }
}
