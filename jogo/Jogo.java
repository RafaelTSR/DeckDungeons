package jogo;

import core.atores.Jogador;
import core.dado.Dados;

import java.util.ArrayList;

//Contrato do fluxo de jogo usado pela implementação DeckDungeons.

public interface Jogo {
    ArrayList<Jogador> iniciarJogo();

    void jogarTurno(Jogador jogador);

    boolean jogoAcabou();

    //Numero aleatorio utilizando os dados
    static int criarNumeroAleatorio(int lados) {
        return Dados.rolar(lados);
    }
}
