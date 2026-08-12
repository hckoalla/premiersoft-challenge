---
id: des1-cadastro-balanca
title: "Cadastro de Balança"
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
# des1-cadastro-balanca · Cadastro de Balança

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

> **Nota de implementação (12/ago/26):** Balança tem FK obrigatória pra Filial, e
> `des1-cadastro-filial` ainda não foi implementado. Decisão: criar só a entidade JPA
> `Filial` (sem CRUD REST) nesta branch, o suficiente pra Balança compilar e persistir. Sem
> endpoint de Filial ainda, o teste manual via Bruno depende de uma Filial semeada
> diretamente no banco (ver instruções no PR).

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
  [des5-autenticacao-balancas](../../done/des5-autenticacao-balancas/item.md)).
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

## Progresso
Concluído em 12/ago/26:
- `Filial`/`FilialRepository` mínimos (sem CRUD REST — fica pra `des1-cadastro-filial`),
  `Balanca`/`BalancaRepository`/`BalancaService`/`BalancaController`, migrações Flyway
  (`V1__create_filial.sql`, `V2__create_balanca.sql`).
- 19 testes: `BalancaServiceTest` (7, Mockito), `BalancaControllerTest` (9, `@WebMvcTest`),
  `BalancaRepositoryIT` (3, contra MariaDB real via `docker-compose`, não Testcontainers —
  ver gotcha em `backlog/README.md`).
- Validado manualmente via `curl` o CRUD completo (criar, listar, buscar, atualizar, remover)
  + os 3 casos de erro (código duplicado → 409, filial inexistente → 400, não encontrada →
  404).
- Chamadas de exemplo no Bruno em `bruno/desafio-balancas-api/balancas/` (criar, listar,
  buscar, atualizar, remover) — variável `filialId` no ambiente `local.bru`, precisa apontar
  pra uma Filial existente (sem CRUD de Filial ainda, semear direto no banco).
- No caminho: configurado Maven Failsafe (`*IT.java` só roda em `mvn verify`). Por questões
  de ambiente, o projeto segue apenas com Java 17 (ver `backlog/README.md#gotchas-conhecidos`).
