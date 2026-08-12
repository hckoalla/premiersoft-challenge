---
id: des2-endpoint-recepcao-leituras
title: "Endpoint de recepção das leituras das balanças"
type: story
status: done
owner: ""
sistema: api
domain: DES-2
domain_title: "Recepção dos Dados das Balanças"
priority: P0
labels: [mvp]
created: "12/ago/26"
updated: "12/ago/26"
---
# des2-endpoint-recepcao-leituras · Endpoint de recepção das leituras

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P0 | [DES-2](../../_epicas/DES-2.md) · Recepção dos Dados das Balanças | api |

> Como balança (ESP32), quero enviar minhas leituras de peso via HTTP sem esperar resposta,
> para que o servidor central processe a estabilização mesmo com várias balanças enviando ao
> mesmo tempo.

## Contexto
Item retroativo: implementado antes da adoção formal do backlog/TDD (ver
[ia/prompts.md](../../../ia/prompts.md)), com testes automatizados escritos depois, também
de forma retroativa (12/ago/26).

## Critérios de aceitação
- `POST /api/balancas/leituras` recebe `{id, plate, weight}` (contrato fixo do protocolo do
  ESP32) e responde `202 Accepted` sem processamento síncrono pesado.
- JSON malformado é rejeitado com `400`, sem chamar a lógica de domínio.
- Múltiplas balanças enviando concorrentemente não perdem nem corrompem leituras — cada
  balança tem sua própria sessão de estabilização, isolada por lock próprio.

## Progresso
Implementado: [PesagemController](../../../src/main/java/com/serasa/desafio/api/PesagemController.java) +
[LeituraBalancaRequestDto](../../../src/main/java/com/serasa/desafio/api/dto/LeituraBalancaRequestDto.java).
Testado em [PesagemControllerTest](../../../src/test/java/com/serasa/desafio/api/PesagemControllerTest.java)
(contrato REST, JSON inválido) e na concorrência de múltiplas balanças em
[EstabilizacaoServiceTest](../../../src/test/java/com/serasa/desafio/core/EstabilizacaoServiceTest.java#L92)
(`balancasConcorrentesEstabilizamDeFormaIndependenteSemInterferencia`).

Falta: smoke test manual do usuário pra mover pra `done/`.
