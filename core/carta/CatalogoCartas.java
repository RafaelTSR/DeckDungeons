package core.carta;

import core.dado.Dados;
import core.efeitos.*;
import core.efeitos.aplicadores.EfeitoBuff;
import core.efeitos.aplicadores.EfeitoBuffCA;
import core.efeitos.aplicadores.EfeitoDanoExtra;
import core.efeitos.condicoes.TipoCondicao;
import core.efeitos.imediatos.EfeitoComprar;
import core.efeitos.imediatos.EfeitoCura;
import core.efeitos.imediatos.EfeitoDano;
import core.efeitos.imediatos.EfeitoDanoArea;
import core.efeitos.imediatos.EfeitoDescanso;
import core.efeitos.imediatos.EfeitoRelembrar;
import core.stats.Atributo;

public class CatalogoCartas {

    /* O como cadastrar foi feito por IA pra melhorar o entendimento, as descrições tbm
     * COMO CADASTRAR UMA CARTA
     *
     * 1. Declare public static final Carta NOME_DA_CARTA.
     * 2. new Carta.Builder(id, nome, tipoCarta, custoPA):
     *    - id: identificador único (não reutilize IDs existentes).
     *    - nome: texto exibido ao jogador.
     *    - tipoCarta: ARMA, TECNICA, MAGIA, ITEM ou EVENTO.
     *    - custoPA: pontos de ação necessários.
     * 3. .descricao("..."): explica a função da carta ao jogador.
     *    A descrição não executa regras; os efeitos fazem isso.
     * 4. .atributo(Atributo.X): atributo usado na resolução e, conforme
     *    o construtor do efeito, no dano ou na cura. Pode ser omitido
     *    quando não for necessário.
     * 5. .alvo(TipoAlvo.X): INIMIGO, ALIADO ou SI_MESMO.
     * 6. .resolucao(TipoResolucao.X):
     *    ATAQUE = teste contra CA; AUTOMATICA = sem teste de sucesso;
     *    SALVAGUARDA = o alvo realiza um teste para resistir.
     * 7. .efeito(new Efeito...): adicione os efeitos na ordem desejada.
     *    Uma carta pode ter vários efeitos.
     * 8. .build(): finaliza a construção da carta.
     *
     * PRINCIPAIS CONSTRUTORES DE EFEITOS
     * Dados(quantidade, lados): Dados(2, 8) representa 2d8.
     * EfeitoDano(dados, tipo): usa o modificador do atributo da carta.
     * EfeitoDano(dados, tipo, atributo): usa o atributo informado;
     *    null significa sem modificador no dano, não no teste de ataque.
     * EfeitoDano(dados, tipo, atributo, ataques): número de ataques.
     *    Um quinto argumento Dados adiciona dados ao dano de cada acerto.
     * EfeitoDanoArea(dados, tipo, atributoSalvaguarda): metade do dano
     *    se o alvo resistir. O catálogo atual seleciona um inimigo.
     * EfeitoCura(dados): usa o atributo da carta, se houver.
     * EfeitoCura(dados, atributo, bonusFixo, somaNivel): atributo null
     *    usa o da carta; somaNivel true soma o nível do herói usuário.
     * EfeitoBuffCA(valor, turnos): bônus de CA aplicado ao alvo.
     * EfeitoDanoExtra(dados, tipo, usos, turnos): dano extra temporário.
     * EfeitoBuff(tipo, valor, consumivel, noUsuario, turnos):
     *    consumivel true = condição de um uso;
     *    noUsuario true = aplica em quem joga; false = aplica no alvo.
     *    A sobrecarga com atributo após valor soma seu modificador.
     *
     * IMPORTANTE: mantenha os IDs e nomes das constantes existentes.
     * Cadastre novas cartas na categoria correspondente e use um ID livre.
     * A quantidade de cópias é definida no deck, não neste catálogo.
     */

    // ============================================================
    // ARMAS (8 cartas)
    // ============================================================

