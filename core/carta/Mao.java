package core.carta;

import java.util.ArrayList;
import java.util.List;

public class Mao {
    private static final int LIMITE = 7; // Limite de cartas na mão
    private final List<Carta> mao = new ArrayList<>(); 

    // Função para completar a mão ate ficar completa (adicionar no unicio de carda turno)
    public void completar(Deck deck){
        while (mao.size() < LIMITE && !deck.estaVazio()){
            mao.add(deck.comprar());
        }
    }

    // MESCLA: compras adicionais respeitam o limite de cinco.
    public boolean comprar(Deck deck) { 
        if (mao.size() >= LIMITE || deck.estaVazio()) return false; 
        return adicionar(deck.comprar()); 
    
    }

    //
    public void comprar(Deck deck, int quantidade) { 
        for(int i=0;i<quantidade;i++) {
            if (!comprar(deck)) break;
        }
    }

    //
    public boolean adicionar(Carta carta) { 
        java.util.Objects.requireNonNull(carta); 
        if (mao.size() >= LIMITE) return false; return mao.add(carta); 
    
    }
    public List<Carta> retirarTodas() { 
        List<Carta> copia = List.copyOf(mao); 
        mao.clear(); 
        return copia; 
    }

    //Remove da mão
    public boolean usar(Carta carta){
        return mao.remove(carta);
    }

    //Verifica se ta vazia
    public boolean estaVazia(){
        return mao.isEmpty();
    }

    public Carta get(int indice){
        return mao.get(indice);
    }

    public int tamanho() { return mao.size(); } // Retorna Tamano da mão

    public List<Carta> getCartas() {
        return List.copyOf(mao);   // cópia: ninguém mexe na mão por fora
    }
}
