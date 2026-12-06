package core.efeitos.imediatos;

import core.atores.Ator;
import core.atores.Heroi;
import core.carta.Carta;
import core.efeitos.Efeito;

public class EfeitoComprar implements Efeito {
    private final int quantidade;

    public EfeitoComprar(int quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        if (usuario instanceof Heroi) { //Eu não lembro se esse if é necessário, acho que esse não é o unico desnecessario mas to com medo de explodir o código :( Obs: Não tire, quebra o codigo msm
            Heroi jogador = (Heroi) usuario;
            System.out.println(jogador.getNome() + " compra " + quantidade + " cartas.");
            jogador.comprarCartas(quantidade);
        }
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { return "Compra até " + quantidade + " cartas (limite da mão)"; }
}
