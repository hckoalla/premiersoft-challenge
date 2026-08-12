---
id: des4-relatorio-volume-por-filial-balanca-periodo
title: "Relatório de volume pesado por filial/balança/período"
type: story
status: ready
owner: ""
sistema: relatorios
domain: DES-4
domain_title: "Relatórios/Estatísticas"
priority: P1
labels: [mvp]
created: "12/ago/26"
updated: "12/ago/26"
---
# des4-relatorio-volume-por-filial-balanca-periodo · Volume por filial/balança/período

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P1 | [DES-4](../../_epicas/DES-4.md) · Relatórios/Estatísticas | relatorios |

> Depende de [des3-persistir-pesagem-estabilizada](../des3-persistir-pesagem-estabilizada/item.md).

> Como gestor administrativo, quero ver quanto peso passou por cada filial/balança num
> intervalo de datas, para entender o volume operacional da empresa.

## Critérios de aceitação
- Endpoint de leitura aceita filtros opcionais: `filialId`, `balancaId`, `dataInicio`,
  `dataFim`. Sem filtro de data, considera todo o histórico.
- Retorna peso líquido total (soma) e quantidade de pesagens, agrupado por filial e por
  balança dentro do período filtrado.
- Filtro de período sem nenhuma pesagem no intervalo retorna lista vazia, não erro.

## Abordagem técnica
- Query de agregação (`SUM(pesoLiquido)`, `COUNT(*)`) sobre `Pesagem`, agrupando por
  `balanca.filial` e por `balanca`, com filtro de `dataHora` opcional.
- TDD: testar os filtros isoladamente (sem filtro, só filial, só balança, intervalo de data
  vazio).
