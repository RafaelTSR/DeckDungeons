package core.efeitos.imediatos;

import core.atores.Ator;
import core.atores.Heroi;
import core.carta.Carta;
import core.efeitos.Efeito;

public class EfeitoDescanso implements Efeito {

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        aplicarEm(usuario);
        if (alvo != usuario) {
            aplicarEm(alvo);
        }
    }

    private void aplicarEm(Ator ator) {
        if (ator instanceof Heroi) {
            ((Heroi) ator).descansoCurto();
        }
    }
    // ALTERAÇÃO: descrição para o terminal, sem rolar dados.
    @Override public String descrever(Ator usuario, Carta carta) { return "Descanso: cura 1/5 dos PV máximos (mín. 1) e recupera até 6 cartas, usuário e alvo"; }
}
