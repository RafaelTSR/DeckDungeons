package core.atores;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import core.carta.TipoDano;
import core.efeitos.buffs.Buff;
import core.efeitos.condicoes.Condicao;
import core.efeitos.condicoes.TipoCondicao;
import core.stats.Atributo;
import core.stats.Atributos;

/**
 * Base de heróis e inimigos: controla vida, atributos, CA, buffs e pontuação. Não controla a mão nem os PA.
 */
public abstract class Ator {

    // ALTERAÇÃO: protege o estado contra alterações diretas pelas subclasses.
    private final String nome;
    private int vida;
    private int vidaMaxima;
    private final Atributos atributos;

    // Buffs vivos neste ator (estado atual, muda durante a batalha)
    private final List<Buff> buffs = new ArrayList<>();

    // ALTERAÇÃO: identifica buffs de uma mesma carta e os presentes no início do turno.
    // IdentityHashMap distingue instâncias por referência (==), não por equals().
    // A chave textual identifica efeitos equivalentes da mesma carta.
    private final java.util.Map<Buff, String> fontesBuff = new java.util.IdentityHashMap<>();
    private final java.util.Set<Buff> buffsDoInicio = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    // Adiciona um estado temporário. Na sobrecarga com Carta, identifica a fonte pelo ID, classe e tipo de
    // condição; renova um buff equivalente em vez de somar o bônus.
    public void adicionarBuff(Buff buff, core.carta.Carta carta) {
        Objects.requireNonNull(buff);
        if (!buff.ativo())
            return;
        String chave = carta.getId() + ":" + buff.getClass().getName()
            + (buff instanceof Condicao c ? ":" + c.getTipo() : "");
        for (Buff atual : buffs) {
            if (atual.ativo() && chave.equals(fontesBuff.get(atual))) {
                atual.renovarDuracao(buff.getTurnosRestantes());
                buffsDoInicio.remove(atual); // renovado neste turno: não perde duração imediatamente
                return;
            }
        }
        adicionarBuff(buff);
        fontesBuff.put(buff, chave);
    }

    // MESCLA: salvaguardas e pontuação da versão Vini.
    private final List<Atributo> salvaguardas = new ArrayList<>();
    private int danoCausado, curaFeita;

    // Registra atributo que dá vantagem no teste de salvaguarda; não é proficiência.
    protected void adicionarSalvaguarda(Atributo a) {
        salvaguardas.add(a);
    }

    public int getProficiencia() {
        return 0;
    } // regra atual: sem proficiência
    public int getCABase() {
        return 10 + atributos.modificador(Atributo.DESTREZA);
    }

    public int getBonusIniciativa() {
        return atributos.modificador(Atributo.DESTREZA);
    }

    public int getBonusAcerto(Atributo a) {
        return a == null ? 0 : atributos.modificador(a);
    }

    public boolean temSalvaguarda(Atributo a) {
        return salvaguardas.contains(a);
    }

    public void restaurarVida() {
        vida = vidaMaxima;
    }

    // Aumenta o máximo e acrescenta o ganho à vida atual apenas se o ator estiver vivo.
    protected void aumentarVidaMaxima(int ganho) {
        vidaMaxima += ganho;
        if (estaVivo())
            vida += ganho;
    }

