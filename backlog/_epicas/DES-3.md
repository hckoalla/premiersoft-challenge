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

**Épica completa (12/ago/26):** persistência real implementada em
[des3-persistir-pesagem-estabilizada](../done/des3-persistir-pesagem-estabilizada/item.md) —
resolução de balança/transação de transporte, cálculo de peso líquido e custo da carga,
fechamento automático da transação. Validado ponta a ponta contra MariaDB real. Os 3
primeiros tópicos do PDF (Cadastros, Recepção, Persistência com Estabilização) estão
completos.

**Correção de leitura do PDF (refinamento de 12/ago/26):** "Custo da carga" é simplesmente
`pesoLiquido (ton) × precoCompraPorTonelada` do tipo de grão. Margem de lucro / preço de
venda (que dependem da quantidade disponível na doca) **não fazem parte de DES-3** — ficam em
DES-4 (Relatórios), calculados por agregação sobre as pesagens no momento do relatório, não
armazenados como campo.
