package core.efeitos.imediatos;

import core.atores.Ator;
import core.atores.Heroi;
import core.carta.Carta;
import core.dado.Dados;
import core.efeitos.Efeito;
import core.stats.Atributo;

public class EfeitoCura implements Efeito {
    private final Dados dado;
    private final Atributo atributo;
    private final int bonusFixo;
    private final boolean somaNivel;   //Soma o nível de quem usa (Recuperar Fôlego)

    public EfeitoCura(Dados dado, Atributo atributo, int bonusFixo, boolean somaNivel) {
        this.dado = dado;
        this.atributo = atributo;
        this.bonusFixo = bonusFixo;
        this.somaNivel = somaNivel;
    }

    public EfeitoCura(Dados dado, Atributo atributo, int bonusFixo) {
        this(dado, atributo, bonusFixo, false);
    }

    public EfeitoCura(Dados dado, Atributo atributo) {
        this(dado, atributo, 0);
    }

    public EfeitoCura(Dados dado) { this(dado, null, 0); }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        int cura = dado.rolar() + bonusFixo;
        if (somaNivel && usuario instanceof Heroi) {
            cura += ((Heroi) usuario).getNivel();
        }
        Atributo a = atributo != null ? atributo : carta.getAtributo();
        if (a != null) {
            cura += usuario.getAtributos().modificador(a);
        }

        int antes = alvo.getVida();
        alvo.curar(Math.max(0, cura));
        usuario.registrarCura(alvo.getVida() - antes);

        System.out.println(usuario.getNome() + " usa " + carta.getNome() + ": " + alvo.getNome() + " recupera " + (alvo.getVida() - antes) + " PV (" + alvo.getVida() + "/" + alvo.getVidaMaxima() + ")");
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { return "Cura: " + dado + (bonusFixo != 0 ? String.format(" %+d",bonusFixo) : "") + core.carta.DescricaoCarta.mod(usuario, atributo != null ? atributo : carta.getAtributo()) + (somaNivel && usuario instanceof Heroi h ? " + nível (" + h.getNivel() + ")" : ""); }
}