    public Ator(String nome, int vida, Atributos atributos) {
        // ALTERAÇÃO: impede a criação de atores com estado inicial inválido.
        if (vida <= 0)
            throw new IllegalArgumentException("Vida inicial deve ser positiva");
        this.nome = Objects.requireNonNull(nome, "nome");
        this.vida = vida;
        this.vidaMaxima = vida;
        this.atributos = Objects.requireNonNull(atributos, "atributos");
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    // CA = 10 + mod DES + bônus de CA dos buffs ativos
    public int getCA() {
        int ca = getCABase();
        for (Buff b : buffs) {
            // ALTERAÇÃO: somente buffs ativos contribuem para a CA.
            if (b.ativo())
                ca += b.bonusCA();
        }
        return ca;
    }

    public void receberDano(int dano) {
        // ALTERAÇÃO: dano negativo não recupera vida.
        vida = Math.max(0, vida - Math.max(0, dano));
    }

    // Ponto único onde a afinidade (resistência/vulnerabilidade) vai morar
    public void receberDano(int dano, TipoDano tipo) {
        // TODO: aplicar afinidade do alvo ao tipo de dano
        receberDano(dano);
    }

    // Limita a cura à vida máxima e não revive um ator caído.
    public void curar(int quantidade) {
        // ALTERAÇÃO: cura negativa não causa dano; evita estouro na soma.
        if (!estaVivo())
            return; // MESCLA: só restauração explícita revive.
        int cura = Math.min(Math.max(0, quantidade), vidaMaxima - vida);
        vida += cura;
    }

    // Guarda o buff e dispara o gancho de entrada (ex.: BuffAtributo soma o bônus)

    // Adiciona um estado temporário. Na sobrecarga com Carta, identifica a fonte pelo ID, classe e tipo de
    // condição; renova um buff equivalente em vez de somar o bônus.
    public void adicionarBuff(Buff buff) {
        // ALTERAÇÃO: não aplica buffs nulos, expirados ou a mesma instância duas vezes.
        Objects.requireNonNull(buff, "buff");
        if (!buff.ativo() || buffs.stream().anyMatch(b -> b == buff))
            return;
        buffs.add(buff);
        buff.aoAplicar(this);
    }

    // A Batalha chama isto no início do turno deste ator

    // Registra os buffs já presentes para controlar a duração; executa dano contínuo antes das ações.
    public void iniciarTurno() {
        buffsDoInicio.clear();
        buffsDoInicio.addAll(buffs);
        for (Buff b : List.copyOf(buffs)) {
            // ALTERAÇÃO: buffs já gastos não executam novos ganchos.
            if (b.ativo() && estaVivo())
                b.aoIniciarTurno(this);
        }
        removerBuffsExpirados();
    }

    // ALTERAÇÃO: só desconta buffs que já existiam no início deste turno.

    // Desconta apenas os buffs presentes no início do turno e que não foram renovados durante ele.
    public void finalizarTurno() {
        for (Buff b : List.copyOf(buffs)) {
            if (b.ativo() && buffsDoInicio.contains(b))
                b.aoFinalizarTurno(this);
        }
        buffsDoInicio.clear();
        removerBuffsExpirados();
    }

    // removeIf remove os elementos cujo predicado retorna true. Antes de remover, limpa as referências e
    // desfaz o efeito.
    public void removerBuffsExpirados() {
        buffs.removeIf(b -> {
            if (!b.ativo()) {
                fontesBuff.remove(b);
                buffsDoInicio.remove(b);
                b.aoExpirar(this);   // desfaz o efeito (ex.: remove bônus de atributo)
                return true;
            }
            return false;
        });
    }

    public void registrarDanoCausado(int dano) {
        danoCausado += dano;
    }

    public void registrarCura(int cura) {
        curaFeita += cura;
    }

    public int getDanoCausado() {
        return danoCausado;
    }

    public int getCuraFeita() {
        return curaFeita;
    }

    public int getPontos() {
        return danoCausado + curaFeita;
    }

    // MESCLA: condições também são buffs; uma única lista e ciclo de vida.

    // Filtra a lista única de buffs: isInstance verifica o tipo, cast converte para Condicao e ativo exclui
    // expirados.
    public List<Condicao> getCondicoes() {
        return buffs.stream()
                .filter(Condicao.class::isInstance)
                .map(Condicao.class::cast)
                .filter(Condicao::ativo)
                .toList();
    }

    // Caminho de compatibilidade: consome condições com mesmo nome e tipo antes de adicionar a nova.
    public void adicionarCondicao(Condicao nova) {
        for (Condicao c : getCondicoes())
            if (c.getNome().equals(nova.getNome()) && c.getTipo() == nova.getTipo())
                c.consumir();
        removerBuffsExpirados();
        adicionarBuff(nova);
    }

    public boolean temCondicao(TipoCondicao tipo) {
        return getCondicoes().stream().anyMatch(c -> c.getTipo() == tipo);
    }

    // Procura a primeira condição ativa do tipo; consome somente se for consumível. Retorna se encontrou.
    public boolean usarCondicao(TipoCondicao tipo) {
        for (Condicao c : getCondicoes())
            if (c.getTipo() == tipo) {
                if (c.isConsumivel())
                    c.consumir();
                removerBuffsExpirados();
                return true;
            }
        return false;
    }

    // Soma os valores das condições ativas do tipo solicitado.
    public int valorCondicoes(TipoCondicao tipo) {
        return getCondicoes().stream()
                .filter(c -> c.getTipo() == tipo)
                .mapToInt(Condicao::getValor)
                .sum();
    }

    // Soma o bônus de magia, consome as condições correspondentes e remove as expiradas.
    public int consumirBonusProximaMagia() {
        int valor = valorCondicoes(TipoCondicao.BONUS_PROXIMA_MAGIA);
        for (Condicao c : getCondicoes())
            if (c.getTipo() == TipoCondicao.BONUS_PROXIMA_MAGIA) c.consumir();
        removerBuffsExpirados();
        return valor;
    }

    // Dispara aoExpirar para desfazer efeitos e limpa as estruturas de controle ao terminar o combate.
    public void limparBuffs() {
        for (Buff b : List.copyOf(buffs))
            b.aoExpirar(this);
        buffs.clear();
        fontesBuff.clear();
        buffsDoInicio.clear();
    }

    // Percorre os buffs de dano após um acerto, registra a perda real de PV e remove os buffs gastos.
    public void aplicarDanoExtra(Ator alvo, boolean critico) {
        for (Buff b : getBuffs()) {
            if (!b.ativo() || b.tipoDanoAdicional() == null)
                continue;
            int antes = alvo.getVida();
            alvo.receberDano(b.bonusAoCausarDano(critico), b.tipoDanoAdicional());
            registrarDanoCausado(antes - alvo.getVida());
        }
        removerBuffsExpirados();
    }

    public String getNome() {
        return nome;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public Atributos getAtributos() {
        return atributos;
    }

    public List<Buff> getBuffs() {
        return List.copyOf(buffs);
    }
}
