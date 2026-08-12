---
id: des5-cobertura-testes
title: "Cobertura de testes unitários (~90%)"
type: story
status: ready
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
| ready | P1 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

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
