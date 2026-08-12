---
id: des3-persistir-pesagem-estabilizada
title: "Persistir a pesagem quando o peso estabilizar"
type: story
status: done
owner: ""
sistema: dominio
domain: DES-3
domain_title: "Persistência com Estabilização"
priority: P0
labels: [mvp]
created: "12/ago/26"
updated: "12/ago/26"
---
# des3-persistir-pesagem-estabilizada · Persistir a pesagem estabilizada

| Estado | Prioridade | Épica | Sistema |
|---|---|---|---|
| done | P0 | [DES-3](../../_epicas/DES-3.md) · Persistência com Estabilização | dominio |

> Depende de todas as histórias de [DES-1](../../_epicas/DES-1.md) (Caminhão, Filial,
> Balança, Tipo de Grão, Transação de Transporte).

> Como sistema, quero gravar um registro definitivo no banco quando uma pesagem estabiliza,
> com todos os dados do PDF resolvidos a partir dos cadastros, para que a empresa tenha o
> dado confiável de cada carga pesada.

## Contexto
A estratégia de estabilização (janela deslizante + desvio-padrão) já está implementada e
testada em [EstabilizacaoService](../../src/main/java/com/serasa/desafio/core/EstabilizacaoService.java) —
hoje o evento de estabilização só é logado. Esta história troca esse log por persistência
real, resolvendo os cadastros de DES-1.

Decisões já tomadas no refinamento (12/ago/26):
- `tara` e `custoDaCarga` são **fotografados no momento da pesagem** (não recalculados
  depois se o cadastro mudar) — `pesoLiquido` idem, calculado e guardado, não derivado.
- `Balança` é resolvida pelo campo `codigo` (não pelo `id` técnico) — é o valor que chega no
  `"id"` do payload do ESP32.
- `Tipo de grão` é resolvido pela `TransacaoTransporte` em aberto pra aquela placa — não vem
  no payload da balança.
- Fechar a `TransacaoTransporte` (`dataHoraFim = agora`) é responsabilidade desta história
  (é o "evento" que fecha o ciclo descrito em
  [des1-transacao-transporte](../des1-transacao-transporte/item.md)).
- Referências (`Balanca`, `TransacaoTransporte`) são relacionamento (FK), não valor
  denormalizado — `placa` e `tipoGrao` ficam acessíveis via `transacaoTransporte`.

## Critérios de aceitação
- Ao estabilizar, resolve a `Balanca` pelo `codigo` (= `idBalanca` do evento). Se não existir
  balança cadastrada com esse código, **não persiste** e loga um aviso claro (balança não
  cadastrada/não autorizada — mesmo tema de [DES-5](../../_epicas/DES-5.md), autenticação).
- Resolve a `TransacaoTransporte` em aberto pra aquela placa. Se não existir nenhuma aberta,
  **não persiste** e loga um aviso claro (pesagem sem transação de transporte correspondente).
- Calcula `pesoLiquido = pesoBrutoEstabilizado - tara` (tara fotografada da balança nesse
  instante).
- Calcula `custoDaCarga = (pesoLiquido / 1000) * tipoGrao.precoCompraPorTonelada` (preço
  fotografado nesse instante).
- Grava um registro `Pesagem` com: `transacaoTransporte`, `balanca`, `pesoBrutoEstabilizado`,
  `tara`, `pesoLiquido`, `dataHora`, `custoDaCarga`.
- Fecha a `TransacaoTransporte` resolvida (`dataHoraFim = dataHora` da pesagem).
- Todo o fluxo acontece **exatamente uma vez por pesagem** — a garantia de "só uma vez" já
  existe na máquina de estados de `EstabilizacaoService`/`SessaoBalanca` (não duplicar essa
  lógica aqui).

## Fora de escopo
- Autenticação de verdade da balança (validar além de "código existe") — fica em DES-5.
- Idempotência/retentativa do endpoint de recepção — fica em DES-5.

