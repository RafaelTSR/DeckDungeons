# Atualização após confirmação de regras

- Catálogo preservado: 8 armas, 13 técnicas, 11 magias, 2 itens, 4 eventos (38 cartas).
- Terminal: nome, PA, categoria, alvo, resolução, dados, modificadores atuais, tipo de dano, cura, condições, duração e usos, conforme o efeito. Descrições não rolam dados. O ataque de reserva também é descrito.
- Buffs comuns e condições expiram no final do turno do portador. Buff aplicado ou renovado durante o próprio turno não perde duração naquele encerramento. Dano contínuo causa dano e desconta duração no início, inclusive em inimigos. Buff consumível também expira quando seus usos acabam.
- Mesma carta (ID), classe de buff e tipo de condição no mesmo alvo: renova duração, preserva bônus e usos restantes. Cartas diferentes podem acumular. Adicionar buffs diretamente sem carta continua independente (uso programático); para cartas use adicionarBuff(buff,carta). A regra de identificação pode ser refinada quando houver cartas com múltiplos buffs da mesma classe para um alvo.
- Sem proficiência; iniciativa pelo valor de Destreza, D20 só desempata. Nenhuma mudança nas estatísticas.
- Cemitério e regras de recuperação preservados. Armas usadas continuam no cemitério até decisão posterior.
- GDD original e MESCLA.md são históricos; este arquivo registra as regras novas, assim como README e ARQUITETURA atualizados.
- Compilação JDK 21 com --release 17 e -Xlint:all. Testes em testes/resultado.txt; 12 combates automáticos inclusos. Não foi feito balanceamento nem teste manual completo do console.
