---
id: des5-reescrever-readme
title: "Reescrever o README com tudo que o projeto alcança + arquitetura + sugestões de expansão"
type: story
status: qa
owner: ""
sistema: infra
domain: DES-5
domain_title: "Extras (Diferenciais)"
priority: P2
labels: [diferencial, documentacao]
created: "12/ago/26"
updated: "12/ago/26"
---
# des5-reescrever-readme · Reescrever o README

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| qa | P2 | [DES-5](../../_epicas/DES-5.md) · Extras (Diferenciais) | infra |

> Como avaliador do desafio, quero abrir o README e entender rapidamente o que o projeto
> resolve, como rodar, o que já foi entregue e como a solução foi pensada — sem precisar
> vasculhar o backlog ou o código pra montar esse quadro sozinho.

## Contexto
O README atual só tem instruções de setup e uma seção "Expansão" curta, escrita antes do
projeto praticamente inteiro existir. Desde então: DES-1 a DES-4 foram implementados, a
arquitetura hexagonal (`PesagemEstabilizadaListener`) foi decidida, e várias discussões
técnicas relevantes (janela deslizante vs. Redis, cálculo de margem, decisão de não
armazenar `quantidadeDisponivel`) só existem espalhadas no histórico de commits/backlog.

Esta história **substitui** as duas histórias de documentação que existiam separadas —
[des5-desenho-arquitetura](../../cancelled/des5-desenho-arquitetura/item.md) e
[des5-sugestao-expansao](../../cancelled/des5-sugestao-expansao/item.md) — que previam
arquivos `docs/arquitetura.md` e `docs/sugestoes-expansao.md` separados. Decisão do
refinamento (12/ago/26): concentrar tudo no `README.md` em vez de fragmentar em `docs/`,
porque é o primeiro (e provavelmente único) arquivo que um avaliador externo vai abrir.

## Critérios de aceitação
- Seção **"O que o projeto faz"**: domínio do desafio (balança → estabilização → pesagem →
  transação de transporte), resumida sem jargão de implementação.
- Seção **"O que foi entregue"**: mapeada por tópico do PDF (1 a 6), com o que está feito e
  o que ficou como diferencial/sugestão — refletindo o estado real do backlog no momento da
  escrita (`backlog/BACKLOG.md`), não uma lista fixa que vai ficar desatualizada.
- Seção **"Arquitetura"**: visão geral dos componentes (API → domínio → persistência), o
  fluxo de uma pesagem do recebimento até a estabilização e persistência, a decisão de porta
  (`PesagemEstabilizadaListener`) e por que existe, e a limitação conhecida de escala
  horizontal do estado de estabilização em memória (com a alternativa de Redis já discutida
  durante DES-3, sem implementá-la). Diagrama Mermaid do fluxo principal.
- Seção **"Sugestões de expansão"**: escala horizontal (Redis), retentativa/idempotência do
  lado da balança (conteúdo de [des5-retentativa-idempotencia](../des5-retentativa-idempotencia/item.md)),
  e possíveis próximos relatórios além dos já implementados em DES-4.
- Seção de setup existente (pré-requisitos, `docker compose`, `mvn verify`, Bruno) revisada
  e mantida — hoje já está correta, só precisa ser reencaixada na nova estrutura.
- README final deve ser navegável (sumário/links internos), não um bloco único de texto.

## Fora de escopo
- Criar arquivos `docs/*.md` separados — tudo concentrado no README, conforme decisão acima.
- Implementar qualquer sugestão de expansão descrita (Redis, retentativa) — é só documentar.

## Abordagem técnica
- Reescrever `README.md` do zero mantendo a seção de setup como está (já validada).
- Puxar conteúdo técnico das decisões já tomadas ao longo da conversa/commits (não repetir
  trabalho de design, só consolidar e explicar).
- Diagrama Mermaid renderiza nativamente no GitHub — usar bloco ` ```mermaid `.

## Progresso (12/ago/26)
- `README.md` reescrito com sumário navegável e 6 seções: O que o projeto faz, O que foi
  entregue (mapeado pelos 6 tópicos do PDF, tabela dos 3 endpoints de relatório), Como rodar
  (setup mantido, só reencaixado), Arquitetura, Testes, Sugestões de expansão.
- Seção Arquitetura: diagrama Mermaid `sequenceDiagram` do fluxo completo de uma leitura
  (ESP32 → autenticação → estabilização → persistência), decisão de porta
  (`PesagemEstabilizadaListener`) e por quê, decisão de não armazenar `quantidadeDisponivel`
  como contador, e a limitação conhecida de escala horizontal (estado em memória).
- Seção Sugestões de expansão absorve o conteúdo de
  [des5-retentativa-idempotencia](../../ready/des5-retentativa-idempotencia/item.md) e
  [des5-sugestao-teste-carga](../../ready/des5-sugestao-teste-carga/item.md) — as duas
  histórias têm como único critério de aceite "documentar nessa seção do README", então
  ficam concluídas junto com esta.
- Seção "O que foi entregue" reflete o estado real do backlog no momento da escrita
  (`backlog/BACKLOG.md`): tópicos 1, 4 e a autenticação do tópico 5 já aprovados pelo
  usuário; tópicos 2 e 3 implementados e testados, aguardando aprovação manual final.
