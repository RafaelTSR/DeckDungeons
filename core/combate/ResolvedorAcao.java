
package core.combate;

import core.atores.*;
import core.atores.inimigos.Inimigo;
import core.carta.*;
import core.dado.*;
import core.efeitos.*;
import core.efeitos.condicoes.TipoCondicao;
import core.efeitos.imediatos.EfeitoDano;

// ADICIONADO COM IA: permite notificar a interface.
import java.util.function.Consumer;

// MESCLA: valida alvo, resolve a rolagem e só então aplica efeitos.
public final class ResolvedorAcao {

    private ResolvedorAcao() {}

    // ADICIONADO COM IA: ouvinte opcional dos resultados de ataque.
    private static Consumer<Resultado> ouvinteRolagem;

    // ADICIONADO COM IA: permite registrar ou remover o ouvinte.
    public static void setOuvinteRolagem(Consumer<Resultado> ouvinte) {
        ouvinteRolagem = ouvinte;
    }

    public static void validar(Ator usuario, Ator alvo, Carta carta) {
        if (usuario == null || alvo == null || carta == null || !usuario.estaVivo() || !alvo.estaVivo()) {
            throw new IllegalArgumentException("Alvo ou usuário inválido");
        }

        boolean mesmaEquipe = (usuario instanceof Heroi && alvo instanceof Heroi)
                || (usuario instanceof Inimigo && alvo instanceof Inimigo);

        boolean valido = switch (carta.getTipoAlvo()) {
            case SI_MESMO -> usuario == alvo;
            case ALIADO -> mesmaEquipe || usuario == alvo;
            case INIMIGO -> !mesmaEquipe && usuario != alvo;
        };

        if (!valido) {
            throw new IllegalArgumentException("Tipo de alvo inválido");
        }
    }

    public static void resolver(Ator usuario, Ator alvo, Carta carta) {
        validar(usuario, alvo, carta);

        if (carta.getTipoResolucao() != TipoResolucao.ATAQUE) {
            for (Efeito e : carta.getEfeitos()) {
                e.aplicar(usuario, alvo, carta);
            }
            return;
        }

        boolean acertou = false;
        int bonusMagia = carta.getTipoCarta() == TipoCarta.MAGIA ? usuario.consumirBonusProximaMagia() : 0;

        // Uma rolagem por ataque. Componentes de dano do mesmo ataque compartilham o acerto.
        // EfeitoDano com ataques > 1 representa uma sequência explícita (ex.: Ferroada Dupla).
        java.util.List<EfeitoDano> danos = carta.getEfeitos().stream()
                .filter(EfeitoDano.class::isInstance).map(EfeitoDano.class::cast).toList();

        int ataques = danos.stream().mapToInt(EfeitoDano::getAtaques).max().orElse(1);

        for (int i = 0; i < ataques && alvo.estaVivo(); i++) {
            int bonus = usuario.getBonusAcerto(carta.getAtributo());

            if (usuario.temCondicao(TipoCondicao.BENCAO)) {
                bonus += Dados.rolar(4);
            }

            Resultado r = Teste.acerto(bonus, alvo.getCA(), Teste.modoDeAtaque(usuario, alvo));

            System.out.println(usuario.getNome() + " usa " + carta.getNome() + ": " + r);

            // ADICIONADO COM IA: notifica o resultado sem depender do JavaFX.
            if (ouvinteRolagem != null) {
                try {
                    ouvinteRolagem.accept(r);
                } catch (RuntimeException e) {
                    System.err.println("Erro ao notificar resultado: " + e.getMessage());
                }
            }

            if (!r.isSucesso()) continue;

            acertou = true;

            for (EfeitoDano dano : danos) {
                if (i >= dano.getAtaques()) continue;

                dano.aplicarAcerto(usuario, alvo, carta, r.isCriticoNatural(), bonusMagia);
                bonusMagia = 0;
            }

            if (!danos.isEmpty()) {
                usuario.aplicarDanoExtra(alvo, r.isCriticoNatural());
            }
        }

        // Efeitos secundários (ex.: Raio Guiador) não disparam se todos os ataques errarem.
        if (acertou && alvo.estaVivo()) {
            for (Efeito e : carta.getEfeitos()) {
                if (!(e instanceof EfeitoDano)) {
                    e.aplicar(usuario, alvo, carta);
                }
            }
        }
    }
}
