package jogo;

import core.andar.Andar;
import core.andar.EventoArmadilhas;
import core.andar.Sala;
import core.andar.TipoSala;
import core.atores.Ator;
import core.atores.Jogador;
import core.atores.aventureiros.Clerigo;
import core.atores.aventureiros.Guerreiro;
import core.atores.aventureiros.Mago;
import core.combate.Combate;
import core.util.Entrada;
import core.util.Ranking;
import core.util.Som;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordena seleção de personagens, salas, recompensas, XP e resultado da campanha.
 */
public class DeckDungeons implements Jogo {
    private static final int NUMERO_DE_JOGADORES = 2;
    private static final int NUMERO_DE_PERSONAGENS = 3; //Tem que lembrar de mudar se adicionar mais personagens

    private ArrayList<Jogador> jogadores = new ArrayList<>();
    private Combate combate;
    private int salaAtual = 0;
    private boolean andarConcluido = false;

    @Override
    public ArrayList<Jogador> iniciarJogo() {
        System.out.println("        DECK DUNGEONS");
        System.out.println("==============================");
        System.out.println("Bem-vindos, aventureiros! Dois jogadores, uma masmorra.");
        System.out.println();
        System.out.println("REGRAS:");
        System.out.println("- Vocês atravessam as 10 salas do andar 1 juntos, em turnos.");
        System.out.println("- A ordem de ação vem de Destreza (desempate por d20), a cada sala.");
        System.out.println("- Cada carta custa pontos de ação (PA): 5 no início, +5 por turno, máximo 10.");
        System.out.println("- Ataques rolam d20 + modificador contra CA; algumas magias exigem salvaguarda.");
        System.out.println("- Todas as cartas usadas vão para o cemitério.");
        System.out.println("- Derrotar monstros dá XP e sobe o nível (mais vida).");
        System.out.println("- Depois do mini Boss (sala 5) há um descanso curto. O Boss está na sala 10.");
        System.out.println("- Se os dois jogadores caírem, é game over.");
        System.out.println();
        System.out.println("PERSONAGENS:");

        for (int id = 1; id <= NUMERO_DE_PERSONAGENS; id++) {
            System.out.println("\n[" + id + "]");
            criarPersonagem(id).contarHistoria();
        }

        Jogador.limparEscolhas();
        ArrayList<Jogador> escolhidos = new ArrayList<>();
        for (int n = 1; n <= NUMERO_DE_JOGADORES; n++) {
            Jogador escolhido = null;
            while (escolhido == null) {
                int id = Entrada.lerInteiro("\nJogador " + n + ", escolha seu personagem (1-"
                        + NUMERO_DE_PERSONAGENS + "): ", 1, NUMERO_DE_PERSONAGENS);
                if (Jogador.setPersonagem(id)) {
                    escolhido = criarPersonagem(id);
                } else {
                    System.out.println("Esse personagem já foi escolhido. Escolha outro.");
                }
            }
            System.out.println("Jogador " + n + " será " + escolhido.getNome());
            escolhidos.add(escolhido);
        }
        return escolhidos;
    }

    @Override
    public void jogarTurno(Jogador jogador) {
        combate.iniciarTurnoDe(jogador);
        if (jogador.estaVivo() && !combate.terminou())
            combate.turnoDoJogador(jogador);
    }

    //Tem que mexer quando fizer mais andares
    @Override
    public boolean jogoAcabou() {
        return andarConcluido || todosCaidos();
    }

    // MESCLA: modo de teste sem entrada interativa.
    public void jogarAutomatico() {
        jogadores = new ArrayList<>(List.of(new Guerreiro(), new Clerigo()));
        salaAtual = 0;
        andarConcluido = false;
        for (Jogador j : jogadores)
            j.comprarMaoInicial();
        jogarAndar(Andar.andar1(), true, 1);
        finalizar();
    }

    public void jogar() {
        jogar(1);
    }

    public void jogar(int salaInicial) {
        jogadores = iniciarJogo();
        for (Jogador j : jogadores) {
            j.comprarMaoInicial();
        }

        jogarAndar(Andar.andar1(), false, salaInicial);
        finalizar();
    }

    public void jogarAndar(Andar andar, boolean automatico) {
        jogarAndar(andar, automatico, 1);
    }

