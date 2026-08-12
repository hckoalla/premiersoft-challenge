---
id: des1-cadastro-filial
title: "Cadastro de Filial"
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
# des1-cadastro-filial · Cadastro de Filial

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

> Como administrador do sistema, quero cadastrar, consultar, editar e remover filiais,
> para que balanças (DES-1) e transações de transporte (DES-1) possam ser associadas a uma
> filial específica.

## Contexto
O cenário do desafio descreve "diversas filiais pelo Brasil" — localização é o que
diferencia uma filial de outra, então o cadastro guarda cidade/UF além do nome.

## Critérios de aceitação
- CRUD completo (criar, consultar, editar, remover) via REST.
- Campos: `nome`, `cidade`, `uf` (todos obrigatórios).
- Remoção de uma filial referenciada por alguma Balança ou Transação de Transporte é
  bloqueada (integridade referencial).

## Abordagem técnica
- Entidade JPA `Filial` (`id` gerado pelo banco, `nome`, `cidade`, `uf`).
- Repository Spring Data JPA + controller REST com os 4 verbos.
- TDD: testes de repository e de controller (contrato REST + validação).

## Progresso
Concluído em 12/ago/26:
- `FilialService`/`FilialController`/DTOs. Remoção bloqueada via FK do banco (a mesma
  constraint que já existia em `balanca.filial_id`) — captura `DataIntegrityViolationException`
  e traduz pra `409 Conflict` via `FilialEmUsoException`.
- Separado em duas exceções distintas por semântica HTTP: `FilialNaoEncontradaException`
  (404 — busca direta por id inexistente) vs. `ReferenciaFilialInvalidaException` (400 —
  `filialId` inválido dentro de um payload de Balança). Antes dessa história as duas
  situações compartilhavam a mesma exceção, o que quebrava o status HTTP de uma das duas —
  corrigido junto com os testes de `BalancaService`/`BalancaController` que dependiam disso.
- 16 testes novos: `FilialServiceTest` (6), `FilialControllerTest` (7),
  `FilialRepositoryIT` (3, contra MariaDB real, incluindo o bloqueio de remoção por FK).
- Validado manualmente via `curl`: CRUD completo + os 3 casos de erro (nome em branco → 400,
  não encontrada → 404, remoção com balança vinculada → 409).
- Chamadas de exemplo no Bruno em `bruno/desafio-balancas-api/filiais/` — "Criar Filial"
  preenche `filialId` automaticamente, então não precisa mais semear a filial direto no
  banco pra testar o cadastro de Balança (`README.md` atualizado).
