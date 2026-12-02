package core.efeitos;

import core.atores.Ator;

public class Condicao implements Buff {
    private int turnosRestantes;
    private final TipoCondicao tipo;
    private final String nome;
    private final int valor;
    private final Ator fonte;
    private final boolean consumivel;

    public Condicao(TipoCondicao tipo, String nome, int valor, Ator fonte, boolean consumivel) {
        this(tipo, nome, valor, fonte, consumivel, 2);
    }
    public Condicao(TipoCondicao tipo, String nome, int valor, Ator fonte, boolean consumivel, int turnos) {
        if (turnos <= 0) throw new IllegalArgumentException("Turnos positivos");
        this.turnosRestantes = turnos;
        this.tipo = tipo;
        this.nome = nome;
        this.valor = valor;
        this.fonte = fonte;
        this.consumivel = consumivel;
    }

    // MESCLA: mesmo relógio dos demais buffs, no final do turno do receptor.
    @Override
    public boolean ativo() { return turnosRestantes > 0; }
    @Override
    public void aoFinalizarTurno(Ator dono) { turnosRestantes--; }
    public void consumir() { turnosRestantes = 0; }
    // ALTERAÇÃO: renova somente a duração; não acumula bônus nem recupera usos.
    @Override
    public void renovarDuracao(int turnos) { turnosRestantes = turnos; }
    @Override
    public int getTurnosRestantes() { return turnosRestantes; }
    @Override
    public int getUsosRestantes() { return consumivel ? (ativo() ? 1 : 0) : -1; }
    @Override
    public int bonusCA() { return ativo() && tipo == TipoCondicao.BONUS_CA ? valor : 0; }
    public TipoCondicao getTipo() { return tipo; }
    public String getNome() { return nome; }
    public int getValor() { return valor; }
    public Ator getFonte() { return fonte; }
    public boolean isConsumivel() { return consumivel; }
}
