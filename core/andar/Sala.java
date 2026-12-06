package core.andar;

import core.atores.inimigos.Inimigo;

// 
public class Sala {
    private final int numero;
    private final TipoSala tipo;
    private final Inimigo inimigo;   //Null nas salas de evento

    public Sala(int numero, TipoSala tipo, Inimigo inimigo) {
        this.numero = numero;
        this.tipo = tipo;
        this.inimigo = inimigo;
    }

    public int getNumero() { 
        return numero; 
    }

    public TipoSala getTipo() { 
        return tipo; 
    }

    public Inimigo getInimigo() { 
        return inimigo; 
    }
}
