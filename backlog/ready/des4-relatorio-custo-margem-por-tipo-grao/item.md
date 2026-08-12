---
id: des4-relatorio-custo-margem-por-tipo-grao
title: "Relatório de custo e margem por tipo de grão"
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
# des4-relatorio-custo-margem-por-tipo-grao · Custo e margem por tipo de grão

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P1 | [DES-4](../../_epicas/DES-4.md) · Relatórios/Estatísticas | relatorios |

> Depende de [des1-cadastro-tipo-grao](../des1-cadastro-tipo-grao/item.md) e
> [des3-persistir-pesagem-estabilizada](../des3-persistir-pesagem-estabilizada/item.md).

> Como gestor administrativo, quero ver quanto foi comprado, a quantidade disponível e a
> margem/preço de venda sugerido de cada tipo de grão, para identificar oportunidades de
> lucro (regra de negócio do desafio).

## Contexto
Fórmula da margem, fixada no refinamento (12/ago/26) — relativa entre os tipos de grão
cadastrados no momento da consulta:

```
margem(g) = 20% − ( (qtdDisponivel(g) − qtdMín) / (qtdMáx − qtdMín) ) × (20% − 5%)
```

`qtdMín`/`qtdMáx` = menor/maior `qtdDisponivel` entre todos os tipos de grão cadastrados
nesse instante. Grão mais escasso → 20% (teto); mais abundante → 5% (piso); os do meio
interpolam linear. Se só houver 1 tipo de grão, ou todos com a mesma quantidade
(`qtdMáx == qtdMín`), aplica margem padrão de 12,5% (ponto médio) — não há base de
comparação pra "escasso/abundante" nesse caso.

`qtdDisponivel(g)` é a soma do `pesoLiquido` de todas as pesagens já persistidas daquele
tipo de grão (ver [des3-persistir-pesagem-estabilizada](../des3-persistir-pesagem-estabilizada/item.md)) —
calculada sob demanda, não armazenada.

## Critérios de aceitação
- Endpoint de leitura retorna, por tipo de grão: `nome`, `precoCompraPorTonelada`,
  `quantidadeDisponivel` (soma calculada), `margemAplicada` (%, pela fórmula acima),
  `precoVendaSugerido` (`precoCompraPorTonelada × (1 + margemAplicada)`), `custoTotalComprado`
  (soma de `custoDaCarga` das pesagens daquele tipo).
- Tipo de grão sem nenhuma pesagem ainda: `quantidadeDisponivel = 0`, participa do cálculo de
  `qtdMín`/`qtdMáx` normalmente (pode empurrar outros grãos pra margem mais alta).
- Cálculo é sempre relativo ao estado atual — não é um valor armazenado, recalcula a cada
  chamada.

## Abordagem técnica
- Query de agregação (`SUM(pesoLiquido) GROUP BY tipoGrao`) sobre `Pesagem`.
- Serviço de domínio calcula a margem em memória sobre os resultados agregados (não dá pra
  fazer em SQL puro de forma legível — poucos tipos de grão esperados, custo aceitável em
  memória).
- TDD: testar a fórmula isoladamente (múltiplos grãos, 1 grão só, todos empatados) antes de
  integrar com a query real.
