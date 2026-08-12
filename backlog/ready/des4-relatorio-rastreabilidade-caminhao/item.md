---
id: des4-relatorio-rastreabilidade-caminhao
title: "Relatório de rastreabilidade por caminhão"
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
# des4-relatorio-rastreabilidade-caminhao · Rastreabilidade por caminhão

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P1 | [DES-4](../../_epicas/DES-4.md) · Relatórios/Estatísticas | relatorios |

> Depende de [des1-transacao-transporte](../des1-transacao-transporte/item.md) e
> [des3-persistir-pesagem-estabilizada](../des3-persistir-pesagem-estabilizada/item.md).

> Como gestor administrativo, quero ver o histórico completo de transporte e pesagens de um
> caminhão específico, para auditar seu uso ao longo do tempo.

## Critérios de aceitação
- Endpoint de leitura, por placa (ou id do caminhão), retorna todas as `TransacaoTransporte`
  daquele caminhão, ordenadas cronologicamente, cada uma com: tipo de grão, filial de
  origem, data/hora de início, data/hora de fim (se fechada), e a `Pesagem` vinculada quando
  existir (peso bruto, tara, peso líquido, custo da carga).
- Transações ainda abertas (sem pesagem) aparecem no histórico com `dataHoraFim` e `pesagem`
  nulos, não são omitidas.
- Caminhão sem nenhuma transação retorna lista vazia, não erro 404 (o caminhão existe, só
  não tem histórico ainda).

## Abordagem técnica
- Query em `TransacaoTransporte` filtrando por `caminhao.placa`, com `Pesagem` associada via
  o relacionamento `@OneToOne` já definido em
  [des3-persistir-pesagem-estabilizada](../des3-persistir-pesagem-estabilizada/item.md).
- TDD: testar caminhão com histórico misto (transações abertas e fechadas) e caminhão sem
  histórico.
