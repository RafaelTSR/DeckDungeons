package ui.controladores;

import core.andar.*;
import core.atores.*;
import core.carta.Carta;
import core.combate.*;
import core.excecoes.PAInsuficienteException;
import java.util.ArrayList;
import java.util.List;

/** Controla a partida em passos: não usa JavaFX, Scanner ou esperas de animação. */
public final class ControladorCombate {
    public enum Estado {
        HEROI, INIMIGO, EVENTO, SALA_CONCLUIDA, VITORIA, DERROTA
    }

    private final List<Heroi> equipe;
    private final List<Sala> salas = Andar.andar1().getSalas();
    private int indiceSala = -1;
    private int indiceTurno;
    private int rodada;
    private int indiceEvento;
    private Combate combate;
    private Ator atual;
    private Estado estado;
    private EventoArmadilhas evento;

    public ControladorCombate(List<Heroi> equipe) {
        if (equipe.size() != 2 || equipe.get(0) == equipe.get(1)) {
            throw new IllegalArgumentException("Escolha dois heróis distintos");
        }
        this.equipe = List.copyOf(equipe);
        for (Heroi h : equipe) h.comprarMaoInicial();
    }

    public List<Heroi> equipe() { return equipe; }
    public Sala sala() { return salas.get(indiceSala); }
    public Ator atual() { return atual; }
    public Estado estado() { return estado; }
    public int rodada() { return rodada; }
    public int totalSalas() { return salas.size(); }

    /** Abre a sala inicial ou avança após concluir a anterior. */
    public void proximaSala() {
        if (indiceSala >= 0 && estado != Estado.SALA_CONCLUIDA) {
            throw new IllegalStateException("Sala ainda não concluída");
        }
        indiceSala++;
        atual = null;
        rodada = 1;
        indiceTurno = 0;
        if (sala().getTipo() == TipoSala.EVENTO) {
            combate = null;
            evento = new EventoArmadilhas();
            indiceEvento = 0;
            avancarEvento();
            return;
        }
        combate = new Combate(equipe, sala().getInimigo(), false);
        combate.rolarIniciativa();
        abrirTurno();
    }

    // Avança até encontrar um participante vivo, ou terminar a batalha.
    // O while não espera entrada: somente pula mortos e prepara o próximo turno.
    private void abrirTurno() {
        while (true) {
            if (verificarFim()) return;
            if (indiceTurno >= combate.getOrdem().size()) {
                indiceTurno = 0;
                rodada++;
            }
            if (rodada > 100) {
                encerrar(false);
                return;
            }
            atual = combate.getOrdem().get(indiceTurno);
            if (!atual.estaVivo()) {
                indiceTurno++;
                continue;
            }
            // O núcleo processa PA, compra e dano contínuo.
            combate.iniciarTurnoDe(atual);
            if (verificarFim()) return;
            if (!atual.estaVivo()) {
                indiceTurno++;
                continue;
            }
            estado = atual instanceof Heroi ? Estado.HEROI : Estado.INIMIGO;
            return;
        }
    }

    /** Retorna a mão real, ou o ataque de reserva quando não há mais cartas. */
    public List<Carta> cartas() {
        if (estado != Estado.HEROI) return List.of();
        Heroi h = (Heroi) atual;
        if (h.getMao().estaVazia() && h.getDeck().estaVazio()) {
            return List.of(CatalogoReserva.ATAQUE);
        }
        return h.getMao().getCartas();
    }

    /** Consulta o resolvedor original para encontrar os alvos permitidos. */
    public List<Ator> alvos(Carta carta) {
        if (estado != Estado.HEROI || !cartas().contains(carta)) return List.of();
        List<Ator> candidatos = new ArrayList<>(equipe);
        candidatos.add(sala().getInimigo());
        List<Ator> validos = new ArrayList<>();
        for (Ator candidato : candidatos) {
            try {
                ResolvedorAcao.validar(atual, candidato, carta);
                validos.add(candidato);
            } catch (IllegalArgumentException ignorado) {
                // Um alvo inválido não deve aparecer destacado na tela.
            }
        }
        return List.copyOf(validos);
    }

    /** Executa uma ação escolhida pelo jogador, sem fechar seu turno automaticamente. */
    public void jogar(Carta carta, Ator alvo) throws PAInsuficienteException {
        if (!alvos(carta).contains(alvo)) throw new IllegalArgumentException("Carta ou alvo inválido");
        Heroi h = (Heroi) atual;
        if (carta == CatalogoReserva.ATAQUE) {
            h.gastarPA(carta.getCustoPA());
            ResolvedorAcao.resolver(h, alvo, carta);
        } else {
            h.jogarCarta(carta, alvo);
        }
        // Assim como no terminal, o último turno também é finalizado antes da limpeza.
        if (combate.terminou()) {
            atual.finalizarTurno();
            verificarFim();
        }
    }

    public void finalizarHeroi() {
        if (estado != Estado.HEROI) throw new IllegalStateException("Não é o turno do herói");
        finalizarTurno();
    }

    public void executarInimigo() {
        if (estado != Estado.INIMIGO) throw new IllegalStateException("Não é o turno do inimigo");
        combate.turnoDoInimigo();
        finalizarTurno();
    }

    private void finalizarTurno() {
        atual.finalizarTurno();
        indiceTurno++;
        abrirTurno();
    }

    private boolean verificarFim() {
        if (!combate.terminou()) return false;
        encerrar(combate.jogadoresVenceram());
        return true;
    }

    // Reutiliza a progressão existente em DeckDungeons, sem recalcular recompensas.
    private void encerrar(boolean venceu) {
        for (Heroi h : equipe) h.limparBuffs();
        sala().getInimigo().limparBuffs();
        atual = null;
        if (!venceu) {
            estado = Estado.DERROTA;
            return;
        }
        for (Heroi h : equipe) h.ganharXP(sala().getInimigo().getXp());
        if (sala().getTipo() == TipoSala.MINI_BOSS) {
            for (Heroi h : equipe) if (h.estaVivo()) h.descansoCurto();
        }
        if (sala().getTipo() == TipoSala.BOSS) {
            for (Heroi h : equipe) h.fimDoAndar();
            estado = Estado.VITORIA;
        } else {
            estado = Estado.SALA_CONCLUIDA;
        }
    }

    public List<String> caminhos() {
        return estado == Estado.EVENTO ? evento.opcoes((Heroi) atual) : List.of();
    }

    public void escolherCaminho(int indice) {
        if (estado != Estado.EVENTO) throw new IllegalStateException("Nenhum evento em andamento");
        evento.executarEscolha((Heroi) atual, indice);
        indiceEvento++;
        avancarEvento();
    }

    // Cada herói vivo escolhe um caminho uma vez.
    private void avancarEvento() {
        while (indiceEvento < equipe.size() && !equipe.get(indiceEvento).estaVivo()) indiceEvento++;
        if (indiceEvento < equipe.size()) {
            atual = equipe.get(indiceEvento);
            estado = Estado.EVENTO;
        } else {
            atual = null;
            estado = equipe.stream().anyMatch(Ator::estaVivo) ? Estado.SALA_CONCLUIDA : Estado.DERROTA;
        }
    }
}
