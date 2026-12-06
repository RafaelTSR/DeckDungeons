package core.atores;

import core.carta.Carta;
import core.carta.Cemiterio;
import core.carta.Deck;
import core.carta.Mao;
import core.carta.TipoCarta;
import core.excecoes.PAInsuficienteException;
import core.stats.Atributo;
import core.stats.Atributos;
import core.util.Som;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Deque;
import java.util.Set;

/**
 * Acrescenta ao Ator os recursos do personagem jogável: deck, mão, cemitério, PA, XP e recompensas temporárias.
 */
public abstract class Heroi extends Ator {
    public static final int PA_INICIAL = 5;
    public static final int PA_POR_TURNO = 5;
    public static final int PA_MAXIMO = 10;
    // A compra inicial é uma regra separada do limite de 7 da mão.
    private static final int CARTAS_MAO_INICIAL = 5;

    //XP necessário para ALCANÇAR cada nível, pela tabela de D&D (indice 1 = nível 2).
    private static final int[] XP_PARA_NIVEL = {0, 300, 900, 2700, 6500, 14000, 23000, 34000,
            48000, 64000, 85000, 100000, 120000, 140000, 165000, 195000, 225000, 265000, 305000, 355000};

    //Personagens já escolhidos (compartilhado por todos os jogadores).
    private static final Set<Integer> personagensEscolhidos = new HashSet<>();

    protected final Deck deck = new Deck();
    protected final Mao mao = new Mao();
    protected final Cemiterio cemiterio = new Cemiterio();
    // MESCLA: recompensas de eventos são temporárias; não aumentam o deck permanente.
    private final List<Carta> recompensasNaMao = new ArrayList<>();
    private final Deque<Carta> recompensasPendentes = new ArrayDeque<>();
    private int pa = PA_INICIAL;
    private boolean primeiroTurno = true;
    private int xp = 0;
    private int nivel = 1;

    private Carta cartaPlanejada;
    private Ator alvoPlanejado;

    public Heroi(String nome, int vida, Atributos atributos) {
        super(nome, vida, atributos);
    }

    // HashSet.add retorna false se o ID já estava registrado; impede repetir a escolha.
    public static boolean setPersonagem(int idPersonagem) {
        return personagensEscolhidos.add(idPersonagem);
    }

    //Libera todos os personagens (usado ao começar um novo jogo).
    public static void limparEscolhas() {
        personagensEscolhidos.clear();
    }

    public abstract int getDadoDeVida();

    public abstract void modificaRegra();

    public abstract void contarHistoria();

    protected void imprimirHistoria(String descricao, String regraModificada) {
        System.out.println("Nome: " + getNome());
        System.out.println("Descrição: " + descricao);
        System.out.println("Regra modificada: " + regraModificada);
    }

    // Guarda a carta e o alvo selecionados para a etapa de execução.
    public void pensarEstrategia(Carta carta, Ator alvo) {
        this.cartaPlanejada = carta;
        this.alvoPlanejado = alvo;
    }

    // Recupera e limpa a escolha pendente, depois chama jogarCarta.
    public void aplicarEstrategia() throws PAInsuficienteException {
        if (cartaPlanejada == null) {
            throw new IllegalStateException("Nenhuma estratégia foi definida.");
        }
        Carta carta = cartaPlanejada;
        Ator alvo = alvoPlanejado;
        cartaPlanejada = null;
        alvoPlanejado = null;
        jogarCarta(carta, alvo);
    }

    // XP acumulado é comparado aos limites da tabela; uma recompensa pode subir vários níveis.
    public void ganharXP(int quantidade) {
        if (quantidade < 0)
            throw new IllegalArgumentException("XP negativo");
        xp += quantidade;
        System.out.println(getNome() + " ganha " + quantidade + " XP (total: " + xp + ")");
        while (nivel < XP_PARA_NIVEL.length && xp >= XP_PARA_NIVEL[nivel]) {
            subirDeNivel();
        }
    }

    //Por enquanto subir de nível só aumenta a vida

    // Aumenta o nível e a vida máxima pelo valor de getDadoDeVida mais CON, com mínimo de um. Não rola dado aqui.
    private void subirDeNivel() {
        nivel++;
        int ganho = Math.max(1, getDadoDeVida() + getAtributos().modificador(Atributo.CONSTITUICAO));
        aumentarVidaMaxima(ganho);
        System.out.println("*** " + getNome() + " subiu para o nível " + nivel + "! +"
                + ganho + " PV (" + getVida() + "/" + getVidaMaxima() + ") ***");
        Som.nivelNovo();
    }

    // Compra a quantidade inicial definida nesta classe (atualmente 5), sujeita ao limite da mão.
    public void comprarMaoInicial() {
        mao.comprar(deck, CARTAS_MAO_INICIAL);
    }

    // MESCLA: ciclo do ator antes dos recursos.

