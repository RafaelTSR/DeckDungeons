package core.efeitos.buffs;

import core.atores.Ator;
import core.carta.TipoDano;


// Contrato dos estados temporários. Métodos default são ganchos opcionais; cada implementação decide o que faz.
public interface Buff {

    default int getTurnosRestantes() {
        return -1;
    }
    default int getUsosRestantes() {
        return -1;
    }

    //duração de buffs comuns avança no fim do turno.
    default void aoFinalizarTurno(Ator dono) {
    }
    default void renovarDuracao(int turnos) {
    }

    // obrigatório
    boolean ativo(); 

    // quando entra no ator
    default void aoAplicar(Ator dono) {
    } 

    // quando sai do ator
    default void aoExpirar(Ator dono) {
    } 

    // todo início de turno do dono
    default void aoIniciarTurno(Ator dono) {
    }
    
    // dado extra por ataque
    default int bonusAoCausarDano() {
        return 0;
    } 
    
    default int bonusAoCausarDano(boolean critico) {
        return bonusAoCausarDano();
    }
    default TipoDano tipoDanoAdicional() {
        return null;
    }

    // somado no getCA()
    default int bonusCA() {
        return 0;
    } 
}
