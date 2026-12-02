package core.carta;
import core.atores.Ator;
import core.stats.Atributo;
// ALTERAÇÃO: apresentação derivada dos efeitos, sem executar ações ou rolar dados.
public final class DescricaoCarta {
    private DescricaoCarta() {}
    public static String mod(Ator usuario, Atributo a) {
        return a == null ? "" : String.format(" %+d (%s)", usuario.getAtributos().modificador(a), a);
    }
    public static String descrever(Carta c, Ator usuario) {
        return "Alvo: " + c.getTipoAlvo() + " | " + c.getTipoResolucao()
            + (c.getTipoResolucao() == TipoResolucao.ATAQUE ? " | Acerto: d20" + mod(usuario,c.getAtributo()) : "")
            + " | " + c.getEfeitos().stream().map(e -> e.descrever(usuario,c)).collect(java.util.stream.Collectors.joining("; "));
    }
}
