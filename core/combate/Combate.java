package core.combate;

import core.atores.Ator;
import core.atores.Heroi;
import core.atores.inimigos.Inimigo;
import core.carta.Carta;
import core.dado.Dados;
import core.excecoes.PAInsuficienteException;
import core.util.Entrada;
import java.util.ArrayList;
import java.util.List;

public class Combate {
    private static final int LIMITE_RODADAS = 100; //Acredite em mim, é necessário.

    private final List<Heroi> jogadores;
    private final Inimigo inimigo;
    private final boolean automatico; //Isso aqui é só pra fazer teste
    private List<Ator> ordem = new ArrayList<>();

    public Combate(List<? extends Heroi> jogadores, Inimigo inimigo, boolean automatico) {
        this.jogadores = List.copyOf(jogadores);
        this.inimigo = inimigo;
        this.automatico = automatico;
    }

    // Define a iniciativa pela Destreza e desempate por d20.
    public void rolarIniciativa() {
        List<Ator> participantes = new ArrayList<>(jogadoresVivos());   // quem caiu não rola iniciativa
        participantes.add(inimigo);
        ordem = Iniciativa.definirOrdem(participantes);
    }

    public List<Ator> getOrdem() { return List.copyOf(ordem); }
    public Inimigo getInimigo() { return inimigo; }

    public boolean terminou() {
        return !inimigo.estaVivo() || !algumJogadorVivo();
    }

    public boolean jogadoresVenceram() {
        return !inimigo.estaVivo();
    }

    // Buffs avançam pela duração, não são removidos todos de uma vez.
    public void iniciarTurnoDe(Ator ator) {
        // MESCLA: cada ator avança seus próprios buffs exatamente uma vez.
        if (!ator.estaVivo()) return;
        ator.iniciarTurno();
    }

    public boolean iniciar() {
        System.out.println("\n===== Combate contra " + inimigo.getNome() + " =====");
        rolarIniciativa();

        int rodada = 1;
        while (!terminou() && rodada <= LIMITE_RODADAS) {
            System.out.println("\n===== Rodada " + rodada + " =====");

            for (Ator ator : ordem) {
                if (terminou()) break;
                if (!ator.estaVivo()) continue;

                iniciarTurnoDe(ator);
                if (!ator.estaVivo() || terminou()) continue;
                if (ator instanceof Heroi) {
                    turnoDoJogador((Heroi) ator);
                } else {
                    turnoDoInimigo();
                }
                // ALTERAÇÃO: cada portador encerra seu próprio turno uma vez.
                ator.finalizarTurno();
            }
            rodada++;
        }

        for (Ator ator : ordem) ator.limparBuffs();
        if (!terminou()) System.out.println("Limite de rodadas atingido.");
        System.out.println(jogadoresVenceram()? "\n*** " + inimigo.getNome() + " foi derrotado! ***": "\n*** Os jogadores foram derrotados... ***");
        return jogadoresVenceram();
    }

    public void turnoDoInimigo() {
        System.out.println("\n--- Turno de " + inimigo.getNome() + " ---");
        inimigo.agir(jogadores);
    }

