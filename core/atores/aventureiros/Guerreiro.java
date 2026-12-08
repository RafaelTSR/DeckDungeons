
package core.atores.aventureiros;

import core.atores.Jogador;
import core.carta.CatalogoCartas;
import core.stats.Atributo;
import core.stats.Atributos;

public final class Guerreiro extends Jogador {

    public Guerreiro() {
        super("Gabriel, O Guerreiro.", 16, new Atributos(18, 12, 16, 8, 12, 8));

        adicionarSalvaguarda(Atributo.FORCA);
        adicionarSalvaguarda(Atributo.CONSTITUICAO);

        modificaRegra();
    }

    @Override
    public int getCABase() {
        return 16;
    }

    @Override
    public int getDadoDeVida() {
        return 10;
    }

    @Override
    public void modificaRegra() {
        // Armas (12)
        deck.adicionar(CatalogoCartas.ESPADA_LONGA, 4);
        deck.adicionar(CatalogoCartas.MACHADO_GRANDE, 3);
        deck.adicionar(CatalogoCartas.ALABARDA_GRANDE, 3);
        deck.adicionar(CatalogoCartas.ESCUDO, 2);

        // Técnicas (8)
        deck.adicionar(CatalogoCartas.CORTE_PODEROSO, 4);
        deck.adicionar(CatalogoCartas.EXECUCAO, 3);
        deck.adicionar(CatalogoCartas.FERROADA_DUPLA, 1);

        // Eventos (4)
        deck.adicionar(CatalogoCartas.PREPARO_PARA_O_COMBATE, 2);
        deck.adicionar(CatalogoCartas.PROCURAR_NA_MOCHILA, 2);

        // Itens (2)
        deck.adicionar(CatalogoCartas.POCAO_DE_CURA, 2);

        // Habilidades (4)
        deck.adicionar(CatalogoCartas.PROTETOR, 1);
        deck.adicionar(CatalogoCartas.POSTURA_DEFENSIVA, 1);
        deck.adicionar(CatalogoCartas.RECUPERAR_FOLEGO, 1);
        deck.adicionar(CatalogoCartas.SEGUNDA_FOLEGO, 1);
    }

    @Override
    public void contarHistoria() {
        imprimirHistoria(
                "Combatente de linha de frente, especializado em armas pesadas e técnicas de combate. "
                + "É o mais resistente do grupo, com a maior vida, "
                + "e consegue proteger o aliado e recuperar o fôlego durante a luta.",
                "Estilo de baralho: armas pesadas e técnicas físicas, com proteção para o grupo."
        );
    }
}
