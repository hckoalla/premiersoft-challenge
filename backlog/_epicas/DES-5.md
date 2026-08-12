---
id: DES-5
title: "Extras (Diferenciais)"
type: epic
sistema: infra
created: "12/ago/26"
---
# DES-5 · Extras (Diferenciais)

Corresponde ao tópico 5 do desafio — diferenciais, não bloqueiam a entrega do MVP:
- Sugestões/Desenho da arquitetura.
- Autenticação das balanças (validar se a requisição é de uma balança autorizada).
- Retentativa e idempotência nas requisições da balança.
- Sugestão de como expandir e melhorar o processo.

Critérios de sucesso: a definir durante o refinamento socrático desta épica — cada
diferencial é aditivo e independente, pode ser priorizado (ou cortado) sem afetar as
épicas DES-1 a DES-4.

## Estado atual (12/ago/26)

Não iniciado como itens formais de backlog. Já existe uma nota de arquitetura sobre
escalabilidade horizontal (in-memory vs. Redis pra estado de estabilização por balança,
discutida ao longo do desenvolvimento de DES-3) que deve virar a base do item de
"Sugestões/Desenho da arquitetura" aqui.
