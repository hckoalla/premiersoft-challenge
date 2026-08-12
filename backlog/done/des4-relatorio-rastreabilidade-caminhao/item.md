---
id: des4-relatorio-rastreabilidade-caminhao
title: "Relatório de rastreabilidade por caminhão"
type: story
status: done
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
| done | P1 | [DES-4](../../_epicas/DES-4.md) · Relatórios/Estatísticas | relatorios |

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

## Progresso (12/ago/26)
- `TransacaoTransporteRepository.findByCaminhao_PlacaOrderByDataHoraInicioAsc(placa)` —
  query derivada do Spring Data, sem precisar de `@Query` manual.
- A `Pesagem` não tem referência de volta pra `TransacaoTransporte` (o `@OneToOne` é dono do
  lado `Pesagem`), então `RelatorioRastreabilidadeCaminhaoService.gerar(placa)` busca as
  transações primeiro, depois todas as pesagens associadas numa única query
  (`PesagemRepository.findByTransacaoTransporte_IdIn(ids)`) e monta um `Map<transacaoId,
  Pesagem>` em memória — evita N+1 (uma query por transação) sem precisar de `JOIN FETCH`
  complexo.
- Caminhão sem histórico curto-circuita antes de consultar `PesagemRepository` (nada pra
  buscar) — coberto por teste unitário verificando que o mock nunca é chamado.
- `RelatorioRastreabilidadeCaminhaoController` no `GET /api/relatorios/rastreabilidade-caminhao?placa=...`.
- 10 testes novos (3 unitário de service, 2 de controller via `MockMvc`, 3 de integração em
  `TransacaoTransporteRepositoryIT` cobrindo ordenação/caminhão sem histórico, 1 em
  `PesagemRepositoryIT` pro filtro por IDs de transação) — 142 no total, todos passando
  (`mvn verify`).
- Validado ponta a ponta via `curl`: caminhão com 1 transação fechada+pesagem e 1 transação
  aberta sem pesagem — retornou as duas, na ordem certa, com `dataHoraFim`/`pesagem` nulos só
  na aberta; caminhão sem nenhuma transação retornou `[]`.
- Chamada Bruno adicionada em `relatorios/rastreabilidade-caminhao.bru`.
