---
id: des5-autenticacao-balancas
title: "Autenticação das balanças no endpoint de recepção"
type: story
status: ready
owner: ""
sistema: api
domain: DES-5
domain_title: "Extras (Diferenciais)"
priority: P2
labels: [diferencial]
created: "12/ago/26"
updated: "12/ago/26"
---
# des5-autenticacao-balancas · Autenticação das balanças

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P2 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | api |

> Depende de [des1-cadastro-balanca](../des1-cadastro-balanca/item.md) (campo `token`) e de
> [des2-endpoint-recepcao-leituras](../../qa/des2-endpoint-recepcao-leituras/item.md).

> Como empresa, quero que o endpoint de recepção só aceite leituras de balanças cadastradas
> e autenticadas, pra que ninguém injete pesagens falsas se descobrir a URL do endpoint.

## Contexto
O contrato do JSON é fixo (`{id, plate, weight}`, definido pelo protocolo do ESP32 no PDF) —
não dá pra adicionar um campo de token no corpo sem quebrar esse contrato. A autenticação
entra via **header HTTP** (`Authorization: Bearer <token>`), sem tocar no body.

O `token` é gerado automaticamente na criação da `Balanca` (DES-1) e pertence a uma balança
específica — não é um token genérico compartilhado por todas.

## Critérios de aceitação
- Requisição sem header `Authorization` ou com token que não existe em nenhuma `Balanca`
  cadastrada: `401 Unauthorized`, não processa a leitura (não chega no
  `EstabilizacaoService`).
- Requisição com token válido, mas cujo `id` no corpo **não bate** com o `codigo` da
  `Balanca` dona daquele token: `403 Forbidden` — evita que um token vazado de uma balança
  seja usado pra forjar leituras em nome de outra.
- Requisição com token válido e `id` do corpo batendo com o `codigo` da balança dona do
  token: processa normalmente (mesmo comportamento de hoje).

## Fora de escopo
- Rotação/regeneração de token — cadastro só gera na criação.
- Rate limiting ou bloqueio por tentativas de autenticação inválidas repetidas.

## Abordagem técnica
- Filtro/interceptor Spring (ou validação no início do `PesagemController`) que resolve a
  `Balanca` pelo `token` do header antes de repassar pro `EstabilizacaoService`.
- TDD: `PesagemControllerTest` ganha casos de header ausente, token inválido, token válido
  com `id` divergente, e o caso feliz.
