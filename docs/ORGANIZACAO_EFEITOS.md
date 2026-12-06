# Organização dos efeitos

Base: Deck_Dungeons_comentado.zip. Alteração exclusivamente estrutural: 18 arquivos movidos, interface Efeito mantida na raiz. As regras, nomes de classes, assinaturas e comentários anteriores foram preservados. Os imports foram atualizados, inclusive referências qualificadas em Combate. O guia de efeitos e a arquitetura foram atualizados.

| Pacote | Responsabilidade |
|---|---|
| core.efeitos | Contrato Efeito |
| core.efeitos.buffs | Interface Buff e estados temporários especializados |
| core.efeitos.condicoes | Condicao e TipoCondicao |
| core.efeitos.imediatos | Dano, cura, compra, descanso, recuperação |
| core.efeitos.aplicadores | Receitas de aplicação de buffs e condições |

O wildcard de um pacote Java não inclui seus subpacotes. Importe as classes necessárias explicitamente. Não foram unificadas classes semelhantes, como EfeitoBuffCA e EfeitoBuff.

## Validação

- 61 arquivos Java na versão original e na reorganizada.
- Ambas compiladas com JDK 21, `--release 17 -encoding UTF-8 -Xlint:all -g:none`, sem erros ou avisos.
- 67 arquivos .class gerados em cada versão; não se espera identidade binária após mudança de nomes qualificados.
- Comparação dos 61 fontes ignorando package, imports e ajustando referências qualificadas: sem diferenças.
- Partida automática da versão reorganizada: término normal por derrota na sala 5, código de saída 0.
- Não havia suíte de testes no ZIP de entrada; nenhum teste de regressão anterior foi reexecutado. Não foi realizado teste manual integral.

Ao substituir o projeto, apague os antigos arquivos diretamente em core/efeitos (exceto Efeito.java) ou substitua toda a pasta core/efeitos pela nova. Não mantenha cópias antigas e novas. Atualize os demais arquivos Java e guias com os do ZIP e preserve a pasta .git local. Limpe a pasta de compilação antiga antes de recompilar.
