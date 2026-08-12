---
id: des1-cadastro-tipo-grao
title: "Cadastro de Tipo de Grão"
type: story
status: ready
owner: ""
sistema: persistencia
domain: DES-1
domain_title: "Cadastros"
priority: P0
labels: [mvp]
created: "12/ago/26"
updated: "12/ago/26"
---
# des1-cadastro-tipo-grao · Cadastro de Tipo de Grão

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

> Como administrador do sistema, quero cadastrar, consultar, editar e remover tipos de grão,
> para que as pesagens (DES-3) e os relatórios (DES-4) tenham de onde resolver o preço de
> compra de cada grão.

## Contexto
Cada tipo de grão tem um preço de compra por tonelada (premissa do desafio). A quantidade
disponível na doca — usada pra calcular a margem de lucro (5%–20%, inversamente proporcional
à quantidade disponível) — **não é um campo armazenado aqui**: é calculada por agregação
sobre as pesagens estabilizadas (DES-3), no momento de gerar relatórios (DES-4). Decisão
tomada explicitamente pra evitar um contador mutável sendo escrito por pesagens concorrentes
do mesmo tipo de grão — ver discussão na sessão de refinamento (12/ago/26). Não existe
endpoint de "venda"/consumo de estoque nesse desafio: a soma de peso líquido pesado é sempre
crescente, usada só em reports.

## Critérios de aceitação
- CRUD completo (criar, consultar, editar, remover) via REST.
- Campos: `nome`, `precoCompraPorTonelada`.
- `precoCompraPorTonelada` > 0 (validação).
- Remoção de um tipo de grão referenciado por alguma Transação de Transporte é bloqueada
  (integridade referencial) — não é soft-delete nesse MVP.

## Fora de escopo
- Campo de quantidade disponível/estoque — é calculado sob demanda (ver DES-4), não
  armazenado aqui.
- Endpoint de venda/consumo de grão — não faz parte do desafio.
- Cálculo de preço de venda/margem — fica em DES-4 (Relatórios).

## Abordagem técnica
- Entidade JPA `TipoGrao` (`id`, `nome`, `precoCompraPorTonelada`).
- Repository Spring Data JPA padrão + controller REST com os 4 verbos.
- TDD: testes de repository (persistência) e de controller (contrato REST + validação).