    public void jogarAndar(Andar andar, boolean automatico, int salaInicial) {
        List<Sala> salas = andar.getSalas();

        for (Sala sala : salas) {
            if (sala.getNumero() < salaInicial)
                continue;
            if (jogoAcabou())
                break;
            salaAtual = sala.getNumero();
            System.out.println("\n##############################");
            System.out.println("   SALA " + sala.getNumero() + " de " + andar.getTotalDeSalas()
                    + (sala.getTipo() == TipoSala.MINI_BOSS ? "  (MINI BOSS)" : "") + (sala.getTipo() == TipoSala.BOSS ? "  (BOSS)" : ""));
            System.out.println("##############################");

            if (sala.getTipo() == TipoSala.EVENTO) {
                new EventoArmadilhas().executar(jogadores, automatico);
                continue;
            }

            boolean venceram = jogarSalaDeCombate(sala, automatico);
            if (!venceram)
                break;

            if (sala.getTipo() == TipoSala.MINI_BOSS) {
                descansoCurto();
            }
            if (sala.getTipo() == TipoSala.BOSS) {
                fimDoAndar();
                andarConcluido = true;
            }
        }
    }

    //Turnos
    private boolean jogarSalaDeCombate(Sala sala, boolean automatico) {
        combate = new Combate(jogadores, sala.getInimigo(), automatico);
        // MESCLA: uma única implementação do laço de combate, inclusive limite de rodadas.
        if (combate.iniciar()) {
            distribuirXP(sala.getInimigo().getXp());
            return true;
        }
        return false;
    }

    //Decidir se ganha xp estando morto ou não
    private void distribuirXP(int xp) {
        for (Jogador j : jogadores) {
            j.ganharXP(xp);
        }
    }

    //Tem que depois fazer retornar quem esta morto
    private void descansoCurto() {
        System.out.println("\n--- Descanso curto ---");
        for (Jogador j : jogadores) {
            if (j.estaVivo()) {
                j.descansoCurto();
            }
        }
    }

    //Vida cheia, quem caiu revive, e todos compram uma nova mão.
    private void fimDoAndar() {
        System.out.println("\n--- Fim do andar ---");
        System.out.println("Os aventureiros recuperam as forças: vida cheia, e quem tinha caído se levanta.");
        for (Jogador j : jogadores) {
            j.fimDoAndar();
        }
    }

    //Pontuação por dano e cura e outras coisas
    public Jogador pontuacao() {
        System.out.println("\n--- Pontuação ---");
        Jogador lider = null;
        boolean empate = false;
        for (Jogador j : jogadores) {
            System.out.println(j.getNome() + ": " + j.getPontos() + " pontos (dano " + j.getDanoCausado()
                    + " + cura " + j.getCuraFeita() + ")");
            if (lider == null || j.getPontos() > lider.getPontos()) {
                lider = j;
                empate = false;
            } else if (j.getPontos() == lider.getPontos()) {
                empate = true;
            }
        }
        return empate ? null : lider;
    }

    public void finalizar() {
        System.out.println("\n==============================");
        System.out.println("         FIM DE JOGO");
        System.out.println("==============================");

        if (andarConcluido) {
            System.out.println("VITÓRIA! A dupla venceu Arthur, Rei dos Goblinoides, e conquistou o andar 1!");
            Som.vitoria(); //Tem que mexer depois para tocar a música de vitória do jogo
        } else {
            System.out.println("DERROTA... A dupla não concluiu a sala " + salaAtual + ".");
            Som.derrota(); //Tem que mexer depois para tocar a música de derrota do jogo (Duh)
        }

        System.out.println();
        for (Jogador j : jogadores) {
            System.out.println(j.getNome() + " | nível " + j.getNivel() + " | XP " + j.getXp()
                    + " | PV " + j.getVida() + "/" + j.getVidaMaxima());
        }

        Jogador destaque = pontuacao();
        if (destaque == null) {
            System.out.println("\nTerminou empatado na pontuação!");
        } else {
            System.out.println("\nDestaque da dupla: " + destaque.getNome());
        }

        //Histórico em arquivo + ranking dos melhores resultados.
        for (Jogador j : jogadores) {
            Ranking.registrar(j.getNome(), j.getPontos(), andarConcluido, salaAtual);
        }
        Ranking.mostrarTop(5);
    }

    private boolean todosCaidos() {
        if (jogadores.isEmpty())
            return false;
        for (Jogador j : jogadores) {
            if (j.estaVivo())
                return false;
        }
        return true;
    }

    private Jogador criarPersonagem(int id) {
        switch (id) {
            case 1:
                return new Guerreiro();
            case 2:
                return new Mago();
            default:
                return new Clerigo();
        }
    }
}
