---
id: des4-relatorio-volume-por-filial-balanca-periodo
title: "Relatório de volume pesado por filial/balança/período"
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
# des4-relatorio-volume-por-filial-balanca-periodo · Volume por filial/balança/período

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P1 | [DES-4](../../_epicas/DES-4.md) · Relatórios/Estatísticas | relatorios |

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

## Progresso (12/ago/26)
- Uma linha por par (filial, balança): cada filtro só estreita a cláusula `WHERE` da mesma
  query de agregação — filtrar por filial retorna todas as balanças daquela filial, filtrar
  por balança retorna uma única linha.
- `PesagemRepository.agregarVolumePorFilialBalanca(filialId, balancaId, dataInicio, dataFim)`:
  JPQL com `(:param IS NULL OR campo = :param)` pra cada filtro opcional — uma única query
  cobre os 2^4 combinações de filtro sem precisar de Criteria API/Specification.
  `AgregadoVolumePorFilialBalanca` (record) carrega o resultado bruto da agregação.
- `RelatorioVolumeService.gerar(...)` mapeia o agregado pro DTO público (`RelatorioVolumeDto`),
  escondendo os IDs internos (só nome da filial e código da balança saem na resposta).
  `RelatorioVolumeController` no `GET /api/relatorios/volume`, todos os 4 `@RequestParam`
  opcionais (`filialId`, `balancaId`, `dataInicio`, `dataFim` — `Instant` via
  `@DateTimeFormat(iso = DATE_TIME)`, formato `2026-01-01T00:00:00Z`).
- 10 testes novos (2 unitário de service, 3 de controller via `MockMvc`, 5 de integração
  contra MariaDB real cobrindo sem filtro, por filial, por balança, por período e período sem
  match) — 132 no total, todos passando (`mvn verify`).
- Validado ponta a ponta via `curl`: filial + balança + tipo de grão + transação + 20
  leituras simulando o ESP32 até estabilizar (peso líquido 2000 − 500 tara = 1500), relatório
  retornou a linha correta sem filtro e com cada filtro isoladamente; período sem pesagem no
  intervalo retornou `[]`. Dados de teste limpos do banco de dev depois.
- Chamadas Bruno adicionadas em `relatorios/`: `volume-por-filial-balanca-periodo.bru` (sem
  filtro) e `volume-com-filtros.bru` (com os 4 filtros, usando as vars `filialId`/`balancaId`
  já setadas pelas chamadas de cadastro).
