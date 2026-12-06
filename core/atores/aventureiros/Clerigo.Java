package core.atores.aventureiros;

import core.atores.Jogador;
import core.carta.CatalogoCartas;
import core.stats.Atributo;
import core.stats.Atributos;

//Personagem jogável focado em Sabedoria, Cura e Proteção
public final class Clerigo extends Jogador {
    public Clerigo() {
        super("Pedro - O curandeiro", 12, new Atributos(12, 10, 12, 10, 18, 12));
        adicionarSalvaguarda(Atributo.SABEDORIA);
        adicionarSalvaguarda(Atributo.CARISMA);
        modificaRegra();
    }

    @Override
    public int getDadoDeVida() {
        return 8;
    }

    @Override
    public void modificaRegra() {
        // Armas (8)
        deck.adicionar(CatalogoCartas.MACA, 4);
        deck.adicionar(CatalogoCartas.SIMBOLO_SAGRADO, 4);
        // Magias (14)
        deck.adicionar(CatalogoCartas.INFLIGIR_FERIMENTOS, 2);
        deck.adicionar(CatalogoCartas.RAIO_GUIADOR, 2);
        deck.adicionar(CatalogoCartas.CURAR_FERIMENTOS, 3);
        deck.adicionar(CatalogoCartas.PALAVRA_CURATIVA, 3);
        deck.adicionar(CatalogoCartas.BENCAO, 2);
        deck.adicionar(CatalogoCartas.ESCUDO_DA_FE, 2);
        // Eventos (4)
        deck.adicionar(CatalogoCartas.PROCURAR_NA_MOCHILA, 2);
        deck.adicionar(CatalogoCartas.ORACAO_DIVINA, 2);
        // Habilidades (2)
        deck.adicionar(CatalogoCartas.LABAREDA_PROTETORA, 2);
        // Itens (2)
        deck.adicionar(CatalogoCartas.POCAO_DE_CURA, 2);
    }

    @Override
    public void contarHistoria() {
        imprimirHistoria("Suporte divino que cura, protege e fortalece o aliado, sem abrir mão de magias " + "ofensivas sagradas e necróticas. Seus poderes vêm da Sabedoria.", "Estilo de baralho: cura, proteção e reforço do aliado.");
    }
}
