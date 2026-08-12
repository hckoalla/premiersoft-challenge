---
id: des5-cobertura-testes
title: "Cobertura de testes unitários (~90%)"
type: story
status: done
owner: ""
sistema: infra
domain: DES-5
domain_title: "Extras (Diferenciais)"
priority: P1
labels: [diferencial]
created: "12/ago/26"
updated: "12/ago/26"
---
# des5-cobertura-testes · Cobertura de testes unitários (~90%)

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P1 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

> Como avaliador do desafio, quero ver a cobertura de testes medida e alta, para confirmar
> que o TDD praticado ao longo do projeto realmente resultou numa suíte confiável, não só em
> testes que passam por acaso.

## Contexto
O projeto já tem uma suíte grande (120+ testes, unitário + integração contra MariaDB real),
construída em TDD desde o início — mas a cobertura nunca foi **medida** com uma ferramenta.
Essa história fecha esse ciclo: mede, acha os buracos reais, e fecha os que importam.

## Critérios de aceitação
- JaCoCo configurado no `pom.xml`, gerando relatório em `mvn test` (`target/site/jacoco/index.html`).
- Cobertura de linha ≥ 90% em `src/main/java`, medida pelo relatório.
- Lacunas reais fechadas com testes novos — não vale inflar número testando getter/setter
  trivial ou DTO sem lógica; o foco é branch de validação, cálculo ou tratamento de erro que
  ainda não tinha teste direto.
- `mvn test`/`mvn verify` continuam passando limpos depois.

## Fora de escopo
- Cobertura de `src/test/java` em si (não faz sentido medir teste testando teste).
- Gate de build que falha se cobertura cair abaixo de 90% — só medir e reportar por
  enquanto, não bloquear.

## Abordagem técnica
- Plugin `jacoco-maven-plugin`: goals `prepare-agent` (antes dos testes) e `report` (depois),
  ligados à fase `test`.
- Rodar `mvn test`, ler o relatório, priorizar por classe: provavelmente exceptions
  triviais (já cobertas indiretamente pelos testes de controller/service) têm 100% de graça;
  o esforço real vai pra branches condicionais em services (validações, casos de erro) que
  não tiveram um teste dedicado ainda.

## Progresso (12/ago/26)
- `jacoco-maven-plugin` 0.8.12 no `pom.xml`, `prepare-agent` (fase `initialize`) + `report`
  (fase `test`) — `mvn test` já gera `target/site/jacoco/index.html`, sem precisar de
  `mvn verify`.
- Cobertura de partida (antes de fechar lacunas): **95.22%** de linha — o projeto já estava
  bem coberto por causa do TDD praticado desde o início. `BRANCH_MISSED` era **zero** em
  todas as classes com lacuna, ou seja, nenhum `if`/validação sem teste — as lacunas reais
  eram **métodos inteiros nunca exercitados**, não branches esquecidos.
- Análise por método (via `jacoco.xml`) achou 8 lacunas reais, todas do mesmo padrão: os 5
  endpoints `GET /{id}` (Balança, Tipo de Grão, Filial, Caminhão, Transação de Transporte)
  só tinham teste do caminho de erro (404), nunca do caminho de sucesso (200) — e o
  `PUT /api/transacoes-transporte/{id}` só tinha teste do caso "fechada → 409", nunca do
  "atualiza com sucesso → 200". Além disso, `BalancaService.listar()` nunca tinha teste
  unitário direto (só indiretamente via `BalancaControllerTest`).
- 8 testes novos fechando essas lacunas (caminho feliz dos 5 `buscarPorId`, `atualizar` da
  transação de transporte, `BalancaService.listar()`).
- **Conscientemente não perseguidas** (por serem exatamente o que o critério de aceite pede
  pra evitar): construtores protegidos `() {}` exigidos pelo JPA em todas as entidades, e o
  `main()` de `DesafioBalancasApplication` — zero lógica, só boilerplate de framework.
- Resultado final: **96.88% de cobertura de linha** (466 de 481 linhas), **147 testes**
  passando (`mvn verify` limpo, unitário + integração contra MariaDB real).
