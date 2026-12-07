package core.andar;

import core.atores.Heroi;
import core.carta.Carta;
import core.dado.Dados;
import core.dado.ModoRolagem;
import core.dado.Resultado;
import core.dado.Teste;
import core.stats.Atributo;
import core.util.Entrada;

import java.util.ArrayList;
import java.util.List;

// Sala 8: o Corredor das Armadilhas de Arthur.
// Cada jogador escolhe um caminho, rola d20 + modificador do atributo e compara com a CD.
public class EventoArmadilhas {

    private static class Caminho {
        final String nome;
        final Atributo atributo;
        final int cd;
        final boolean temRecompensa;

        Caminho(String nome, Atributo atributo, int cd, boolean temRecompensa) {
            this.nome = nome;
            this.atributo = atributo;
            this.cd = cd;
            this.temRecompensa = temRecompensa;
        }
    }

    private final List<Caminho> caminhos = new ArrayList<>();

    public EventoArmadilhas() {
        caminhos.add(new Caminho("Equilibrar-se nas vigas", Atributo.DESTREZA, 12, false));
        caminhos.add(new Caminho("Ler o padrão das armadilhas", Atributo.SABEDORIA, 12, false));
        caminhos.add(new Caminho("Arrombar a porta de pedra", Atributo.FORCA, 14, true));
        caminhos.add(new Caminho("Decifrar o mecanismo de runas", Atributo.INTELIGENCIA, 14, true));
    }

    // Cada jogador vivo enfrenta o corredor. "automatico" escolhe o caminho sozinho (testes).
    public void executar(List<? extends Heroi> jogadores, boolean automatico) {
        System.out.println("\nOs goblins armaram o corredor que leva ao trono de Arthur:");
        System.out.println("pisos falsos, lâminas e uma porta de pedra selada.");

        for (Heroi jogador : jogadores) {
            if (!jogador.estaVivo()) 
                continue;   // quem caiu não participa
            tentar(jogador, automatico);
        }
    }

    private void tentar(Heroi jogador, boolean automatico) {
        System.out.println("\n--- " + jogador.getNome() + " ---");

        int escolha;
        if (automatico) {
            escolha = Dados.rolar(caminhos.size());
        } else {
            for (int i = 0; i < caminhos.size(); i++) {
                Caminho c = caminhos.get(i);
                int mod = jogador.getAtributos().modificador(c.atributo);
                System.out.println("  " + (i + 1) + ". " + c.nome + " (" + c.atributo + ", CD " + c.cd
                        + ") | seu bônus: " + (mod >= 0 ? "+" : "") + mod
                        + (c.temRecompensa ? " | recompensa: um baú com uma Poção de Cura" : ""));
            }
            escolha = Entrada.lerInteiro("Escolha o caminho (1-" + caminhos.size() + "): ", 1, caminhos.size());
        }

        executarEscolha(jogador, escolha - 1);
    }

    /** Consulta as opções sem realizar rolagens nem alterar o jogador. */
    public List<String> opcoes(Heroi jogador) {
        List<String> opcoes = new ArrayList<>();
        for (Caminho c : caminhos) {
            opcoes.add(c.nome + " | " + c.atributo + " CD " + c.cd
                    + " | bônus " + jogador.getAtributos().modificador(c.atributo)
                    + (c.temRecompensa ? " | baú" : ""));
        }
        return List.copyOf(opcoes);
    }

    /** Executa a escolha (índice a partir de zero), tanto no terminal quanto na interface. */
    public void executarEscolha(Heroi jogador, int indice) {
        if (!jogador.estaVivo()) throw new IllegalArgumentException("Herói caído");
        Caminho caminho = caminhos.get(indice);
        int mod = jogador.getAtributos().modificador(caminho.atributo);
        Resultado resultado = new Resultado(Teste.rolarD20(ModoRolagem.NORMAL), mod, caminho.cd);
        System.out.println(jogador.getNome() + " tenta \"" + caminho.nome + "\" -> " + resultado);

        if (resultado.isSucesso()) {
            System.out.println("  Passou pelo corredor!");
            if (caminho.temRecompensa) {
                System.out.println("  No fim do corredor havia um baú!");
                Carta tesouro = Bau.criar(3).abrir(2);   // baú dentro de baú (recursão)
                if (jogador.receberCarta(tesouro)) System.out.println("  " + tesouro.getNome() + " recebido na mão (recompensa temporária).");
                else System.out.println("  Mão cheia; recompensa guardada para o próximo turno.");
            }
        } else {
            int dano = Dados.rolar(6);
            jogador.receberDano(dano);
            System.out.println("  Caiu numa armadilha! " + dano + " de dano ("
                    + jogador.getVida() + "/" + jogador.getVidaMaxima() + " PV)");
            if (!jogador.estaVivo()) {
                System.out.println("  " + jogador.getNome() + " caiu...");
            }
        }
    }
}
