package core.dado;

public class Resultado {
    private final int dado;
    private final int bonus;
    private final int alvo;
    private final boolean sucesso;

    public Resultado(int dado, int bonus, int alvo) {
        this(dado, bonus, alvo, false);
    }
    public Resultado(int dado, int bonus, int alvo, boolean ataque) {
        this.dado = dado;
        this.bonus = bonus;
        this.alvo = alvo;
        this.sucesso = ataque ? dado == 20 || (dado != 1 && dado + bonus >= alvo) : dado + bonus >= alvo;
    }

    public int getDado() { return dado; }
    public int getBonus() { return bonus; }
    public int getTotal() { return dado + bonus; }
    public int getAlvo() { return alvo; }
    public boolean isSucesso() { return sucesso; }

    public boolean isCriticoNatural() { return dado == 20; }
    public boolean isFalhaNatural() { return dado == 1; }

    @Override
    public String toString() {
        return "d20: " + dado + (bonus >= 0 ? " + " : " - ") + Math.abs(bonus) + " = " + getTotal() + " (contra " + alvo + ") -> " + (sucesso ? "Sucesso" : "Falha");
    }
}
