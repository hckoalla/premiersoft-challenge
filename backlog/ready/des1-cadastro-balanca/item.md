---
id: des1-cadastro-balanca
title: "Cadastro de Balança"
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
# des1-cadastro-balanca · Cadastro de Balança

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| ready | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

> Como administrador do sistema, quero cadastrar, consultar, editar e remover balanças
> (com sua tara e a filial a que pertencem), para que DES-3 tenha de onde resolver a tara na
> hora de persistir uma pesagem estabilizada.

## Contexto
Existem dois identificadores diferentes aqui, e é importante não confundir os dois:
- `id` técnico — chave primária gerada pelo banco (uso interno, relacionamentos).
- `codigo` — a chave de negócio, o valor **exato** que o ESP32 manda no campo `"id"` do JSON
  (`{"id": "...", "plate": "...", "weight": ...}`). É por esse campo que DES-3 vai localizar
  a balança e sua tara, não pelo `id` técnico.

Balança pertence a uma Filial (relacionamento obrigatório) — decisão confirmada no
refinamento de 12/ago/26.

## Critérios de aceitação
- CRUD completo (criar, consultar, editar, remover) via REST.
- Campos: `codigo` (String, único, obrigatório), `tara`, `filial` (relacionamento
  obrigatório com uma Filial existente), `token` (String, gerado automaticamente na
  criação — usado pra autenticação da balança em
  [des5-autenticacao-balancas](../../ready/des5-autenticacao-balancas/item.md)).
- `tara` >= 0 (validação).
- Tentativa de cadastrar `codigo` duplicado é rejeitada.
- Tentativa de associar a uma filial inexistente é rejeitada.
- `token` não é aceito no `POST`/`PUT` (é sempre gerado pelo servidor, nunca definido pelo
  cliente) — regeneração de token fica fora de escopo por enquanto.

## Abordagem técnica
- Entidade JPA `Balanca` (`id` Long gerado pelo banco, `codigo` String única, `tara`,
  `filial` `@ManyToOne` obrigatório, `token` String única gerada no `@PrePersist`, ex.
  `UUID.randomUUID()`).
- Repository Spring Data JPA com `findByCodigo(String codigo)` — método que DES-3 vai usar
  pra resolver a tara a partir do `id` que chega no payload do ESP32.
- TDD: testes de repository (unicidade de `codigo`, FK obrigatória) e de controller.