    // Processa Ator primeiro; se sobreviver, recupera PA (exceto no primeiro turno), entrega recompensas e
    // completa a mão.
    @Override
    public void iniciarTurno() {
        super.iniciarTurno();
        if (!estaVivo())
            return;
        if (primeiroTurno) {
            primeiroTurno = false;
        } else {
            pa = Math.min(PA_MAXIMO, pa + PA_POR_TURNO);
        }
        entregarRecompensasPendentes();
        mao.completar(deck);
    }

    // Valida custo e saldo antes de descontar PA.
    public void gastarPA(int custo) throws PAInsuficienteException {
        if (custo < 0)
            throw new IllegalArgumentException("Custo negativo");
        if (custo > pa) {
            throw new PAInsuficienteException(custo, pa);
        }
        pa -= custo;
    }

    // Valida a mão e alvo, gasta PA, retira a carta, resolve a ação e envia a carta permanente ao cemitério
    // mesmo se errar.
    public void jogarCarta(Carta carta, Ator alvo) throws PAInsuficienteException {
        if (!mao.getCartas().contains(carta)) {
            throw new IllegalArgumentException("A carta " + carta.getNome() + " não está na mão.");
        }
        core.combate.ResolvedorAcao.validar(this, alvo, carta);
        gastarPA(carta.getCustoPA());
        mao.usar(carta);
        // Cópias da mesma definição são equivalentes: prioriza gastar a recompensa.
        boolean temporaria = recompensasNaMao.remove(carta);
        core.combate.ResolvedorAcao.resolver(this, alvo, carta);

        // MESCLA: regra da base/GDD: nenhuma carta volta automaticamente.
        if (!temporaria)
            cemiterio.adicionar(carta);
    }

    // Compra uma quantidade específica de cartas, sem necessariamente completar a mão.
    public void comprarCartas(int quantidade) {
        mao.comprar(deck, quantidade);
    }

    // Sorteia uma magia do cemitério e a devolve ao deck, não diretamente à mão.
    public void relembrarMagia() {
        Carta c = cemiterio.sortear(TipoCarta.MAGIA);
        if (c == null) {
            System.out.println(getNome() + ": não há magias no cemitério.");
            return;
        }
        deck.devolver(c);
        System.out.println(getNome() + " relembra " + c.getNome() + " (volta ao baralho).");
    }

    // Cura 1/5 da vida máxima (mínimo 1) e recupera até seis cartas usadas, se estiver vivo.
    public void descansoCurto() {
        int cura = Math.max(1, getVidaMaxima() / 5);
        if (!estaVivo())
            return;
        curar(cura);

        int devolvidas = 0;
        for (int i = 0; i < 6; i++) {
            Carta c = cemiterio.sortear();
            if (c == null)
                break;
            deck.devolver(c);
            devolvidas++;
        }
        System.out.println(getNome() + " descansa: +" + cura + " PV e " + devolvidas + " cartas voltam ao baralho ("
                + getVida() + "/" + getVidaMaxima() + " PV).");
    }

    // Recompensa de evento: consumível temporário, fora das 30 cartas permanentes.
    // Retorna true se entrou na mão; false se ficou aguardando espaço no próximo turno.

    // Recompensa temporária entra na mão se houver espaço; caso contrário fica na fila.
    public boolean receberCarta(Carta carta) {
        java.util.Objects.requireNonNull(carta, "carta");
        if (mao.adicionar(carta)) {
            recompensasNaMao.add(carta);
            return true;
        }
        recompensasPendentes.addLast(carta);
        return false;
    }

    // peekFirst consulta sem retirar; removeFirst retira apenas depois de a mão aceitar a carta.
    private void entregarRecompensasPendentes() {
        while (!recompensasPendentes.isEmpty() && mao.adicionar(recompensasPendentes.peekFirst())) {
            recompensasNaMao.add(recompensasPendentes.removeFirst());
        }
    }

    public int getRecompensasNaMao() {
        return recompensasNaMao.size();
    }

    public int getRecompensasPendentes() {
        return recompensasPendentes.size();
    }

    // Limpa buffs, restaura PA e vida, devolve cartas permanentes e compra a mão inicial.
    public void fimDoAndar() {
        limparBuffs();
        pa = PA_INICIAL;
        primeiroTurno = true;
        restaurarVida();
        devolverTudoAoBaralho();
        comprarMaoInicial();
    }

    // Move mão e cemitério para o deck, descartando recompensas temporárias e pendentes.
    public void devolverTudoAoBaralho() {
        for (Carta c : mao.retirarTodas())
            if (!recompensasNaMao.remove(c))
                deck.devolver(c);
        recompensasNaMao.clear();
        recompensasPendentes.clear();
        for (Carta c : cemiterio.retirarTodas())
            deck.devolver(c);
    }

    public int getPA() {
        return pa;
    }

    public int getXp() {
        return xp;
    }

    public int getNivel() {
        return nivel;
    }

    public Deck getDeck() {
        return deck;
    }

    public Mao getMao() {
        return mao;
    }

    public Cemiterio getCemiterio() {
        return cemiterio;
    }
}
