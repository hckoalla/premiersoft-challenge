---
id: des5-retentativa-idempotencia
title: "Retentativa e idempotência nas requisições da balança (sugestão, não implementado)"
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
# des5-retentativa-idempotencia · Retentativa e idempotência (sugestão)

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P3 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

> Decisão do refinamento (12/ago/26): este diferencial fica **só como sugestão
> documentada**, sem implementação — priorizado abaixo de
> [des5-autenticacao-balancas](../des5-autenticacao-balancas/item.md).

## Contexto
O protocolo é fire-and-forget (a balança não espera resposta), então retentativa teria que
ser implementada no firmware do ESP32 — fora do controle deste backend. Do lado do servidor,
"idempotência" nesse cenário é menos sobre rejeitar duplicatas exatas (o peso muda a cada
100ms, então dois envios nunca são idênticos) e mais sobre a garantia que já existe:
`EstabilizacaoService` só persiste **uma vez** por pesagem estabilizada, então reenvios
(mesmo que cheguem fora de ordem ou duplicados) não geram pesagens duplicadas no banco — a
proteção "de fato" já é a máquina de estados de DES-3.

## Critérios de aceitação
- Documentar na seção "Sugestões de expansão" do README (ver
  [des5-reescrever-readme](../des5-reescrever-readme/item.md)): por que a garantia de
  "exatamente uma vez" já vem de graça da máquina de estados de estabilização, e o que
  faltaria pra retentativa de verdade (ex: a balança guardar localmente a última leitura
  enviada com sucesso e reenviar em caso de falha de rede, com um identificador de sequência
  pra o servidor descartar reenvios da mesma leitura já processada).

## Progresso (12/ago/26)
Documentado na seção "Sugestões de expansão" do [README.md](../../../README.md#retentativa-e-idempotência-do-lado-da-balança),
junto com `des5-reescrever-readme`.
