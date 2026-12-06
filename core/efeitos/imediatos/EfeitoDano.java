package core.efeitos.imediatos;

import core.atores.Ator;
import core.carta.Carta;
import core.carta.TipoDano;
import core.dado.Dados;
import core.efeitos.Efeito;
import core.stats.Atributo;

public class EfeitoDano implements Efeito {
    private final Dados dados;
    private final TipoDano tipoDano;
    private final Atributo atributo;
    private final int ataques;
    private final Dados dadosExtra;
    private final boolean usarAtributoCarta;

    public EfeitoDano(Dados dados, TipoDano tipoDano, Atributo atributo, int ataques, Dados dadosExtra) {
        this(dados, tipoDano, atributo, ataques, dadosExtra, false);
    }
    private EfeitoDano(Dados dados, TipoDano tipoDano, Atributo atributo, int ataques, Dados dadosExtra, boolean usarAtributoCarta) {
        if (ataques <= 0) throw new IllegalArgumentException("Quantidade de ataques deve ser positiva");
        java.util.Objects.requireNonNull(dados); java.util.Objects.requireNonNull(tipoDano);
        this.usarAtributoCarta = usarAtributoCarta;
        this.dados = dados;
        this.tipoDano = tipoDano;
        this.atributo = atributo;
        this.ataques = ataques;
        this.dadosExtra = dadosExtra;
    }

    public EfeitoDano(Dados dados, TipoDano tipoDano, Atributo atributo, int ataques) {
        this(dados, tipoDano, atributo, ataques, null);
    }

    public EfeitoDano(Dados dados, TipoDano tipoDano, Atributo atributo) {
        this(dados, tipoDano, atributo, 1);
    }

    public EfeitoDano(Dados dados, TipoDano tipoDano) { this(dados, tipoDano, null, 1, null, true); }
    public int getAtaques() { return ataques; }
    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        aplicarAcerto(usuario, alvo, carta, false, 0);
        usuario.aplicarDanoExtra(alvo, false);
    }
    // MESCLA: resolvedor rola acerto; efeito calcula apenas dano de um acerto.
    public void aplicarAcerto(Ator usuario, Ator alvo, Carta carta, boolean critico, int bonusMagia) {
        int dano = dados.rolar() + (critico ? dados.rolar() : 0) + bonusMagia;
        if (dadosExtra != null) dano += dadosExtra.rolar() + (critico ? dadosExtra.rolar() : 0);
        Atributo a = usarAtributoCarta ? carta.getAtributo() : atributo;
        if (a != null) dano += usuario.getAtributos().modificador(a);
        int antes = alvo.getVida();
        alvo.receberDano(dano, tipoDano);
        usuario.registrarDanoCausado(antes - alvo.getVida());
        System.out.println("Dano " + tipoDano + ": " + (antes - alvo.getVida()) + " PV");
    }

    public Dados getDados() { 
        return dados; 
    }
    
    public TipoDano getTipoDano() { 
        return tipoDano; 
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { Atributo a = usarAtributoCarta ? carta.getAtributo() : atributo; return "Dano: " + (ataques > 1 ? ataques + " ataques de " : "") + dados + (dadosExtra != null ? " + " + dadosExtra : "") + core.carta.DescricaoCarta.mod(usuario,a) + " | TipoDano: " + tipoDano; }
}
