
package core.dado;

public class Resultado {
    private final int dado;
    private final int primeiroDado;
    private final int segundoDado;
    private final int bonus;
    private final int bonusBencao;
    private final int alvo;
    private final boolean sucesso;
    private final ModoRolagem modo;

    public Resultado(int dado, int bonus, int alvo) {
        this(dado, dado, bonus, alvo, false, ModoRolagem.NORMAL, 0);
    }

    public Resultado(int dado, int bonus, int alvo, boolean ataque) {
        this(dado, dado, bonus, alvo, ataque, ModoRolagem.NORMAL, 0);
    }

    public Resultado(int primeiro, int segundo, int bonus, int alvo,
                     boolean ataque, ModoRolagem modo) {
        this(primeiro, segundo, bonus, alvo, ataque, modo, 0);
    }

    public Resultado(int primeiro, int segundo, int bonus, int alvo,
                     boolean ataque, ModoRolagem modo, int bonusBencao) {

        this.primeiroDado = primeiro;
        this.segundoDado = segundo;
        this.modo = modo;
        this.bonus = bonus;
        this.bonusBencao = bonusBencao;
        this.alvo = alvo;

        if (modo == ModoRolagem.VANTAGEM) {
            this.dado = Math.max(primeiro, segundo);
        } else if (modo == ModoRolagem.DESVANTAGEM) {
            this.dado = Math.min(primeiro, segundo);
        } else {
            this.dado = primeiro;
        }

        int totalBonus = bonus + bonusBencao;

        this.sucesso = ataque
                ? dado == 20 || (dado != 1 && dado + totalBonus >= alvo)
                : dado + totalBonus >= alvo;
    }

    public int getDado() {
        return dado;
    }

    public int getPrimeiroDado() {
        return primeiroDado;
    }

    public int getSegundoDado() {
        return segundoDado;
    }

    public int getBonus() {
        return bonus + bonusBencao;
    }

    public int getBonusBencao() {
        return bonusBencao;
    }

    public int getTotal() {
        return dado + bonus + bonusBencao;
    }

    public int getAlvo() {
        return alvo;
    }

    public ModoRolagem getModo() {
        return modo;
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public boolean isCriticoNatural() {
        return dado == 20;
    }

    public boolean isFalhaNatural() {
        return dado == 1;
    }

    @Override
    public String toString() {
        String texto;

        if (modo == ModoRolagem.VANTAGEM) {
            texto = "VANTAGEM: [" + primeiroDado + ", " + segundoDado
                    + "] -> Maior: " + dado;
        } else if (modo == ModoRolagem.DESVANTAGEM) {
            texto = "DESVANTAGEM: [" + primeiroDado + ", " + segundoDado
                    + "] -> Menor: " + dado;
        } else {
            texto = "d20: " + dado;
        }

        texto += (bonus >= 0 ? " + " : " - ") + Math.abs(bonus);

        if (bonusBencao > 0) {
            texto += " + Bênção: " + bonusBencao + " (1d4)";
        }

        return texto + " = " + getTotal()
                + " (contra " + alvo + ") -> "
                + (sucesso ? "Sucesso" : "Falha");
    }
}
