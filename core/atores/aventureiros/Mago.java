package core.atores.aventureiros;

import core.atores.Jogador;
import core.carta.CatalogoCartas;
import core.stats.Atributo;
import core.stats.Atributos;

public final class Mago extends Jogador {
    public Mago() {
        super("Micael - O mago.", 10, new Atributos(8, 12, 12, 18, 14, 10));
        adicionarSalvaguarda(Atributo.INTELIGENCIA);
        adicionarSalvaguarda(Atributo.SABEDORIA);
        modificaRegra();
    }

    @Override
    public int getDadoDeVida() {
        return 6;
    }

    @Override
    public void modificaRegra() {
        // Armas (4)
        deck.adicionar(CatalogoCartas.CAJADO, 3);
        deck.adicionar(CatalogoCartas.ADAGA, 1);
        // Magias (16)
        deck.adicionar(CatalogoCartas.MISSEIS_MAGICOS, 4);
        deck.adicionar(CatalogoCartas.MAOS_FLAMEJANTES, 4);
        deck.adicionar(CatalogoCartas.FACA_DE_GELO, 3);
        deck.adicionar(CatalogoCartas.TROVAO, 3);
        deck.adicionar(CatalogoCartas.ARMADURA_ARCANA, 2);
        // Eventos (4)
        deck.adicionar(CatalogoCartas.ESTUDO_ARCANO, 2);
        deck.adicionar(CatalogoCartas.PROCURAR_NA_MOCHILA, 2);
        // Habilidades (2)
        // MESCLA: inclui Concentração da versão atual no deck.
        deck.adicionar(CatalogoCartas.RELEMBRAR, 1);
        deck.adicionar(CatalogoCartas.CONCENTRACAO, 1);
        // Itens (4)
        deck.adicionar(CatalogoCartas.GRIMORIO, 2);
        deck.adicionar(CatalogoCartas.POCAO_DE_CURA, 2);
    }

    @Override
    public void contarHistoria() {
        imprimirHistoria("Conjurador arcano frágil, mas com o maior potencial de dano. " + "Domina magias de fogo, gelo e raio, compra cartas para achar a magia certa " + "e causa dano em área.", "Estilo de baralho: magias de dano, ataques em área e compra de cartas.");
    }
}
