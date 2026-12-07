package core.combate;
import core.carta.*;
import core.dado.Dados;
import core.efeitos.imediatos.EfeitoDano;
import core.stats.Atributo;
// MESCLA: reserva provisória para não travar quando todas as cartas forem gastas.
public final class CatalogoReserva {
    public static final Carta ATAQUE = new Carta.Builder(1000,"Ataque de reserva",TipoCarta.ARMA,1)
        .atributo(Atributo.FORCA).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE)
        .efeito(new EfeitoDano(new Dados(1,4),TipoDano.CONTUNDENTE)).build();
}
