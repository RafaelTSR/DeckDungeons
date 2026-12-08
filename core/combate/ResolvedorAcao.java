
package core.combate;

import core.atores.*;
import core.atores.inimigos.Inimigo;
import core.carta.*;
import core.dado.*;
import core.efeitos.*;
import core.efeitos.condicoes.TipoCondicao;
import core.efeitos.imediatos.EfeitoCura;
import core.efeitos.imediatos.EfeitoDano;
import java.util.function.Consumer;

public final class ResolvedorAcao {

    private ResolvedorAcao() {}

    private static Consumer<Resultado> ouvinteRolagem;

    public static void setOuvinteRolagem(Consumer<Resultado> ouvinte) {
        ouvinteRolagem = ouvinte;
    }

    public static void validar(Ator usuario, Ator alvo, Carta carta) {
        if (usuario == null || alvo == null || carta == null || !usuario.estaVivo()) {
            throw new IllegalArgumentException("Alvo ou usuário inválido");
        }

        boolean mesmaEquipe = (usuario instanceof Heroi && alvo instanceof Heroi)
                || (usuario instanceof Inimigo && alvo instanceof Inimigo);

        boolean cura = carta.getEfeitos().stream()
                .anyMatch(EfeitoCura.class::isInstance);

        if (!alvo.estaVivo() && !(cura && mesmaEquipe)) {
            throw new IllegalArgumentException("Alvo inválido");
        }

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

        int bonusMagia = carta.getTipoCarta() == TipoCarta.MAGIA
                ? usuario.consumirBonusProximaMagia() : 0;

        java.util.List<EfeitoDano> danos = carta.getEfeitos().stream()
                .filter(EfeitoDano.class::isInstance)
                .map(EfeitoDano.class::cast)
                .toList();

        int ataques = danos.stream()
                .mapToInt(EfeitoDano::getAtaques)
                .max()
                .orElse(1);

        for (int i = 0; i < ataques && alvo.estaVivo(); i++) {

            int bonus = usuario.getBonusAcerto(carta.getAtributo());
            int bonusBencao = 0;

            if (usuario.temCondicao(TipoCondicao.BENCAO)) {
                bonusBencao = Dados.rolar(4);
            }

            ModoRolagem modo = Teste.modoDeAtaque(usuario, alvo);

            Resultado r = Teste.acerto(
                    bonus,
                    alvo.getCA(),
                    modo,
                    bonusBencao
            );

            System.out.println(usuario.getNome() + " usa " + carta.getNome() + ": " + r);

            if (ouvinteRolagem != null) {
                try {
                    ouvinteRolagem.accept(r);
                } catch (RuntimeException e) {
                    System.err.println("Erro ao notificar resultado: " + e.getMessage());
                }
            }

            if (!r.isSucesso()) {
                continue;
            }

            acertou = true;

            for (EfeitoDano dano : danos) {
                if (i >= dano.getAtaques()) {
                    continue;
                }

                dano.aplicarAcerto(
                        usuario,
                        alvo,
                        carta,
                        r.isCriticoNatural(),
                        bonusMagia
                );

                bonusMagia = 0;
            }

            if (!danos.isEmpty()) {
                usuario.aplicarDanoExtra(alvo, r.isCriticoNatural());
            }
        }

        if (acertou && alvo.estaVivo()) {
            for (Efeito e : carta.getEfeitos()) {
                if (!(e instanceof EfeitoDano)) {
                    e.aplicar(usuario, alvo, carta);
                }
            }
        }
    }
}
