---
id: des1-transacao-transporte
title: "Transação de Transporte"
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
# des1-transacao-transporte · Transação de Transporte

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P0 | [DES-1](../../_epicas/DES-1.md) · Cadastros | persistencia |

> Como sistema, preciso registrar o ciclo de vida de uma transação de transporte (início na
> saída da filial, fim na pesagem), para que DES-3 saiba qual tipo de grão está sendo pesado
> por qual caminhão.

## Contexto
"Transação de transporte é a transação de compra e pesagem de grãos de um tipo para um
caminhão, início e fim" (PDF). Decisão do refinamento (12/ago/26):
- **Início** é registrado na criação (`POST`) — representa o caminhão saindo da filial rumo à
  fazenda, já com o tipo de grão que vai buscar.
- **Fim** é fechado **automaticamente por DES-3**, no momento em que a pesagem daquele
  caminhão (mesma placa) estabiliza — não é uma ação manual do CRUD. É nesse momento que
  DES-3 lê o `tipoGrao` da transação em aberto pra gravar na pesagem.

Consequência direta: um caminhão só pode ter **uma transação em aberto por vez** (mesma regra
de negócio que já rege a balança — não faz sentido duas transações simultâneas pro mesmo
caminhão).

## Critérios de aceitação
- `POST` cria uma transação com `caminhao`, `tipoGrao` e `filial` (todos obrigatórios,
  referenciando registros existentes de DES-1) e define `dataHoraInicio` automaticamente.
- Criar uma nova transação para um caminhão que já tem uma transação aberta (`dataHoraFim`
  nulo) é rejeitado.
- `GET` consulta (individual e listagem, com filtro por status aberta/fechada).
- `PUT`/`PATCH` permite corrigir `caminhao`/`tipoGrao`/`filial` **enquanto a transação
  estiver aberta**; depois de fechada (`dataHoraFim` preenchido) vira registro histórico
  imutável.
- `DELETE` só é permitido enquanto a transação estiver aberta; transação fechada nunca é
  removida (é o rastro que a pesagem referencia).
- `dataHoraFim` não é editável via CRUD — só é preenchido pelo fechamento automático (DES-3).

## Fora de escopo
- O fechamento automático em si (ler a transação aberta pela placa, setar `dataHoraFim`) é
  implementado como parte de DES-3, não aqui — este item cobre o CRUD e as validações de
  ciclo de vida.

## Abordagem técnica
- Entidade JPA `TransacaoTransporte` (`id`, `caminhao` `@ManyToOne`, `tipoGrao` `@ManyToOne`,
  `filial` `@ManyToOne`, `dataHoraInicio`, `dataHoraFim` nullable).
- Repository com `findByCaminhao_PlacaAndDataHoraFimIsNull(String placa)` — é essa a query
  que DES-3 vai usar pra achar a transação em aberto de um caminhão a partir da placa que
  vem no payload do ESP32.
- TDD: testes de repository (regra de "uma aberta por vez", query pela placa) e de
  controller (contrato REST + validações de ciclo de vida).

## Progresso
Concluído em 12/ago/26:
- `TransacaoTransporteService`/`TransacaoTransporteController`/DTOs, migração
  `V5__create_transacao_transporte.sql` (FK pras 3 outras tabelas de DES-1).
- Introduzida `ReferenciaInvalidaException` genérica (400) pras 3 referências desta história
  (caminhão, tipo de grão, filial) — mais enxuto que criar uma exceção por entidade
  referenciada, como tinha ficado em `BalancaService`/`ReferenciaFilialInvalidaException`.
- `TransacaoJaAbertaException` (409, regra de "uma aberta por vez") e
  `TransacaoFechadaException` (409, bloqueia edição/remoção de transação já fechada).
- Método `fechar()` já existe na entidade (seta `dataHoraFim`), pronto pra DES-3 chamar — só
  a orquestração de "achar a transação aberta pela placa e fechar" fica pra lá, como
  combinado no refinamento.
- 25 testes novos (service, controller, integração contra MariaDB real) — 103 no total no
  projeto.
- Validado manualmente via `curl`: ciclo completo (criar → bloqueio de segunda transação
  aberta pro mesmo caminhão → listar abertas → buscar → atualizar → remover), + referência
  inválida (400) e transação inexistente (404). Dado de teste limpo ao final.
- Chamadas de exemplo no Bruno em `bruno/desafio-balancas-api/transacoes-transporte/`.
- **DES-1 (Cadastros) está completa** — os 5 cadastros do tópico 1 do desafio têm CRUD
  implementado. Próximo passo natural: DES-3 (`des3-persistir-pesagem-estabilizada`), agora
  desbloqueada.
