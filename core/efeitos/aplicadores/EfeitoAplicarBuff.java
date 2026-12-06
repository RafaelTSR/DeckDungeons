package core.efeitos.aplicadores;
import core.efeitos.buffs.Buff;
import core.efeitos.Efeito;

import core.atores.Ator;
import core.carta.Carta;
import java.util.Objects;
import java.util.function.Supplier;


// Recebe uma fábrica Supplier para criar um buff independente em cada aplicação.

public class EfeitoAplicarBuff implements Efeito {
    
    // A fábrica deve retornar um NOVO buff em cada chamada.
    private final Supplier<? extends Buff> fabrica;

    public EfeitoAplicarBuff(Supplier<? extends Buff> fabrica) {
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
    }

    @Override
    public void aplicar(Ator usuario, Ator alvo, Carta carta) {
        // ALTERAÇÃO: cria um buff independente a cada aplicação.
        alvo.adicionarBuff(fabrica.get(), carta);
    }
}
