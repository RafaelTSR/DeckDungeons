package testes;

import core.atores.*;
import core.atores.aventureiros.*;
import core.atores.inimigos.*;
import core.carta.*;
import core.combate.*;
import core.dado.*;
import core.efeitos.*;
import core.excecoes.PAInsuficienteException;
import core.stats.*;
import core.util.Som;
import java.util.*;
import java.lang.reflect.Modifier;

public class TesteMescla {
    private static int total;
    private static void verificar(boolean ok, String nome) {
        if (!ok) throw new AssertionError(nome);
        System.out.println("OK: " + nome); total++;
    }
    private static Inimigo alvo(int pv, int ca) { return new Inimigo("Alvo de teste", pv, ca, 0, 10, 0, 0); }
    private static void fixarD20(int desejado) {
        for (long s = 0; s < 10000; s++) {
            Dados.definirSemente(s);
            if (Dados.rolar(20) == desejado) { Dados.definirSemente(s); return; }
        }
        throw new AssertionError("Semente não encontrada");
    }
    private static int cartas(Heroi h) { return h.getDeck().getRestanteDeck()+h.getMao().tamanho()+h.getCemiterio().tamanho()-h.getRecompensasNaMao(); }
    public static void main(String[] args) throws Exception {
        Som.setAtivo(false);
        Dados.definirSemente(42);
        Heroi g = new Guerreiro(), m = new Mago(), c = new Clerigo();
        verificar(g.getVida()==16 && m.getVida()==10 && c.getVida()==12,"PV da versão atual preservados");
        verificar(g.getCA()==11 && m.getCA()==11 && c.getCA()==10,"CA da versão atual preservada");
        verificar(cartas(g)==30 && cartas(m)==30 && cartas(c)==30,"três decks completos e independentes");
        Set<Integer> ids = new HashSet<>(); List<Carta> catalogo = new ArrayList<>();
        for (var f : CatalogoCartas.class.getFields()) if (Modifier.isStatic(f.getModifiers()) && f.getType()==Carta.class) {
            Carta carta = (Carta) f.get(null); catalogo.add(carta);
            if (!ids.add(carta.getId())) throw new AssertionError("ID repetido: "+carta.getNome());
        }
        verificar(catalogo.size()==38,"38 definições de carta e IDs únicos");
        int ca=g.getCA();
        ResolvedorAcao.resolver(g,g,CatalogoCartas.POSTURA_DEFENSIVA);
        verificar(g.getCA()==ca+2 && g.getBuffs().get(0).getTurnosRestantes()==2,"Postura aplicada imediatamente");
        Combate combate = new Combate(List.of(g,m),alvo(200,10),true);
        combate.iniciarTurnoDe(m);
        verificar(g.getBuffs().get(0).getTurnosRestantes()==2,"turno de outro ator não decrementa buff");
        combate.iniciarTurnoDe(g); g.finalizarTurno();
        verificar(g.getCA()==ca+2 && g.getBuffs().get(0).getTurnosRestantes()==1,"primeiro turno próprio reduz duração uma vez");
        combate.iniciarTurnoDe(g); g.finalizarTurno();
        verificar(g.getCA()==ca && g.getBuffs().isEmpty(),"segundo turno próprio expira Postura");
        verificar(g.getPA()==10 && g.getMao().tamanho()==5,"PA acumula até 10 e mão até 5");
        // ALTERAÇÃO: valida duração no fim, renovação e proteção no turno da aplicação.
        g.iniciarTurno();
        ResolvedorAcao.resolver(g,g,CatalogoCartas.POSTURA_DEFENSIVA);
        g.finalizarTurno();
        verificar(g.getBuffs().get(0).getTurnosRestantes()==2,"buff próprio não perde duração no turno da aplicação");
        g.iniciarTurno(); g.finalizarTurno();
        ResolvedorAcao.resolver(g,g,CatalogoCartas.POSTURA_DEFENSIVA);
        verificar(g.getCA()==ca+2 && g.getBuffs().size()==1 && g.getBuffs().get(0).getTurnosRestantes()==2,"mesma carta renova sem acumular CA");
        g.limparBuffs();
        Carta umTurno = new Carta.Builder(997,"Teste um turno",TipoCarta.TECNICA,1).alvo(TipoAlvo.ALIADO).resolucao(TipoResolucao.AUTOMATICA).efeito(new EfeitoBuffCA(2,1)).build();
        ResolvedorAcao.resolver(c,g,umTurno);
        g.iniciarTurno(); verificar(g.getCA()==ca+2,"buff de um turno aplicado por aliado permanece durante a ação");
        g.finalizarTurno(); verificar(g.getCA()==ca,"buff de um turno expira no fim do turno do receptor");
        ResolvedorAcao.resolver(c,g,CatalogoCartas.ESCUDO_DA_FE);
        ResolvedorAcao.resolver(c,g,CatalogoCartas.ESCUDO_DA_FE);
        verificar(g.getCA()==ca+2 && c.getBuffs().size()==1,"Escudo da Fé não acumula ao repetir");
        g.limparBuffs(); c.limparBuffs();
        verificar(DescricaoCarta.descrever(CatalogoCartas.ESPADA_LONGA,g).contains("1d8 +4") && DescricaoCarta.descrever(CatalogoCartas.ESPADA_LONGA,g).contains("CORTANTE"),"descrição mostra dados, modificador e tipo de dano");
        for (Carta carta : catalogo) verificar(!DescricaoCarta.descrever(carta,g).isBlank(),"descrição: " + carta.getNome());
        Dados.definirSemente(821); int rolagemEsperada = Dados.rolar(20);
        Dados.definirSemente(821);
        for (Carta carta : catalogo) DescricaoCarta.descrever(carta,g);
        verificar(Dados.rolar(20)==rolagemEsperada,"mostrar cartas não consome aleatoriedade");
        verificar(g.getProficiencia()==0 && m.getProficiencia()==0 && c.getProficiencia()==0,"sem proficiência");
        verificar(Iniciativa.definirOrdem(List.of(c,g)).get(0)==g,"Destreza maior tem prioridade independentemente do d20");
        int forca=g.getAtributos().get(Atributo.FORCA);
        g.adicionarBuff(new BuffAtributo(Atributo.FORCA,4,2));
        g.adicionarBuff(new BuffAtributo(Atributo.FORCA,2,1));
        verificar(g.getAtributos().get(Atributo.FORCA)==forca+6,"buffs de atributo acumulam");
        g.iniciarTurno(); g.finalizarTurno(); verificar(g.getAtributos().get(Atributo.FORCA)==forca+4,"expiração retira somente bônus vencido");
        g.iniciarTurno(); g.finalizarTurno(); verificar(g.getAtributos().get(Atributo.FORCA)==forca,"atributo base restaurado");
        ResolvedorAcao.resolver(c,g,CatalogoCartas.BENCAO);
        verificar(g.temCondicao(TipoCondicao.BENCAO),"Bênção aplicada ao aliado");
        c.iniciarTurno(); verificar(g.temCondicao(TipoCondicao.BENCAO),"Bênção não expira no turno da fonte");
        g.iniciarTurno(); g.finalizarTurno(); verificar(g.temCondicao(TipoCondicao.BENCAO),"Bênção permanece no primeiro turno do receptor");
        g.iniciarTurno(); g.finalizarTurno(); verificar(!g.temCondicao(TipoCondicao.BENCAO),"Bênção expira no segundo turno do receptor");
        ResolvedorAcao.resolver(g,g,CatalogoCartas.CONCENTRACAO);
        ResolvedorAcao.resolver(m,m,CatalogoCartas.CONCENTRACAO);
        verificar(g.getBuffs().get(0)!=m.getBuffs().get(0),"mesma carta gera buffs independentes");
        Inimigo e=alvo(100,10);
        g.aplicarDanoExtra(e,false);
        verificar(g.getBuffs().isEmpty() && m.getBuffs().get(0).getUsosRestantes()==1,"consumo de buff não afeta outro herói");
        m.iniciarTurno(); m.finalizarTurno(); m.iniciarTurno(); m.finalizarTurno(); verificar(m.getBuffs().isEmpty(),"Concentração não usada também expira por turnos");
        ResolvedorAcao.resolver(g,g,CatalogoCartas.CONCENTRACAO);
        verificar(g.getBuffs().get(0).getUsosRestantes()==1,"reaplicação cria novo contador");
        g.limparBuffs();
        e.adicionarBuff(new BuffDanoPorTurno(new Dados(1,1),TipoDano.FOGO,2));
        int pv=e.getVida(); combate.iniciarTurnoDe(e); combate.iniciarTurnoDe(e); combate.iniciarTurnoDe(e);
        verificar(e.getVida()==pv-2 && e.getBuffs().isEmpty(),"dano contínuo em inimigo dura exatamente dois turnos");
        Heroi morto = new Mago(); morto.receberDano(9); morto.adicionarBuff(new BuffDanoPorTurno(new Dados(1,1),TipoDano.FOGO,1));
        combate.iniciarTurnoDe(morto);
        verificar(!morto.estaVivo() && morto.getMao().estaVazia() && morto.getPA()==5,"dano contínuo mata antes de comprar cartas ou ganhar PA");
        morto.curar(999); morto.ganharXP(300); verificar(!morto.estaVivo(),"cura comum e XP não revivem");
        morto.fimDoAndar(); verificar(morto.estaVivo() && cartas(morto)==30,"fim do andar revive e restaura deck");
        verificar(new Resultado(20,-100,100,true).isSucesso() && !new Resultado(1,100,1,true).isSucesso(),"20 e 1 naturais em ataques");
        verificar(!new Resultado(20,0,30).isSucesso() && new Resultado(1,10,10).isSucesso(),"salvaguarda sem regra de crítico natural");
        e=alvo(100,10); fixarD20(1); ResolvedorAcao.resolver(c,e,CatalogoCartas.RAIO_GUIADOR);
        verificar(e.getVida()==100 && !e.temCondicao(TipoCondicao.VANTAGEM_CONTRA),"Raio Guiador que erra não aplica condição");
        fixarD20(20); ResolvedorAcao.resolver(c,e,CatalogoCartas.RAIO_GUIADOR);
        verificar(e.getVida()<100 && e.temCondicao(TipoCondicao.VANTAGEM_CONTRA),"Raio Guiador que acerta aplica condição");
        verificar(Teste.modoDeAtaque(g,e)==ModoRolagem.VANTAGEM && !e.temCondicao(TipoCondicao.VANTAGEM_CONTRA),"vantagem consumida no próximo ataque");
        e=alvo(100,10); Carta teste = new Carta.Builder(999,"Teste crítico",TipoCarta.ARMA,1).atributo(Atributo.FORCA).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE).efeito(new EfeitoDano(new Dados(1,1),TipoDano.CORTANTE)).build();
        fixarD20(20); ResolvedorAcao.resolver(g,e,teste); verificar(e.getVida()==94,"crítico dobra dados e não modificador");
        g.adicionarBuff(new BuffDanoExtra(new Dados(1,1),TipoDano.ENERGIA,1)); fixarD20(20); ResolvedorAcao.resolver(g,e,teste); verificar(e.getVida()==86,"crítico também dobra dado de buff");
        // Uma jogada rejeitada não perde PA nem carta.
        Heroi h=new Guerreiro(); h.getMao().adicionar(CatalogoCartas.POSTURA_DEFENSIVA);
        int antes=h.getPA(); try { h.jogarCarta(CatalogoCartas.POSTURA_DEFENSIVA,e); throw new AssertionError("alvo inválido aceito"); } catch (IllegalArgumentException esperado) {}
        verificar(h.getPA()==antes && h.getMao().tamanho()==1,"alvo inválido não consome recursos");
        h.gastarPA(5); try { h.jogarCarta(CatalogoCartas.POSTURA_DEFENSIVA,h); throw new AssertionError("PA insuficiente aceito"); } catch (PAInsuficienteException esperado) {}
        verificar(h.getPA()==0 && h.getMao().tamanho()==1,"PA insuficiente não consome carta");
        h=new Guerreiro(); h.comprarMaoInicial(); h.iniciarTurno();
        Carta jogavel=h.getMao().getCartas().stream().filter(x->x.getCustoPA()<=5).findFirst().orElseThrow();
        Ator destino=jogavel.getTipoAlvo()==TipoAlvo.INIMIGO?e:h;
        h.jogarCarta(jogavel,destino);
        verificar(cartas(h)==30 && h.getCemiterio().tamanho()==1,"carta usada vai ao cemitério sem perder contagem total");
        h.comprarCartas(30); verificar(h.getMao().tamanho()==5 && cartas(h)==30,"compra extra respeita mão e quantidade total");
        h.fimDoAndar(); verificar(cartas(h)==30 && h.getCemiterio().tamanho()==0 && h.getMao().tamanho()==5,"restauração integral de cartas");
        // Evento de recompensa funciona mesmo com deck permanente de 30 e mão cheia.
        h=new Guerreiro();
        // Mão de teste conhecida: troca cinco cartas do deck, preservando a contagem.
        for(int i=0;i<5;i++) h.getMao().adicionar(h.getDeck().comprar());
        verificar(!h.receberCarta(CatalogoCartas.POCAO_DE_CURA) && h.getRecompensasPendentes()==1 && cartas(h)==30,"recompensa fica pendente se mão cheia");
        Carta abrirEspaco=h.getMao().getCartas().stream().filter(x->x.getEfeitos().stream().noneMatch(EfeitoComprar.class::isInstance)).findFirst().orElseThrow();
        h.jogarCarta(abrirEspaco, abrirEspaco.getTipoAlvo()==TipoAlvo.INIMIGO ? alvo(100,10) : h);
        h.iniciarTurno();
        verificar(h.getRecompensasNaMao()==1 && h.getRecompensasPendentes()==0 && h.getMao().tamanho()==5 && cartas(h)==30,"recompensa entra na mão sem aumentar deck permanente");
        h.iniciarTurno(); int cem=h.getCemiterio().tamanho();
        h.jogarCarta(CatalogoCartas.POCAO_DE_CURA,h);
        verificar(h.getRecompensasNaMao()==0 && h.getCemiterio().tamanho()==cem && cartas(h)==30,"recompensa usada não entra no cemitério permanente");
        h.receberCarta(CatalogoCartas.POCAO_DE_CURA); h.fimDoAndar();
        verificar(cartas(h)==30 && h.getRecompensasNaMao()==0,"fim de andar não incorpora recompensa temporária ao deck");
        // Dois componentes de dano compartilham o mesmo acerto e gastam apenas um uso do buff.
        e=alvo(100,10);
        Carta composta=new Carta.Builder(998,"Composta",TipoCarta.ARMA,1).alvo(TipoAlvo.INIMIGO).resolucao(TipoResolucao.ATAQUE)
            .efeito(new EfeitoDano(new Dados(1,1),TipoDano.FOGO)).efeito(new EfeitoDano(new Dados(1,1),TipoDano.CORTANTE)).build();
        g.adicionarBuff(new BuffDanoExtra(new Dados(1,1),TipoDano.ENERGIA,2));
        fixarD20(20); ResolvedorAcao.resolver(g,e,composta);
        verificar(e.getVida()==94 && g.getBuffs().get(0).getUsosRestantes()==1,"ataque composto aplica dois tipos de dano e consome buff só uma vez");
        g.limparBuffs();
        // Exercita cada definição existente com atores vivos, sem depender de interface.
        for (Carta x:catalogo) {
            Heroi u=new Mago(), aliado=new Clerigo(); Inimigo inimigo=alvo(1000,10);
            u.receberDano(1); aliado.receberDano(1);
            Ator a=switch(x.getTipoAlvo()){case INIMIGO->inimigo;case ALIADO->aliado;case SI_MESMO->u;};
            ResolvedorAcao.resolver(u,a,x);
        }
        verificar(true,"todas as 38 cartas executadas sem exceção");
        // Fluxo integral, inclusive morte por dano contínuo no início do turno do inimigo.
        e=alvo(1,100); e.adicionarBuff(new BuffDanoPorTurno(new Dados(1,1),TipoDano.FOGO,1));
        h=new Guerreiro(); h.getAtributos().adicionarBonus(Atributo.DESTREZA,-10);
        verificar(new Combate(List.of(h),e,true).iniciar(),"combate termina se inimigo morre por dano contínuo antes de agir");
        verificar(e.getBuffs().isEmpty(),"buffs limpos no fim da batalha");
        Dados.definirSemente(5678);
        for (int i=0;i<12;i++) {
            Heroi a = i%2==0?new Guerreiro():new Mago(); Heroi b = new Clerigo();
            Inimigo inimigo = Inimigos.goblin();
            boolean venceu=new Combate(List.of(a,b),inimigo,true).iniciar();
            if (venceu && inimigo.estaVivo()) throw new AssertionError("vitória inválida");
            if (cartas(a)!=30 || cartas(b)!=30) throw new AssertionError("cartas perdidas");
        }
        verificar(true,"12 combates automáticos com dois heróis sem exceção ou perda de cartas");
        System.out.println("TOTAL: "+total+" verificações aprovadas");
    }
}
