package core.carta;

import core.dado.Dados;
import java.util.ArrayList;
import java.util.List;

public class Cemiterio {
    private final List<Carta> cartas = new ArrayList<>();

    public void adicionar(Carta carta) {
        cartas.add(carta);
    }

    public Carta sortear() {
        if (cartas.isEmpty()) return null;
        return cartas.remove(Dados.rolar(cartas.size()) - 1);
    }

    public Carta sortear(TipoCarta tipo) {
        List<Carta> candidatas = new ArrayList<>();
        for (Carta c : cartas) {
            if (c.getTipoCarta() == tipo) candidatas.add(c);
        }
        if (candidatas.isEmpty()) return null;

        Carta escolhida = candidatas.get(Dados.rolar(candidatas.size()) - 1);
        cartas.remove(escolhida);
        return escolhida;
    }

    public List<Carta> retirarTodas() {
        List<Carta> todas = new ArrayList<>(cartas);
        cartas.clear();
        return todas;
    }

    public int tamanho() { 
        return cartas.size(); 
    }

    public List<Carta> getCartas() { 
        return List.copyOf(cartas); 
    }
}
