package core.efeitos;

import core.atores.Ator;
import core.carta.Carta;
import core.stats.Atributo;

public class EfeitoBuff implements Efeito {
    private final TipoCondicao tipo;
    private final int valor;
    private final Atributo atributoDoValor;
    private final boolean consumivel;
    private final boolean noUsuario;
    private final int turnos;

    public EfeitoBuff(TipoCondicao tipo, int valor, boolean consumivel, boolean noUsuario) {
        this(tipo, valor, null, consumivel, noUsuario);
    }

    public EfeitoBuff(TipoCondicao tipo, int valor, boolean consumivel, boolean noUsuario, int turnos) {
        this(tipo, valor, null, consumivel, noUsuario, turnos);
    }

    public EfeitoBuff(TipoCondicao tipo, int valor, Atributo atributoDoValor,
                      boolean consumivel, boolean noUsuario) {
        this(tipo, valor, atributoDoValor, consumivel, noUsuario, 2);
    }
    public EfeitoBuff(TipoCondicao tipo, int valor, Atributo atributoDoValor, boolean consumivel, boolean noUsuario, int turnos) {
        if (turnos <= 0) throw new IllegalArgumentException("Turnos positivos");
        this.turnos = turnos;
        this.tipo = tipo;
        this.valor = valor;
        this.atributoDoValor = atributoDoValor;
        this.consumivel = consumivel;
        this.noUsuario = noUsuario;
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        Ator receptor = noUsuario ? usuario : alvo;

        int v = valor;
        if (atributoDoValor != null) {
            v += usuario.getAtributos().modificador(atributoDoValor);
        }

        receptor.adicionarBuff(new Condicao(tipo, carta.getNome(), v, usuario, consumivel, turnos), carta);
        System.out.println(usuario.getNome() + " usa " + carta.getNome() + " em " + receptor.getNome());
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { int v = valor + (atributoDoValor != null ? usuario.getAtributos().modificador(atributoDoValor) : 0); String texto = switch(tipo) { case BONUS_CA -> String.format("CA %+d",v); case BENCAO -> "+1d4 no acerto"; case BONUS_PROXIMA_MAGIA -> String.format("Dano da próxima magia %+d",v); case VANTAGEM_ACERTO -> "Vantagem ao atacar"; case VANTAGEM_CONTRA -> "Vantagem contra o alvo"; case DESVANTAGEM_CONTRA -> "Desvantagem contra o protegido"; }; return texto + " | " + (noUsuario ? "usuário" : "alvo") + " | " + turnos + " turnos" + (consumivel ? " | 1 uso" : ""); }
}