    public static final Carta ESPADA_LONGA =
            new Carta.Builder(1, "Espada Longa", TipoCarta.ARMA, 3)
                    .descricao("Realiza um corte contra um inimigo.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 8), TipoDano.CORTANTE))
                    .build();

    public static final Carta MACHADO_GRANDE =
            new Carta.Builder(2, "Machado Grande", TipoCarta.ARMA, 5)
                    .descricao("Desfere um golpe pesado com o machado.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 10), TipoDano.CORTANTE))
                    .build();

    public static final Carta ALABARDA_GRANDE =
            new Carta.Builder(3, "Alabarda Grande", TipoCarta.ARMA, 4)
                    .descricao("Perfura o inimigo com a alabarda.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 10), TipoDano.PERFURANTE))
                    .build();

    public static final Carta CAJADO =
            new Carta.Builder(4, "CAJADO", TipoCarta.ARMA, 2)
                    .descricao("Golpeia o inimigo com o cajado.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE))
                    .build();

    public static final Carta ADAGA =
            new Carta.Builder(5, "ADAGA", TipoCarta.ARMA, 1)
                    .descricao("Realiza um corte rápido com a adaga.")
                    .atributo(Atributo.DESTREZA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 4), TipoDano.CORTANTE))
                    .build();

    public static final Carta MACA =
            new Carta.Builder(6, "MAÇA", TipoCarta.ARMA, 2)
                    .descricao("Atinge o inimigo com a maça.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE))
                    .build();

    public static final Carta SIMBOLO_SAGRADO =
            new Carta.Builder(7, "Simbolo Sagrado", TipoCarta.ARMA, 3)
                    .descricao("Canaliza energia radiante contra um inimigo.")
                    .atributo(Atributo.SABEDORIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 8), TipoDano.RADIANTE))
                    .build();

    public static final Carta ESCUDO =
            new Carta.Builder(15, "Escudo", TipoCarta.ARMA, 1)
                    .descricao("Aumenta temporariamente a própria CA.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.BONUS_CA, // tipo da condição
                            2, // valor base
                            false, // consumível
                            true, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    // ============================================================
    // TÉCNICAS (13 cartas)
    // ============================================================

    public static final Carta CORTE_PODEROSO =
            new Carta.Builder(8, "Corte Poderoso", TipoCarta.TECNICA, 3)
                    .descricao("Desfere um corte poderoso.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(2, 8), TipoDano.CORTANTE))
                    .build();

    public static final Carta ATAQUE_DUPLO =
            new Carta.Builder(9, "Ataque Duplo", TipoCarta.TECNICA, 4)
                    .descricao("Causa dano contundente com uma técnica de ataque.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(2, 6), TipoDano.CONTUNDENTE))
                    .build();

    public static final Carta POSTURA_DEFENSIVA =
            new Carta.Builder(10, "Postura Defensiva", TipoCarta.TECNICA, 2)
                    .descricao("Aumenta temporariamente a própria CA.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuffCA(2, 2))
                    .build();

    public static final Carta INVESTIDA =
            new Carta.Builder(11, "Investida", TipoCarta.TECNICA, 4)
                    .descricao("Avança contra o inimigo e causa dano contundente.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    // TODO: implementar vantagem no próximo ataque.
                    .efeito(new EfeitoDano(new Dados(1, 8), TipoDano.CONTUNDENTE))
                    .build();

    public static final Carta GOLPE_ATORDOANTE =
            new Carta.Builder(12, "Golpe Atordoante", TipoCarta.TECNICA, 3)
                    .descricao("Desfere um golpe contundente contra o inimigo.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    // TODO: implementar atordoamento.
                    .efeito(new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE))
                    .build();

    public static final Carta SEGUNDA_FOLEGO =
            new Carta.Builder(13, "Segunda Folego", TipoCarta.TECNICA, 1)
                    .descricao("Recupera os próprios pontos de vida.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoCura(new Dados(1, 10)))
                    .build();

    public static final Carta CONCENTRACAO =
            new Carta.Builder(14, "Concentração", TipoCarta.TECNICA, 2)
                    .descricao("Concede dano adicional de energia no próximo acerto.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoDanoExtra(new Dados(1, 4), TipoDano.ENERGIA, 1, 2))
                    .build();

    public static final Carta RELEMBRAR =
            new Carta.Builder(22, "Relembrar", TipoCarta.TECNICA, 1)
                    .descricao("Recupera uma magia usada para o deck.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoRelembrar())
                    .build();

    public static final Carta EXECUCAO =
            new Carta.Builder(24, "Execução", TipoCarta.TECNICA, 5)
                    .descricao("Desfere um golpe cortante de alto dano.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(2, 12), TipoDano.CORTANTE, Atributo.FORCA))
                    .build();

    public static final Carta FERROADA_DUPLA =
            new Carta.Builder(25, "Ferroada Dupla", TipoCarta.TECNICA, 4)
                    .descricao("Realiza dois ataques perfurantes contra um inimigo.")
                    .atributo(Atributo.FORCA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 10), TipoDano.PERFURANTE, Atributo.FORCA, 2))
                    .build();

    public static final Carta PROTETOR =
            new Carta.Builder(26, "Protetor", TipoCarta.TECNICA, 2)
                    .descricao("Impõe desvantagem aos ataques contra o aliado protegido.")
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.DESVANTAGEM_CONTRA, // tipo da condição
                            0, // valor base
                            false, // consumível
                            false, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    public static final Carta RECUPERAR_FOLEGO =
            new Carta.Builder(27, "Recuperar Fôlego", TipoCarta.TECNICA, 2)
                    .descricao("Recupera os próprios pontos de vida, somando o nível.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoCura(new Dados(1, 10), null, 0, true))
                    .build();

    public static final Carta LABAREDA_PROTETORA =
            new Carta.Builder(38, "Labareda Protetora", TipoCarta.TECNICA, 2)
                    .descricao("Impõe desvantagem no próximo ataque contra o usuário.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.DESVANTAGEM_CONTRA, // tipo da condição
                            0, // valor base
                            true, // consumível
                            true, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    // ============================================================
    // MAGIAS (11 cartas)
    // ============================================================

    public static final Carta MISSEIS_MAGICOS =
            new Carta.Builder(16, "Mísseis Mágicos", TipoCarta.MAGIA, 1)
                    .descricao("Realiza três ataques de energia contra um inimigo.")
                    .atributo(Atributo.INTELIGENCIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 4), TipoDano.ENERGIA, null, 3))
                    .build();

    public static final Carta MAOS_FLAMEJANTES =
            new Carta.Builder(17, "Mãos Flamejantes", TipoCarta.MAGIA, 2)
                    .descricao("Causa dano de fogo; uma salvaguarda bem-sucedida reduz o dano à metade.")
                    .atributo(Atributo.INTELIGENCIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.SALVAGUARDA)
                    .efeito(new EfeitoDanoArea(new Dados(3, 6), TipoDano.FOGO, Atributo.DESTREZA))
                    .build();

    public static final Carta FACA_DE_GELO =
            new Carta.Builder(28, "Faca de Gelo", TipoCarta.MAGIA, 3)
                    .descricao("Causa dano de gelo com dados adicionais.")
                    .atributo(Atributo.INTELIGENCIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(1, 10), TipoDano.GELO, null, 1, new Dados(2, 6)))
                    .build();

    public static final Carta TROVAO =
            new Carta.Builder(29, "Trovão", TipoCarta.MAGIA, 7)
                    .descricao("Causa dano elétrico; uma salvaguarda bem-sucedida reduz o dano à metade.")
                    .atributo(Atributo.INTELIGENCIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.SALVAGUARDA)
                    .efeito(new EfeitoDanoArea(new Dados(8, 6), TipoDano.ELETRICO, Atributo.DESTREZA))
                    .build();

    public static final Carta ARMADURA_ARCANA =
            new Carta.Builder(30, "Armadura Arcana", TipoCarta.MAGIA, 1)
                    .descricao("Aumenta temporariamente a própria CA com magia.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.BONUS_CA, // tipo da condição
                            4, // valor base
                            false, // consumível
                            true, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    public static final Carta INFLIGIR_FERIMENTOS =
            new Carta.Builder(32, "Infligir Ferimentos", TipoCarta.MAGIA, 4)
                    .descricao("Causa dano necrótico contra um inimigo.")
                    .atributo(Atributo.SABEDORIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(3, 10), TipoDano.NECROTICO, null))
                    .build();

    public static final Carta RAIO_GUIADOR =
            new Carta.Builder(33, "Raio Guiador", TipoCarta.MAGIA, 4)
                    .descricao("Causa dano radiante e concede vantagem no próximo ataque contra o alvo.")
                    .atributo(Atributo.SABEDORIA)
                    .alvo(TipoAlvo.INIMIGO)
                    .resolucao(TipoResolucao.ATAQUE)
                    .efeito(new EfeitoDano(new Dados(4, 6), TipoDano.RADIANTE, null))
                    .efeito(new EfeitoBuff(
                            TipoCondicao.VANTAGEM_CONTRA, // tipo da condição
                            0, // valor base
                            true, // consumível
                            false, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    public static final Carta CURAR_FERIMENTOS =
            new Carta.Builder(34, "Curar Ferimentos", TipoCarta.MAGIA, 2)
                    .descricao("Restaura pontos de vida com o modificador de Sabedoria.")
                    .atributo(Atributo.SABEDORIA)
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoCura(new Dados(1, 8)))
                    .build();

    public static final Carta PALAVRA_CURATIVA =
            new Carta.Builder(35, "Palavra Curativa", TipoCarta.MAGIA, 1)
                    .descricao("Restaura pontos de vida com o modificador de Sabedoria.")
                    .atributo(Atributo.SABEDORIA)
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoCura(new Dados(1, 4)))
                    .build();

    public static final Carta BENCAO =
            new Carta.Builder(36, "Bênção", TipoCarta.MAGIA, 1)
                    .descricao("Concede um dado adicional nos testes de ataque do alvo.")
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.BENCAO, // tipo da condição
                            0, // valor base
                            false, // consumível
                            false, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    public static final Carta ESCUDO_DA_FE =
            new Carta.Builder(37, "Escudo da Fé", TipoCarta.MAGIA, 1)
                    .descricao("Aumenta temporariamente a CA do usuário e do alvo.")
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.BONUS_CA, // tipo da condição
                            2, // valor base
                            false, // consumível
                            true, // aplicar no usuário
                            2 // turnos
                    ))
                    .efeito(new EfeitoBuff(
                            TipoCondicao.BONUS_CA, // tipo da condição
                            2, // valor base
                            false, // consumível
                            false, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    // ============================================================
    // ITENS (2 cartas)
    // ============================================================

    public static final Carta POCAO_DE_CURA =
            new Carta.Builder(18, "Poção de Cura", TipoCarta.ITEM, 1)
                    .descricao("Restaura pontos de vida do alvo.")
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoCura(new Dados(2, 4), null, 2))
                    .build();

    public static final Carta GRIMORIO =
            new Carta.Builder(19, "Grimório", TipoCarta.ITEM, 1)
                    .descricao("Aumenta o dano da próxima magia com o modificador de Inteligência.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.BONUS_PROXIMA_MAGIA, // tipo da condição
                            0, // valor base
                            Atributo.INTELIGENCIA, // atributo do bônus
                            true, // consumível
                            true, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    // ============================================================
    // EVENTOS (4 cartas)
    // ============================================================

    public static final Carta PREPARO_PARA_O_COMBATE =
            new Carta.Builder(20, "Preparo para o Combate", TipoCarta.EVENTO, 2)
                    .descricao("Concede vantagem no próximo ataque.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoBuff(
                            TipoCondicao.VANTAGEM_ACERTO, // tipo da condição
                            0, // valor base
                            true, // consumível
                            true, // aplicar no usuário
                            2 // turnos
                    ))
                    .build();

    public static final Carta PROCURAR_NA_MOCHILA =
            new Carta.Builder(21, "Procurar na Mochila", TipoCarta.EVENTO, 2)
                    .descricao("Compra cartas do deck, respeitando o limite da mão.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoComprar(2))
                    .build();

    public static final Carta ORACAO_DIVINA =
            new Carta.Builder(23, "Oração Divina", TipoCarta.EVENTO, 10)
                    .descricao("Concede um descanso curto ao usuário e ao alvo.")
                    .alvo(TipoAlvo.ALIADO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoDescanso())
                    .build();

    public static final Carta ESTUDO_ARCANO =
            new Carta.Builder(31, "Estudo Arcano", TipoCarta.EVENTO, 3)
                    .descricao("Compra cartas do deck por meio de estudo arcano.")
                    .alvo(TipoAlvo.SI_MESMO)
                    .resolucao(TipoResolucao.AUTOMATICA)
                    .efeito(new EfeitoComprar(3))
                    .build();
}
