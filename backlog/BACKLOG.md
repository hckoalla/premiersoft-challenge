# Backlog — visão geral

> View gerada — não editar à mão. Atualize movendo pastas entre `refining/`, `ready/`,
> `in-progress/`, `qa/`, `done/`, e as bandejas `cancelled/`, `blocked/`.

## Contagem por estado

| Estado | Itens |
|---|---|
| refining | 0 |
| ready | 0 |
| in-progress | 0 |
| qa | 0 |
| done | 17 |
| cancelled | 0 |
| blocked | 0 |

## Por épica

### [DES-1](_epicas/DES-1.md) · Cadastros
- [done] des1-cadastro-tipo-grao — P0
- [done] des1-cadastro-caminhao — P0
- [done] des1-cadastro-filial — P0
- [done] des1-cadastro-balanca — P0
- [done] des1-transacao-transporte — P0

### [DES-2](_epicas/DES-2.md) · Recepção dos Dados das Balanças
- [done] des2-endpoint-recepcao-leituras — P0

### [DES-3](_epicas/DES-3.md) · Persistência com Estabilização
- [done] des3-persistir-pesagem-estabilizada — P0

### [DES-4](_epicas/DES-4.md) · Relatórios/Estatísticas
- [done] des4-relatorio-custo-margem-por-tipo-grao — P1
- [done] des4-relatorio-volume-por-filial-balanca-periodo — P1
- [done] des4-relatorio-rastreabilidade-caminhao — P1

### [DES-5](_epicas/DES-5.md) · Extras (Diferenciais)
- [done] des5-autenticacao-balancas — P2 (código, 401/403 no endpoint de recepção)
- [done] des5-cobertura-testes — P1 (código, JaCoCo, 96.88%)
- [done] des5-reescrever-readme — P2 (documentação — substitui des5-desenho-arquitetura + des5-sugestao-expansao)
- [done] des5-retentativa-idempotencia — P3 (documentado no README, não implementado)
- [done] des5-sugestao-teste-carga — P3 (documentado no README, não implementado)
- [done] des5-desenho-arquitetura — P3 (substituída por des5-reescrever-readme, conteúdo entregue lá)
- [done] des5-sugestao-expansao — P3 (substituída por des5-reescrever-readme, conteúdo entregue lá)

## Backlog fechado (12/ago/26)

As 17 histórias das 5 épicas (uma por tópico do PDF do desafio) estão em `done/`, aprovadas
pelo usuário. Ver [ia/prompts.md](../ia/prompts.md) pro histórico de uso de IA (item 6,
obrigatório) e [README.md](../README.md) pra visão geral do que foi entregue.
