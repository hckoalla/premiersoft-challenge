---
id: des5-desenho-arquitetura
title: "Sugestões/Desenho da arquitetura"
type: spike
status: done
owner: ""
sistema: infra
domain: DES-5
domain_title: "Extras (Diferenciais)"
priority: P3
labels: [diferencial, documentacao]
created: "12/ago/26"
updated: "12/ago/26"
---
# des5-desenho-arquitetura · Sugestões/Desenho da arquitetura

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P3 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

> **Concluída via [des5-reescrever-readme](../done/des5-reescrever-readme/item.md)
> (12/ago/26)**: decisão do refinamento foi concentrar toda a documentação (arquitetura +
> sugestões) na seção "Arquitetura" do [README.md](../../../README.md#arquitetura), em vez
> de um `docs/arquitetura.md` separado — o conteúdo pedido abaixo foi entregue lá.

> Como avaliador do desafio, quero ver a arquitetura da solução desenhada e justificada, pra
> entender as decisões técnicas sem precisar ler todo o código.

## Contexto
Item de documentação, não de código — o PDF pede "sugestões/desenho da arquitetura" como
diferencial. Boa parte do conteúdo já existe espalhado nas decisões tomadas durante o
desenvolvimento (ex: janela deslizante vs. Redis pra escala horizontal, discutido durante
DES-3); esta história consolida isso num documento único.

## Critérios de aceitação
- Documento em `docs/arquitetura.md` cobrindo: visão geral dos componentes (API → domínio →
  persistência), o fluxo de uma pesagem do recebimento até o relatório, e a limitação
  conhecida de escala horizontal do estado de estabilização em memória (com a alternativa de
  Redis já discutida, sem implementá-la).
- Diagrama (Mermaid ou equivalente) do fluxo principal.

## Fora de escopo
- Implementar qualquer mudança de arquitetura sugerida (ex: mover estado pra Redis) — é só
  documentar a sugestão.
