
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

public abstract class Ator {

    private final String nome;
    private int vida;
    private int vidaMaxima;
    private final Atributos atributos;

    private final List<Buff> buffs = new ArrayList<>();

    private final java.util.Map<Buff, String> fontesBuff =
            new java.util.IdentityHashMap<>();

    private final java.util.Set<Buff> buffsDoInicio =
            java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    public void adicionarBuff(Buff buff, core.carta.Carta carta) {
        Objects.requireNonNull(buff);

        if (!buff.ativo()) {
            return;
        }

        String chave = carta.getId() + ":" + buff.getClass().getName()
                + (buff instanceof Condicao c ? ":" + c.getTipo() : "");

        for (Buff atual : buffs) {
            if (atual.ativo() && chave.equals(fontesBuff.get(atual))) {
                atual.renovarDuracao(buff.getTurnosRestantes());
                buffsDoInicio.remove(atual);
                return;
            }
        }

        adicionarBuff(buff);
        fontesBuff.put(buff, chave);
    }

    private final List<Atributo> salvaguardas = new ArrayList<>();
    private int danoCausado, curaFeita;

    protected void adicionarSalvaguarda(Atributo a) {
        salvaguardas.add(a);
    }

    public int getProficiencia() {
        return 0;
    }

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

    protected void aumentarVidaMaxima(int ganho) {
        vidaMaxima += ganho;

        if (estaVivo()) {
            vida += ganho;
        }
    }

    public Ator(String nome, int vida, Atributos atributos) {
        if (vida <= 0) {
            throw new IllegalArgumentException("Vida inicial deve ser positiva");
        }

        this.nome = Objects.requireNonNull(nome, "nome");
        this.vida = vida;
        this.vidaMaxima = vida;
        this.atributos = Objects.requireNonNull(atributos, "atributos");
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    public int getCA() {
        int ca = getCABase();

        for (Buff b : buffs) {
            if (b.ativo()) {
                ca += b.bonusCA();
            }
        }

        return ca;
    }

    public void receberDano(int dano) {
        vida = Math.max(0, vida - Math.max(0, dano));
    }

    public void receberDano(int dano, TipoDano tipo) {
        // IMPLEMENTAR: aplicar afinidade do alvo ao tipo de dano
        receberDano(dano);
    }

    // Permite curar personagens vivos e mortos.
    public void curar(int quantidade) {
        int cura = Math.max(0, quantidade);
        vida = Math.min(vidaMaxima, vida + cura);
    }

    public void adicionarBuff(Buff buff) {
        Objects.requireNonNull(buff, "buff");

        if (!buff.ativo() || buffs.stream().anyMatch(b -> b == buff)) {
            return;
        }

        buffs.add(buff);
        buff.aoAplicar(this);
    }

    public void iniciarTurno() {
        buffsDoInicio.clear();
        buffsDoInicio.addAll(buffs);

        for (Buff b : List.copyOf(buffs)) {
            if (b.ativo() && estaVivo()) {
                b.aoIniciarTurno(this);
            }
        }

        removerBuffsExpirados();
    }

    public void finalizarTurno() {
        for (Buff b : List.copyOf(buffs)) {
            if (b.ativo() && buffsDoInicio.contains(b)) {
                b.aoFinalizarTurno(this);
            }
        }

        buffsDoInicio.clear();
        removerBuffsExpirados();
    }

    public void removerBuffsExpirados() {
        buffs.removeIf(b -> {
            if (!b.ativo()) {
                fontesBuff.remove(b);
                buffsDoInicio.remove(b);
                b.aoExpirar(this);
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

    public List<Condicao> getCondicoes() {
        return buffs.stream()
                .filter(Condicao.class::isInstance)
                .map(Condicao.class::cast)
                .filter(Condicao::ativo)
                .toList();
    }

    public void adicionarCondicao(Condicao nova) {
        for (Condicao c : getCondicoes()) {
            if (c.getNome().equals(nova.getNome())
                    && c.getTipo() == nova.getTipo()) {
                c.consumir();
            }
        }

        removerBuffsExpirados();
        adicionarBuff(nova);
    }

    public boolean temCondicao(TipoCondicao tipo) {
        return getCondicoes().stream()
                .anyMatch(c -> c.getTipo() == tipo);
    }

    public boolean usarCondicao(TipoCondicao tipo) {
        for (Condicao c : getCondicoes()) {
            if (c.getTipo() == tipo) {
                if (c.isConsumivel()) {
                    c.consumir();
                }

                removerBuffsExpirados();
                return true;
            }
        }

        return false;
    }

    public int valorCondicoes(TipoCondicao tipo) {
        return getCondicoes().stream()
                .filter(c -> c.getTipo() == tipo)
                .mapToInt(Condicao::getValor)
                .sum();
    }

    public int consumirBonusProximaMagia() {
        int valor = valorCondicoes(TipoCondicao.BONUS_PROXIMA_MAGIA);

        for (Condicao c : getCondicoes()) {
            if (c.getTipo() == TipoCondicao.BONUS_PROXIMA_MAGIA) {
                c.consumir();
            }
        }

        removerBuffsExpirados();
        return valor;
    }

    public void limparBuffs() {
        for (Buff b : List.copyOf(buffs)) {
            b.aoExpirar(this);
        }

        buffs.clear();
        fontesBuff.clear();
        buffsDoInicio.clear();
    }

    public void aplicarDanoExtra(Ator alvo, boolean critico) {
        for (Buff b : getBuffs()) {
            if (!b.ativo() || b.tipoDanoAdicional() == null) {
                continue;
            }

            int antes = alvo.getVida();

            alvo.receberDano(
                    b.bonusAoCausarDano(critico),
                    b.tipoDanoAdicional()
            );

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
