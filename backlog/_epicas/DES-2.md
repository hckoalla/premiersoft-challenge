---
id: DES-2
title: "Recepção dos Dados das Balanças"
type: epic
sistema: api
created: "12/ago/26"
---
# DES-2 · Recepção dos Dados das Balanças

Corresponde ao tópico 2 do desafio: endpoint HTTP que recebe as leituras do ESP32
(`{id, plate, weight}`, a cada 100ms enquanto houver caminhão na balança, fire-and-forget).
"Considere que todas as balanças podem enviar dados simultaneamente."

Critérios de sucesso:
- Endpoint `POST` recebe exatamente o payload do protocolo (`id`, `plate`, `weight`).
- Suporta múltiplas balanças enviando concorrentemente sem perda ou corrupção de dados.
- Responde rápido, coerente com o padrão fire-and-forget do ESP32 (não trava esperando
  processamento pesado).

## Estado atual (12/ago/26)

Implementado: [PesagemController](../../src/main/java/com/serasa/desafio/api/PesagemController.java)
(`POST /api/balancas/leituras`, retorna `202 Accepted`) repassando pro
[EstabilizacaoService](../../src/main/java/com/serasa/desafio/core/EstabilizacaoService.java).
Validado manualmente via `curl` com leituras concorrentes simulando o ESP32, e agora também
por [PesagemControllerTest](../../src/test/java/com/serasa/desafio/api/PesagemControllerTest.java)
(testes retroativos, escritos em 12/ago/26 — exceção combinada com o usuário, código não foi
construído test-first).

Ainda não existe item formal `des2-*` no backlog (`ready/in-progress/qa`) — este endpoint
cobre só o recebimento; falta refinar junto com o usuário se DES-2 também deve validar a
existência da balança (relaciona com DES-1) antes de aceitar a leitura.
