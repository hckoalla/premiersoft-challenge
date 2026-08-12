# Backlog — visão geral

> View gerada — não editar à mão. Atualize movendo pastas entre `refining/`, `ready/`,
> `in-progress/`, `qa/`, `done/`, e as bandejas `cancelled/`, `blocked/`.

## Contagem por estado

| Estado | Itens |
|---|---|
| refining | 0 |
| ready | 6 |
| in-progress | 0 |
| qa | 4 |
| done | 4 |
| cancelled | 0 |
| blocked | 0 |

## Por épica

### [DES-1](_epicas/DES-1.md) · Cadastros
- [done] des1-cadastro-tipo-grao — P0
- [done] des1-cadastro-caminhao — P0
- [done] des1-cadastro-filial — P0
- [qa] des1-cadastro-balanca — P0 (aguardando smoke test manual do usuário)
- [done] des1-transacao-transporte — P0

### [DES-2](_epicas/DES-2.md) · Recepção dos Dados das Balanças
- [qa] des2-endpoint-recepcao-leituras — P0 (aguardando smoke test manual do usuário)

### [DES-3](_epicas/DES-3.md) · Persistência com Estabilização
- [qa] des3-persistir-pesagem-estabilizada — P0 (aguardando smoke test manual do usuário)

### [DES-4](_epicas/DES-4.md) · Relatórios/Estatísticas
- [qa] des4-relatorio-custo-margem-por-tipo-grao — P1 (aguardando smoke test manual do usuário)
- [ready] des4-relatorio-volume-por-filial-balanca-periodo — P1
- [ready] des4-relatorio-rastreabilidade-caminhao — P1

### [DES-5](_epicas/DES-5.md) · Extras (Diferenciais)
- [ready] des5-autenticacao-balancas — P2 (código)
- [ready] des5-desenho-arquitetura — P3 (documentação)
- [ready] des5-sugestao-expansao — P3 (documentação)
- [ready] des5-retentativa-idempotencia — P3 (documentação, não implementado)
