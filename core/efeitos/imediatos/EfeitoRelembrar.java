package core.efeitos.imediatos;

import core.atores.Ator;
import core.atores.Heroi;
import core.carta.Carta;
import core.efeitos.Efeito;

public class EfeitoRelembrar implements Efeito {

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        if (usuario instanceof Heroi) {
            ((Heroi) usuario).relembrarMagia();
        }
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { return "Recupera uma magia usada para o deck"; }
}
