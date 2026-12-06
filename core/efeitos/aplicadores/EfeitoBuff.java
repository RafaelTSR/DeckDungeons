package core.efeitos.aplicadores;

import core.atores.Ator;
import core.carta.Carta;
import core.efeitos.Efeito;
import core.efeitos.condicoes.Condicao;
import core.efeitos.condicoes.TipoCondicao;
import core.stats.Atributo;

// Receita de uma Condicao. Cria uma instância nova a cada aplicação e escolhe usuário ou alvo como receptor.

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

    /**
     * Cria a receita de uma condição temporária.
     * @param tipo condição que será consultada pelo combate
     * @param valor bônus fixo (zero quando a condição não precisa de valor)
     * @param atributoDoValor atributo cujo modificador é somado ao valor; null não soma
     * @param consumivel se true, pode acabar ao ser utilizada
     * @param noUsuario se true, aplica no usuário; se false, aplica no alvo
     * @param turnos duração positiva no receptor
     */
    
    public EfeitoBuff(TipoCondicao tipo, int valor, Atributo atributoDoValor, boolean consumivel, boolean noUsuario, int turnos) {
        if (turnos <= 0) 
            throw new IllegalArgumentException("Turnos positivos");
        this.turnos = turnos;
        this.tipo = tipo;
        this.valor = valor;
        this.atributoDoValor = atributoDoValor;
        this.consumivel = consumivel;
        this.noUsuario = noUsuario;
    }

    // noUsuario escolhe receptor; atributoDoValor soma modificador ao valor fixo. Uma Condicao nova é criada
    // e identificada pela carta.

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
    @Override
    public String descrever(Ator usuario, Carta carta) {
        int v = valor + (atributoDoValor != null ? usuario.getAtributos().modificador(atributoDoValor) : 0);
        String texto = switch(tipo) {
            case BONUS_CA -> String.format("CA %+d",v);
            case BENCAO -> "+1d4 no acerto";
            case BONUS_PROXIMA_MAGIA -> String.format("Dano da próxima magia %+d",v);
            case VANTAGEM_ACERTO -> "Vantagem ao atacar";
            case VANTAGEM_CONTRA -> "Vantagem contra o alvo";
            case DESVANTAGEM_CONTRA -> "Desvantagem contra o protegido";
        };
        return texto + " | " + (noUsuario ? "usuário" : "alvo") + " | " + turnos + " turnos" + (consumivel ? " | 1 uso" : "");
    }
}
