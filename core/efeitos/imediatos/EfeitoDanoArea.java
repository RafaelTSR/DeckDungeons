package core.efeitos.imediatos;

import core.atores.Ator;
import core.carta.Carta;
import core.carta.TipoCarta;
import core.carta.TipoDano;
import core.dado.Dados;
import core.dado.Resultado;
import core.dado.Teste;
import core.efeitos.Efeito;
import core.stats.Atributo;

public class EfeitoDanoArea implements Efeito {
    private final Dados dados;
    private final TipoDano tipoDano;
    private final Atributo atributoSalvaguarda;

    public EfeitoDanoArea(Dados dados, TipoDano tipoDano, Atributo atributoSalvaguarda) {
        this.dados = dados;
        this.tipoDano = tipoDano;
        this.atributoSalvaguarda = atributoSalvaguarda;
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        int bonusMagia = 0;
        if (carta.getTipoCarta() == TipoCarta.MAGIA) {
            bonusMagia = usuario.consumirBonusProximaMagia();
        }

        int cd = 8 + usuario.getBonusAcerto(carta.getAtributo());

        int dano = dados.rolar() + bonusMagia;
        Resultado salvaguarda = Teste.salvaguarda(alvo, atributoSalvaguarda, cd);

        System.out.println(usuario.getNome() + " usa " + carta.getNome() + " em " + alvo.getNome() + " | Salvaguarda de " + atributoSalvaguarda + " (CD " + cd + "): " + salvaguarda);

        if (salvaguarda.isSucesso()) {
            dano = dano / 2;
        }
        int vidaAntes = alvo.getVida();
        alvo.receberDano(dano, tipoDano);
        usuario.registrarDanoCausado(vidaAntes - alvo.getVida());
        System.out.println("  " + dano + " de dano " + tipoDano + " (" + alvo.getNome() + ": " + alvo.getVida() + "/" + alvo.getVidaMaxima() + " PV)");
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { return "Dano: " + dados + " | TipoDano: " + tipoDano + " | Salvaguarda " + atributoSalvaguarda + " CD " + (8+usuario.getBonusAcerto(carta.getAtributo())) + " (metade se resistir)"; }
}
