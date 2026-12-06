# 3 — Guia de efeitos e buffs

**Efeito** é receita compartilhável; **Buff** é estado vivo criado para o ator. A interface Efeito possui aplicar(usuario, alvo, carta) e descrever(usuario, carta). A primeira modifica o jogo; a segunda apenas descreve. O método default de Buff não faz nada ou retorna um valor neutro; ativo é obrigatório.

## Construtores disponíveis

Nos exemplos abaixo, `Dados(2, 8)` significa 2d8. As chamadas são argumentos de `.efeito(...)` do Builder; inclua `new`.

| Classe e parâmetros | Uso |
|---|---|
| EfeitoDano(dados, tipoDano) | Dano imediato somando modificador do atributo da carta |
| EfeitoDano(dados, tipoDano, atributo) | Atributo explícito no dano; null desativa modificador do dano |
| EfeitoDano(dados, tipoDano, atributo, ataques) | Número de acertos testados separadamente pelo resolvedor |
| EfeitoDano(dados, tipoDano, atributo, ataques, dadosExtra) | Dados adicionais do mesmo tipo, em cada acerto |
| EfeitoDanoArea(dados, tipoDano, atributoSalvaguarda) | CD pelo atributo da carta, defesa pelo atributo passado, metade do dano se resistir; atualmente um alvo |
| EfeitoCura(dado) | Dados + atributo da carta se houver |
| EfeitoCura(dado, atributo) | Modificador explícito ou da carta se null |
| EfeitoCura(dado, atributo, bonusFixo) | Soma valor fixo |
| EfeitoCura(dado, atributo, bonusFixo, somaNivel) | true soma nível do usuário se herói |
| EfeitoBuffCA(valor, turnos) | Novo BuffCA no alvo |
| EfeitoBuff(tipo, valor, consumivel, noUsuario) | Condição por 2 turnos |
| EfeitoBuff(tipo, valor, consumivel, noUsuario, turnos) | Condição com duração explícita |
| EfeitoBuff(tipo, valor, atributoDoValor, consumivel, noUsuario) | Soma modificador ao valor, duração 2 |
| EfeitoBuff(tipo, valor, atributoDoValor, consumivel, noUsuario, turnos) | Todos os parâmetros |
| EfeitoAplicarBuff(fabrica) | Supplier que cria novo Buff em cada chamada |
| EfeitoDanoExtra(dado, tipo, usos) | Dano adicional limitado por usos, sem duração em turnos |
| EfeitoDanoExtra(dado, tipo, usos, turnos) | Expira por usos ou turnos; -1 significa sem limite por turnos |
| EfeitoDanoPorTurno(dano, tipoDano, turnos) | Aplica dano no início do turno do alvo |
| EfeitoComprar(quantidade) | Compra até quantidade, respeitando mão e deck; apenas usuário Heroi |
| EfeitoRelembrar() | Recupera magia aleatória do cemitério para deck do usuário |
| EfeitoDescanso() | Descanso curto do usuário e alvo, uma vez se forem o mesmo |

### Exemplo: ataque simples e ataque múltiplo

```java
.atributo(Atributo.FORCA)
.efeito(new EfeitoDano(new Dados(2, 6), TipoDano.CONTUNDENTE))
```

2d6 em um ataque. Para dois ataques, cada qual com 1d6 e seu próprio teste, use `new EfeitoDano(new Dados(1, 6), TipoDano.CONTUNDENTE, Atributo.FORCA, 2)`. A contagem de ataques é interpretada por ResolvedorAcao, não por `EfeitoDano.aplicar` isoladamente. Crítico rola dados uma segunda vez, não dobra o modificador fixo. O parâmetro `null` no dano não retira atributo da carta do teste de acerto.

### Exemplo: condição genérica

```java
.efeito(new EfeitoBuff(
    TipoCondicao.BONUS_CA,  // tipo
    4,                     // valor fixo
    false,                 // consumivel: não acaba ao usar
    true,                  // noUsuario: aplica em quem joga
    2                      // turnos
))
```

| TipoCondicao | Comportamento atual |
|---|---|
| BONUS_CA | Soma valor à CA enquanto ativa |
| VANTAGEM_ACERTO | Vantagem do atacante |
| VANTAGEM_CONTRA | Vantagem de quem ataca o portador |
| DESVANTAGEM_CONTRA | Desvantagem de quem ataca o portador |
| BONUS_PROXIMA_MAGIA | Bônus fixo de dano de próxima magia, consumido pelo fluxo de magia ofensiva |
| BENCAO | +1d4 no acerto de cartas ATAQUE |

`consumivel` é consultado por Ator.usarCondicao para condições de ataque. O consumo de bônus de próxima magia é tratado separadamente; Bênção é consultada sem consumo por ataque. A descrição não executa consumo. EfeitoBuffCA e EfeitoBuff(BONUS_CA,...) têm finalidade parecida, mas criam classes de buff diferentes; não foram unificados.

### Exemplo: atributo por Supplier

```java
.efeito(new EfeitoAplicarBuff(
    () -> new BuffAtributo(Atributo.FORCA, 2, 3)
))
```

`() ->` é uma função sem argumentos. Supplier.get executa essa função no momento de aplicar, criando nova instância. `? extends Buff` aceita qualquer classe que implemente Buff. Não reutilize uma instância pronta. O EfeitoAplicarBuff não sobrescreve descrever nesta versão.

## Classes de estado

| Classe | Estado | Quando muda |
|---|---|---|
| BuffCA(valor, turnos) | Valor de CA e duração | Fim do turno; CA calculada na consulta |
| BuffAtributo(atributo, valor, turnos) | Bônus e duração | Soma ao aplicar, subtrai ao expirar; desconto no fim |
| BuffDanoExtra(dado, tipo, usos[, turnos]) | Usos e duração | Consome ao causar dano; desconto no fim se limitado |
| BuffDanoPorTurno(dano, tipoDano, turnos[, fonte]) | Duração e fonte opcional | Dano e desconto no início; registra dano na fonte se existir |
| Condicao(tipo, nome, valor, fonte, consumivel[, turnos]) | Tipo, valor e duração | Fim do turno ou consumo quando a mecânica a consultar |

Interface Buff: aoAplicar, aoExpirar, aoIniciarTurno, aoFinalizarTurno, renovarDuracao, ativo, getTurnosRestantes, getUsosRestantes, bonusCA, bonusAoCausarDano e tipoDanoAdicional. -1 indica ausência de limite correspondente. Renovar não soma bônus nem recupera usos existentes. Ator controla o relógio e a remoção, não o catálogo.

## Organização dos pacotes (aplicada)

- `core.efeitos`: contrato `Efeito`.
- `core.efeitos.buffs`: contrato `Buff` e estados temporários especializados.
- `core.efeitos.condicoes`: `Condicao` e `TipoCondicao`.
- `core.efeitos.imediatos`: dano, cura, compra, recuperação e descanso.
- `core.efeitos.aplicadores`: efeitos que criam e aplicam buffs ou condições.

Para cadastrar cartas, importe as classes dos respectivos subpacotes. O wildcard `import core.efeitos.*;` não inclui subpacotes. Nenhuma assinatura de método ou regra de combate foi alterada.

Exemplo de imports:

```java
import core.efeitos.imediatos.EfeitoDano;
import core.efeitos.aplicadores.EfeitoBuffCA;
import core.efeitos.buffs.BuffAtributo;
import core.efeitos.aplicadores.EfeitoAplicarBuff;
```
