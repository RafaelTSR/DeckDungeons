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
        return new Resultado(rolarD20(modo), bonus, ca, true);
    }

    public static Resultado salvaguarda(Ator alvo, Atributo atributo, int cd) {
        ModoRolagem modo = alvo.temSalvaguarda(atributo)
                ? ModoRolagem.VANTAGEM
                : ModoRolagem.NORMAL;
        int bonus = alvo.getAtributos().modificador(atributo);
        return new Resultado(rolarD20(modo), bonus, cd);
    }

    public static int iniciativa(Ator ator) {
        return ator.getAtributos().get(Atributo.DESTREZA);
    }

    //Decide se um ataque tem vantagem, desvantagem ou nada
    public static ModoRolagem modoDeAtaque(Ator atacante, Ator alvo) {
        boolean vantagem = false;
        if (atacante.usarCondicao(TipoCondicao.VANTAGEM_ACERTO)) vantagem = true;
        if (alvo.usarCondicao(TipoCondicao.VANTAGEM_CONTRA)) vantagem = true;
        boolean desvantagem = alvo.usarCondicao(TipoCondicao.DESVANTAGEM_CONTRA);

        if (vantagem == desvantagem) return ModoRolagem.NORMAL; //Se tem vantagem e desvantagem, ent n tem nd
        return vantagem ? ModoRolagem.VANTAGEM : ModoRolagem.DESVANTAGEM;
    }
}
