---
id: DES-3
title: "Persistência com Estabilização"
type: epic
sistema: dominio
created: "12/ago/26"
---
# DES-3 · Persistência com Estabilização

Corresponde ao tópico 3 do desafio: "Salve os dados de pesagem apenas quando o peso
estiver estabilizado. Elabore e descreva uma estratégia para identificar automaticamente o
momento em que a balança está estabilizada."

Armazenar, por pesagem estabilizada:
- Placa
- Peso bruto estabilizado
- Tara (do cadastro da balança — depende de DES-1)
- Peso líquido (bruto - tara)
- Hora e data da pesagem
- Id da balança
- Tipo de grão (da transação de transporte em aberto — depende de DES-1)
- Custo da carga

Critérios de sucesso:
- Estratégia de estabilização documentada e implementada.
- Um registro é persistido exatamente uma vez por pesagem (não duplicado, não perdido).
- Registro inclui todos os 8 campos acima, com tara/tipo de grão/custo resolvidos a partir
  dos cadastros de DES-1.

## Estado atual (12/ago/26)

Implementado: a estratégia de estabilização em si — janela deslizante das últimas ~20
leituras (2s a 100ms) + desvio-padrão como métrica de ruído, máquina de estados por balança
(`OCIOSA → RASTREANDO → ESTAVEL`) em
[EstabilizacaoService](../../src/main/java/com/serasa/desafio/core/EstabilizacaoService.java) /
[SessaoBalanca](../../src/main/java/com/serasa/desafio/core/SessaoBalanca.java). Coberto por
testes retroativos em
[EstabilizacaoServiceTest](../../src/test/java/com/serasa/desafio/core/EstabilizacaoServiceTest.java)
e [SessaoBalancaTest](../../src/test/java/com/serasa/desafio/core/SessaoBalancaTest.java)
(12/ago/26 — mesma exceção retroativa de DES-2).

**Faltando (itens formais ainda não refinados):**
- Persistência de verdade — hoje o evento de estabilização só é logado
  (`aoEstabilizar`), não grava no banco.
- Resolução de tara (via `Balanca.codigo`, ver DES-1) e tipo de grão (via a
  `TransacaoTransporte` em aberto pra aquela placa, ver DES-1) — ambos dependem de DES-1.
- Fechamento automático da `TransacaoTransporte` em aberto no momento da estabilização (regra
  definida em [des1-transacao-transporte](../ready/des1-transacao-transporte/item.md)).

**Correção de leitura do PDF (refinamento de 12/ago/26):** "Custo da carga" é simplesmente
`pesoLiquido (ton) × precoCompraPorTonelada` do tipo de grão. Margem de lucro / preço de
venda (que dependem da quantidade disponível na doca) **não fazem parte de DES-3** — ficam em
DES-4 (Relatórios), calculados por agregação sobre as pesagens no momento do relatório, não
armazenados como campo.
