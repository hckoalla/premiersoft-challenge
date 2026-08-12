---
id: des1-cadastro-caminhao
title: "Cadastro de Caminhão"
type: story
status: done
owner: ""
sistema: persistencia
domain: DES-1
domain_title: "Cadastros"
priority: P0
labels: [mvp]
created: "12/ago/26"
updated: "12/ago/26"
---
# des1-cadastro-caminhao · Cadastro de Caminhão

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

> Como administrador do sistema, quero cadastrar, consultar, editar e remover caminhões,
> para que uma Transação de Transporte (DES-1) e uma leitura de balança (DES-2/DES-3) possam
> ser associadas a um caminhão conhecido pela placa.

## Contexto
O PDF do desafio só menciona a placa como atributo do caminhão (é o identificador usado no
protocolo do ESP32 e nas transações de transporte). Sem menção a modelo, capacidade ou outros
atributos — ficam fora de escopo até haver necessidade real.

## Critérios de aceitação
- CRUD completo (criar, consultar, editar, remover) via REST.
- Campo: `placa` (única, obrigatória).
- Tentativa de cadastrar placa duplicada é rejeitada.

## Fora de escopo
- Modelo, capacidade de carga ou qualquer outro atributo não mencionado no PDF.

## Abordagem técnica
- Entidade JPA `Caminhao` (`id` gerado pelo banco, `placa` String única).
- Repository Spring Data JPA + controller REST com os 4 verbos.
- TDD: testes de repository (unicidade da placa) e de controller (contrato REST + validação).

## Progresso
Concluído em 12/ago/26:
- `CaminhaoService`/`CaminhaoController`/DTOs, migração `V3__create_caminhao.sql`.
- Reaproveitado `CodigoDuplicadoException` (409) pra placa duplicada — mesmo conceito de
  "chave de negócio duplicada" já usado em Balança, sem criar uma exceção nova só pra isso.
- 16 testes novos (service, controller, integração contra MariaDB real) — 66 no total no
  projeto.
- Validado manualmente via `curl`: CRUD completo + os 3 casos de erro (placa em branco → 400,
  duplicada → 409, não encontrado → 404).
- Chamadas de exemplo no Bruno em `bruno/desafio-balancas-api/caminhoes/`.
