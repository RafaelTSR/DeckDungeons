package core.efeitos;

import core.atores.Ator;
import core.carta.Carta;

public interface Efeito {
    default String descrever(Ator usuario, Carta carta) { return getClass().getSimpleName(); }
    void aplicar(Ator usuario, Ator alvo, Carta carta);
}