---
id: des5-sugestao-teste-carga
title: "Sugestão de teste de carga/volume para os endpoints (documentação, não implementado)"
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
# des5-sugestao-teste-carga · Sugestão de teste de carga/volume

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P3 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

> Como avaliador do desafio, quero ver que a solução foi pensada pra volume real de
> tráfego (várias balanças enviando a cada 100ms), mesmo que o teste de carga em si não
> tenha sido executado nesta rodada.

## Contexto
Decisão do refinamento (12/ago/26): assim como
[des5-retentativa-idempotencia](../des5-retentativa-idempotencia/item.md), este item fica
**só como sugestão documentada**, sem implementação — o pedido explícito do usuário foi
"aqui eu quero sugestões", não um plano de execução.

O cenário de carga real do desafio é conhecido: N balanças, cada uma mandando uma leitura a
cada 100ms enquanto há caminhão presente (até ~20 leituras/2s por estabilização). O
endpoint de recepção (`POST /api/pesagem/leituras`, DES-2) é o que sofre essa carga —
os demais (cadastros, relatórios) são de uso esporádico/administrativo.

## Critérios de aceitação
- Documentar (na seção "Sugestões de expansão" do README, ver
  [des5-reescrever-readme](../des5-reescrever-readme/item.md)) uma proposta de teste de
  carga cobrindo:
  - **Ferramenta**: k6 ou Gatling — preferência por k6 pela simplicidade de script
    (JavaScript) e output direto de percentis (p95/p99), relevante porque o endpoint é
    fire-and-forget e não pode acumular latência sob concorrência.
  - **Cenário principal**: simular M balanças concorrentes (ex: 50, 200, 1000), cada uma
    enviando uma sequência de ~20 leituras a 100ms de intervalo (replicando o comportamento
    real do ESP32), medindo throughput e p95/p99 de latência do endpoint de recepção.
  - **Cenário de estabilização sob concorrência**: validar que o `SessaoBalanca` (estado em
    memória, por balança) não sofre race condition quando várias leituras da mesma balança
    chegam em sequência rápida — já é implicitamente coberto pelo cenário principal, mas
    vale isolar como métrica própria (taxa de estabilizações corretas vs. leituras enviadas).
  - **Métrica de sucesso sugerida**: p95 < 100ms no endpoint de recepção (tem que ser mais
    rápido que o intervalo de envio da balança, senão leituras começam a se acumular), sem
    erros 5xx sob a carga simulada.
  - **Limitação a documentar**: o estado de estabilização em memória (`ConcurrentHashMap`
    ou equivalente, por instância) significa que o teste de carga só é representativo com
    1 réplica da aplicação — testar múltiplos pods exigiria primeiro resolver o
    compartilhamento de estado (Redis), já discutido como sugestão de expansão separada.

## Fora de escopo
- Escrever e executar os scripts de k6/Gatling — é só a sugestão de abordagem, documentada.

## Progresso (12/ago/26)
Documentado na seção "Sugestões de expansão" do [README.md](../../../README.md#sugestão-de-teste-de-cargavolume),
junto com `des5-reescrever-readme`.
