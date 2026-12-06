# Deck Dungeons — revisão de legibilidade

Esta edição parte exatamente do ZIP enviado, sem mudanças de mecânica, assinatura, constantes, strings do jogo, imports ou pacotes. Foram feitos ajustes de espaços/linhas e comentários em Java. O README e os documentos existentes foram preservados. O diretório .git original não foi incluído no ZIP de entrega; mantenha o seu repositório local e copie os fontes e guias por cima dele, se desejar.

## Ordem de leitura

1. [Atores, heróis, jogadores e inimigos](GUIA_ATORES.md)
2. [Cartas, mão, cemitério e descrição](GUIA_CARTAS.md)
3. [Efeitos e buffs: construtores e exemplos](GUIA_EFEITOS_E_BUFFS.md)
4. [Combate, progressão, utilitários](GUIA_COMBATE_E_PROGRESSAO.md) — depois dos primeiros.

## Pendências observadas (sem correção nesta edição)

- Limite da mão 7, compra inicial em Heroi ainda 5; completar no primeiro turno chega a 7 se houver deck.
- String descricao já está em Carta e no catálogo, mas o terminal exibe DescricaoCarta.descrever, não getDescricao.
- Salvaguardas cadastradas concedem vantagem, não proficiência; bônus de iniciativa legado não participa da iniciativa atual.
- EfeitoDanoArea recebe um único alvo. Golpe Atordoante não atordoa. Afinidades de dano ainda pendentes.
- Duas formas de aplicar CA coexistem; a chave de renovação considera classe e tipo. Não unificamos.

## Validação

Compilação original e revisada com javac 21, --release 17, -encoding UTF-8, -Xlint:all e -g:none. Comparação binária de todos os .class sem informação de depuração; ver RELATORIO_REVISAO.md. Não foram introduzidos novos sistemas nem feita reorganização de pacotes. A revisão não demonstra ausência de bugs preexistentes.
