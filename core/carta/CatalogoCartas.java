package core.carta;
import core.dado.Dados;
import core.efeitos.*;
import core.stats.Atributo;
public class CatalogoCartas {
    // MESCLA: definições atuais têm precedência; novas cartas recebem IDs livres.
    public static final Carta ESPADA_LONGA = new Carta.Builder(1, "Espada Longa", TipoCarta.ARMA, 3)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 8), TipoDano.CORTANTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta MACHADO_GRANDE = new Carta.Builder(2, "Machado Grande", TipoCarta.ARMA, 5)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 10), TipoDano.CORTANTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta ALABARDA_GRANDE = new Carta.Builder(3, "Alabarda Grande",TipoCarta.ARMA, 4)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 10), TipoDano.PERFURANTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta CAJADO = new Carta.Builder(4, "CAJADO", TipoCarta.ARMA, 2)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta ADAGA = new Carta.Builder(5, "ADAGA", TipoCarta.ARMA, 1)
            .atributo(Atributo.DESTREZA)
            .efeito(new EfeitoDano(new Dados(1, 4), TipoDano.CORTANTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta MACA = new Carta.Builder(6, "MAÇA", TipoCarta.ARMA, 2)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta SIMBOLO_SAGRADO = new Carta.Builder (7, "Simbolo Sagrado", TipoCarta.ARMA, 3)
            .atributo(Atributo.SABEDORIA)
            .efeito(new EfeitoDano(new Dados(1, 8), TipoDano.RADIANTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta CORTE_PODEROSO = new Carta.Builder(8, "Corte Poderoso", TipoCarta.TECNICA, 3)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(2, 8), TipoDano.CORTANTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta ATAQUE_DUPLO = new Carta.Builder(9, "Ataque Duplo", TipoCarta.TECNICA, 4)
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(2, 6), TipoDano.CONTUNDENTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta POSTURA_DEFENSIVA = new Carta.Builder(10, "Postura Defensiva", TipoCarta.TECNICA, 2)
            .efeito(new EfeitoBuffCA(2, 2))
            .alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta INVESTIDA = new Carta.Builder(11, "Investida", TipoCarta.TECNICA, 4)
        
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 8), TipoDano.CONTUNDENTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta GOLPE_ATORDOANTE = new Carta.Builder(12, "Golpe Atordoante", TipoCarta.TECNICA, 3)
        
            .atributo(Atributo.FORCA)
            .efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE))
            .alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta SEGUNDA_FOLEGO = new Carta.Builder(13, "Segunda Folego", TipoCarta.TECNICA, 1)
            
            .efeito(new EfeitoCura(new Dados(1, 10)))
            .alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta CONCENTRACAO = new Carta.Builder(14, "Concentração", TipoCarta.TECNICA, 2)
        
        .efeito(new EfeitoDanoExtra(new Dados(1, 4), TipoDano.ENERGIA, 1, 2))
        .alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    // MESCLA: condições antigas recebem duração provisória de 2 turnos do receptor (desconto no fim).
    public static final Carta ESCUDO = new Carta.Builder(15, "Escudo", TipoCarta.ARMA, 1).efeito(new EfeitoBuff(TipoCondicao.BONUS_CA, 2, false, true, 2)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta MISSEIS_MAGICOS = new Carta.Builder(16, "Mísseis Mágicos", TipoCarta.MAGIA, 1).atributo(Atributo.INTELIGENCIA).efeito(new EfeitoDano(new Dados(1, 4), TipoDano.ENERGIA, null, 3)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta MAOS_FLAMEJANTES = new Carta.Builder(17, "Mãos Flamejantes", TipoCarta.MAGIA, 2).atributo(Atributo.INTELIGENCIA).efeito(new EfeitoDanoArea(new Dados(3, 6), TipoDano.FOGO, Atributo.DESTREZA)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.SALVAGUARDA).build();
    public static final Carta POCAO_DE_CURA = new Carta.Builder(18, "Poção de Cura", TipoCarta.ITEM, 1).efeito(new EfeitoCura(new Dados(2, 4), null, 2)).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta GRIMORIO = new Carta.Builder(19, "Grimório", TipoCarta.ITEM, 1).efeito(new EfeitoBuff(TipoCondicao.BONUS_PROXIMA_MAGIA, 0, Atributo.INTELIGENCIA, true, true, 2)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta PREPARO_PARA_O_COMBATE = new Carta.Builder(20, "Preparo para o Combate", TipoCarta.EVENTO, 2).efeito(new EfeitoBuff(TipoCondicao.VANTAGEM_ACERTO, 0, true, true, 2)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta PROCURAR_NA_MOCHILA = new Carta.Builder(21, "Procurar na Mochila", TipoCarta.EVENTO, 2).efeito(new EfeitoComprar(2)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta RELEMBRAR = new Carta.Builder(22, "Relembrar", TipoCarta.TECNICA, 1).efeito(new EfeitoRelembrar()).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta ORACAO_DIVINA = new Carta.Builder(23, "Oração Divina", TipoCarta.EVENTO, 10).efeito(new EfeitoDescanso()).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta EXECUCAO = new Carta.Builder(24, "Execução", TipoCarta.TECNICA, 5).atributo(Atributo.FORCA).efeito(new EfeitoDano(new Dados(2, 12), TipoDano.CORTANTE, Atributo.FORCA)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta FERROADA_DUPLA = new Carta.Builder(25, "Ferroada Dupla", TipoCarta.TECNICA, 4).atributo(Atributo.FORCA).efeito(new EfeitoDano(new Dados(1, 10), TipoDano.PERFURANTE, Atributo.FORCA, 2)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta PROTETOR = new Carta.Builder(26, "Protetor", TipoCarta.TECNICA, 2).efeito(new EfeitoBuff(TipoCondicao.DESVANTAGEM_CONTRA, 0, false, false, 2)).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta RECUPERAR_FOLEGO = new Carta.Builder(27, "Recuperar Fôlego", TipoCarta.TECNICA, 2).efeito(new EfeitoCura(new Dados(1, 10), null, 0, true)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta FACA_DE_GELO = new Carta.Builder(28, "Faca de Gelo", TipoCarta.MAGIA, 3).atributo(Atributo.INTELIGENCIA).efeito(new EfeitoDano(new Dados(1, 10), TipoDano.GELO, null, 1, new Dados(2, 6))).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta TROVAO = new Carta.Builder(29, "Trovão", TipoCarta.MAGIA, 7).atributo(Atributo.INTELIGENCIA).efeito(new EfeitoDanoArea(new Dados(8, 6), TipoDano.ELETRICO, Atributo.DESTREZA)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.SALVAGUARDA).build();
    public static final Carta ARMADURA_ARCANA = new Carta.Builder(30, "Armadura Arcana", TipoCarta.MAGIA, 1).efeito(new EfeitoBuff(TipoCondicao.BONUS_CA, 4, false, true, 2)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta ESTUDO_ARCANO = new Carta.Builder(31, "Estudo Arcano", TipoCarta.EVENTO, 3).efeito(new EfeitoComprar(3)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta INFLIGIR_FERIMENTOS = new Carta.Builder(32, "Infligir Ferimentos", TipoCarta.MAGIA, 4).atributo(Atributo.SABEDORIA).efeito(new EfeitoDano(new Dados(3, 10), TipoDano.NECROTICO, null)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta RAIO_GUIADOR = new Carta.Builder(33, "Raio Guiador", TipoCarta.MAGIA, 4).atributo(Atributo.SABEDORIA).efeito(new EfeitoDano(new Dados(4, 6), TipoDano.RADIANTE, null)).efeito(new EfeitoBuff(TipoCondicao.VANTAGEM_CONTRA, 0, true, false, 2)).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).build();
    public static final Carta CURAR_FERIMENTOS = new Carta.Builder(34, "Curar Ferimentos", TipoCarta.MAGIA, 2).atributo(Atributo.SABEDORIA).efeito(new EfeitoCura(new Dados(1, 8))).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta PALAVRA_CURATIVA = new Carta.Builder(35, "Palavra Curativa", TipoCarta.MAGIA, 1).atributo(Atributo.SABEDORIA).efeito(new EfeitoCura(new Dados(1, 4))).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta BENCAO = new Carta.Builder(36, "Bênção", TipoCarta.MAGIA, 1).efeito(new EfeitoBuff(TipoCondicao.BENCAO, 0, false, false, 2)).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta ESCUDO_DA_FE = new Carta.Builder(37, "Escudo da Fé", TipoCarta.MAGIA, 1).efeito(new EfeitoBuff(TipoCondicao.BONUS_CA, 2, false, true, 2)).efeito(new EfeitoBuff(TipoCondicao.BONUS_CA, 2, false, false, 2)).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).build();
    public static final Carta LABAREDA_PROTETORA = new Carta.Builder(38, "Labareda Protetora", TipoCarta.TECNICA, 2).efeito(new EfeitoBuff(TipoCondicao.DESVANTAGEM_CONTRA, 0, true, true, 2)).alvo(TipoAlvo.SI_MESMO).resolucao(TipoResolucao.AUTOMATICA).build();
}