    public void turnoDoJogador(Heroi jogador) {
        // Recursos e buffs já foram processados por iniciarTurnoDe.
        System.out.println("\n--- Turno de " + jogador.getNome() + " ---");

        while (jogador.estaVivo() && inimigo.estaVivo()) {
            mostrarSituacao(jogador);

            if (jogador.getMao().estaVazia() && jogador.getDeck().estaVazio()) {
                if (jogador.getPA() < 1) break;
                if (!automatico) {
                    System.out.println(core.carta.DescricaoCarta.descrever(CatalogoReserva.ATAQUE, jogador));
                    if (Entrada.lerInteiro("1 - Ataque de reserva (1 PA), 0 - encerrar: ", 0, 1) == 0) break;
                }
                try { jogador.gastarPA(1); ResolvedorAcao.resolver(jogador, inimigo, CatalogoReserva.ATAQUE); }
                catch (PAInsuficienteException e) { break; }
                continue;
            }
            if (automatico) {
                if (!jogarCartaAutomatica(jogador)) break;
                continue;
            }

            List<Carta> mao = jogador.getMao().getCartas();
            if (mao.isEmpty()) {
                System.out.println("Sua mão está vazia.");
                break;
            }

            int escolha = Entrada.lerInteiro("Escolha uma carta (1-" + mao.size() + ") ou 0 para encerrar o turno: ", 0, mao.size());
            if (escolha == 0) break;

            Carta carta = mao.get(escolha - 1);
            Ator alvo = escolherAlvo(jogador, carta);

            try {
                jogador.pensarEstrategia(carta, alvo);
                jogador.aplicarEstrategia();
            } catch (PAInsuficienteException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void mostrarSituacao(Heroi jogador) {
        System.out.println();
        for (Heroi j : jogadores) {
            System.out.println((j == jogador ? "> " : "  ") + j.getNome() + " | PV " + j.getVida() + "/" + j.getVidaMaxima() + " | CA " + j.getCA() + (j.estaVivo() ? "" : " (caído)"));
        }
        System.out.println("  " + inimigo.getNome() + " | PV " + inimigo.getVida() + "/" + inimigo.getVidaMaxima() + " | CA " + inimigo.getCA());
        System.out.println("PA: " + jogador.getPA());
        for (Ator ator : ordem) for (core.efeitos.buffs.Buff buff : ator.getBuffs()) {
            String nome = buff instanceof core.efeitos.condicoes.Condicao c ? c.getNome() : buff.getClass().getSimpleName();
            System.out.println("  Buff de " + ator.getNome() + ": " + nome
                + (buff.getTurnosRestantes() >= 0 ? " | turnos: " + buff.getTurnosRestantes() : "")
                + (buff.getUsosRestantes() >= 0 ? " | usos: " + buff.getUsosRestantes() : ""));
        }

        List<Carta> mao = jogador.getMao().getCartas();
        for (int i = 0; i < mao.size(); i++) {
            Carta c = mao.get(i);
            System.out.println("  " + (i + 1) + ". " + c.getNome() + " (" + c.getCustoPA() + " PA, " + c.getTipoCarta() + ")");
            System.out.println("      " + core.carta.DescricaoCarta.descrever(c, jogador));
        }
    }

    private Ator escolherAlvo(Heroi usuario, Carta carta) {
        switch (carta.getTipoAlvo()) {
            case INIMIGO:
                return inimigo;
            case SI_MESMO:
                return usuario;
            default:
                return escolherAliado();
        }
    }

    private Ator escolherAliado() {
        List<Heroi> vivos = jogadoresVivos();
        if (vivos.size() == 1) return vivos.get(0);

        System.out.println("Em quem?");
        for (int i = 0; i < vivos.size(); i++) {
            Heroi j = vivos.get(i);
            System.out.println("  " + (i + 1) + ". " + j.getNome() + " (" + j.getVida() + "/" + j.getVidaMaxima() + " PV)");
        }
        int escolha = Entrada.lerInteiro("Alvo: ", 1, vivos.size());
        return vivos.get(escolha - 1);
    }

    //Isso aqui é pra teste
    private boolean jogarCartaAutomatica(Heroi jogador) {
        List<Carta> jogaveis = new ArrayList<>();
        for (Carta c : jogador.getMao().getCartas()) {
            if (c.getCustoPA() <= jogador.getPA()) jogaveis.add(c);
        }
        if (jogaveis.isEmpty()) return false;

        Carta carta = jogaveis.get(Dados.rolar(jogaveis.size()) - 1);
        Ator alvo;
        switch (carta.getTipoAlvo()) {
            case INIMIGO:
                alvo = inimigo;
                break;
            case SI_MESMO:
                alvo = jogador;
                break;
            default:
                alvo = aliadoMaisFerido();
        }

        try {
            jogador.pensarEstrategia(carta, alvo);
            jogador.aplicarEstrategia();
            return true;
        } catch (PAInsuficienteException e) {
            return false;
        }
    }

    private Heroi aliadoMaisFerido() {
        Heroi maisFerido = null;
        for (Heroi j : jogadoresVivos()) {
            if (maisFerido == null
                    || j.getVida() * maisFerido.getVidaMaxima() < maisFerido.getVida() * j.getVidaMaxima()) {
                maisFerido = j;
            }
        }
        return maisFerido;
    }

    private List<Heroi> jogadoresVivos() {
        List<Heroi> vivos = new ArrayList<>();
        for (Heroi j : jogadores) {
            if (j.estaVivo()) vivos.add(j);
        }
        return vivos;
    }

    private boolean algumJogadorVivo() {
        return !jogadoresVivos().isEmpty();
    }
}