## Abordagem técnica
- Nova entidade JPA `Pesagem` (`id`, `transacaoTransporte` `@OneToOne`, `balanca`
  `@ManyToOne`, `pesoBrutoEstabilizado`, `tara`, `pesoLiquido`, `dataHora`, `custoDaCarga`).
- `EstabilizacaoService` não deve conhecer JPA/repository diretamente — o método privado
  `aoEstabilizar` (hoje só loga) passa a delegar pra um colaborador injetado (porta/interface,
  ex. algo como `PesagemEstabilizadaListener`), implementado por um novo
  `@Service` de persistência. Mantém `EstabilizacaoServiceTest` testável sem banco (mock do
  colaborador), e isola os testes de resolução/persistência num teste à parte (com banco ou
  com repository mockado).
- **Nota de dívida de teste:** os testes atuais de `EstabilizacaoServiceTest` verificam o
  comportamento via captura de log (`ListAppender`) — quando essa história trocar o log pela
  chamada ao colaborador, esses testes devem ser reescritos pra verificar a interação com o
  colaborador (`verify(...)`), não mais o texto do log.

## Progresso
Concluído em 12/ago/26:
- `PesagemEstabilizadaListener` (porta em `com.serasa.desafio.core`) — `EstabilizacaoService`
  agora recebe via construtor, sem conhecer JPA. `EstabilizacaoServiceTest` reescrito pra
  verificar interação com um mock do listener em vez de capturar log — dívida de teste
  paga.
- Novo pacote `com.serasa.desafio.pesagem`: entidade `Pesagem`, `PesagemRepository`,
  `PersistenciaPesagemService` (implementa `PesagemEstabilizadaListener`, `@Transactional`),
  migração `V6__create_pesagem.sql`.
- Balança resolvida por `codigo`, transação de transporte resolvida por
  `findByCaminhao_PlacaAndDataHoraFimIsNull`. Quando qualquer uma não existe, loga aviso e
  não persiste (não lança exceção — é fire-and-forget, não pode quebrar o fluxo de recepção).
- `pesoLiquido` e `custoDaCarga` calculados e fotografados no momento da pesagem, com `tara`
  e `precoCompraPorTonelada` lidos dos cadastros nesse instante (não recalculados depois).
- Transação de transporte fechada (`fechar()` + save) no mesmo método, mesma transação
  `@Transactional` do save da pesagem — atômico.
- 6 testes unitários novos (`PersistenciaPesagemServiceTest`, Mockito) + 2 testes de
  integração (`PersistenciaPesagemServiceIT`, `@DataJpaTest` + `@Import`, contra MariaDB
  real) — **109 testes no total** no projeto.
- Validado ponta a ponta de verdade: cadastros via REST → transação aberta → leituras do
  ESP32 simuladas via `curl` até estabilizar → conferido direto no banco que a pesagem foi
  gravada com os valores certos (peso líquido e custo batendo com a fórmula) e a transação
  fechou sozinha. Dados de teste limpos ao final.
- Chamadas de exemplo no Bruno em `bruno/desafio-balancas-api/pesagem/` — 20 requisições
  sequenciais (`leitura-01.bru`...`leitura-20.bru`, tamanho da janela de estabilização)
  simulando o ESP32, pra rodar via Bruno Runner. Preferi arquivos sequenciais simples a
  `bru.runRequest()` em loop — tem bug conhecido de travar o app do Bruno em certas versões.
  Validado disparando o conteúdo exato dos 20 arquivos via `curl` contra fixtures novas: peso
  bruto médio 32000kg, líquido 31500kg, custo 5670 — bate com a fórmula.
- **Isso fecha o núcleo do desafio** — os 3 primeiros tópicos do PDF (Cadastros, Recepção,
  Persistência com Estabilização) estão implementados e testados. Próximo: DES-4
  (Relatórios), agora com dado real pra reportar.
