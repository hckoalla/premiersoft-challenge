---
id: des5-sugestao-expansao
title: "Sugestão de como expandir e melhorar o processo"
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
# des5-sugestao-expansao · Sugestão de expansão e melhoria do processo

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P3 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

> **Concluída via [des5-reescrever-readme](../done/des5-reescrever-readme/item.md)
> (12/ago/26)**: decisão do refinamento foi concentrar toda a documentação (arquitetura +
> sugestões) na seção ["Sugestões de expansão"](../../../README.md#sugestões-de-expansão) do
> `README.md`, em vez de um `docs/sugestoes-expansao.md` separado — o conteúdo pedido abaixo
> foi entregue lá.

> Como avaliador do desafio, quero ver sugestões concretas de próximos passos, pra entender
> que a solução foi pensada além do escopo mínimo entregue.

## Critérios de aceitação
- Documento em `docs/sugestoes-expansao.md` cobrindo, no mínimo: escala horizontal (estado
  em Redis), retentativa/idempotência do lado da balança (referenciando
  [des5-retentativa-idempotencia](../des5-retentativa-idempotencia/item.md)), e possíveis
  próximos relatórios/estatísticas além dos 3 já implementados em DES-4.
