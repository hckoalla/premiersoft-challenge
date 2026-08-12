---
id: des5-autenticacao-balancas
title: "Autenticação das balanças no endpoint de recepção"
type: story
status: done
owner: ""
sistema: api
domain: DES-5
domain_title: "Extras (Diferenciais)"
priority: P2
labels: [diferencial]
created: "12/ago/26"
updated: "12/ago/26"
---
# des5-autenticacao-balancas · Autenticação das balanças

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P2 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | api |

> Depende de [des1-cadastro-balanca](../des1-cadastro-balanca/item.md) (campo `token`) e de
> [des2-endpoint-recepcao-leituras](../../qa/des2-endpoint-recepcao-leituras/item.md).

> Como empresa, quero que o endpoint de recepção só aceite leituras de balanças cadastradas
> e autenticadas, pra que ninguém injete pesagens falsas se descobrir a URL do endpoint.

## Contexto
O contrato do JSON é fixo (`{id, plate, weight}`, definido pelo protocolo do ESP32 no PDF) —
não dá pra adicionar um campo de token no corpo sem quebrar esse contrato. A autenticação
entra via **header HTTP** (`Authorization: Bearer <token>`), sem tocar no body.

O `token` é gerado automaticamente na criação da `Balanca` (DES-1) e pertence a uma balança
específica — não é um token genérico compartilhado por todas.

## Critérios de aceitação
- Requisição sem header `Authorization` ou com token que não existe em nenhuma `Balanca`
  cadastrada: `401 Unauthorized`, não processa a leitura (não chega no
  `EstabilizacaoService`).
- Requisição com token válido, mas cujo `id` no corpo **não bate** com o `codigo` da
  `Balanca` dona daquele token: `403 Forbidden` — evita que um token vazado de uma balança
  seja usado pra forjar leituras em nome de outra.
- Requisição com token válido e `id` do corpo batendo com o `codigo` da balança dona do
  token: processa normalmente (mesmo comportamento de hoje).

## Fora de escopo
- Rotação/regeneração de token — cadastro só gera na criação.
- Rate limiting ou bloqueio por tentativas de autenticação inválidas repetidas.

## Abordagem técnica
- Filtro/interceptor Spring (ou validação no início do `PesagemController`) que resolve a
  `Balanca` pelo `token` do header antes de repassar pro `EstabilizacaoService`.
- TDD: `PesagemControllerTest` ganha casos de header ausente, token inválido, token válido
  com `id` divergente, e o caso feliz.

## Progresso (12/ago/26)
- Validação ficou num service dedicado, `AutenticacaoBalancaService.autenticar(authorizationHeader,
  idBalancaNoCorpo)`, chamado no início do `PesagemController.receberLeitura` — não usei
  filtro/interceptor Spring Security pra não trazer uma dependência nova só pra uma checagem
  simples; a validação em si já fica isolada num service, então a separação de camadas (HTTP
  no controller, regra de negócio no service) já estava garantida sem precisar disso.
- 2 exceções novas: `TokenInvalidoException` → 401 (header ausente, mal formatado, ou token
  que não existe em nenhuma balança), `BalancaDivergenteException` → 403 (token válido, mas
  `id` do corpo não bate com o `codigo` da balança dona do token). Mapeadas no
  `CadastroExceptionHandler`, mesmo padrão das exceções existentes.
- `BalancaRepository.findByToken(token)` novo, usado pra resolver a balança a partir do
  header `Authorization: Bearer <token>`.
- 13 testes novos: 5 unitário do `AutenticacaoBalancaService` (header ausente, mal formatado,
  token inexistente, `id` divergente, caso feliz), 4 no `PesagemControllerTest` (401 sem
  header, 401 token inválido, 403 divergente, mais o ajuste dos 3 testes existentes pra
  passar o header), 2 de integração em `BalancaRepositoryIT` (busca por token existe/não
  existe) — 157 testes no total, 97.01% de cobertura de linha.
- Validado ponta a ponta via `curl` os 4 cenários do critério de aceite: sem header → 401,
  token inexistente → 401, token válido com `id` de outra balança → 403, token válido com
  `id` correspondente → 202 (comportamento igual ao de antes).
- Bruno: `criar-balanca.bru` agora guarda `balancaToken` na resposta; as 20 chamadas de
  `pesagem/leitura-XX.bru` ganharam o header `Authorization: Bearer {{balancaToken}}` (senão
  quebrariam com 401 depois dessa história); 2 chamadas novas (`leitura-sem-token.bru`,
  `leitura-token-divergente.bru`) demonstrando os cenários negativos.
