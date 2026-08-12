---
id: des1-cadastro-filial
title: "Cadastro de Filial"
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
# des1-cadastro-filial · Cadastro de Filial

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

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
