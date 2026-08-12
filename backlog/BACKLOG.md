# Backlog — visão geral

> View gerada — não editar à mão. Atualize movendo pastas entre `refining/`, `ready/`,
> `in-progress/`, `qa/`, `done/`, e as bandejas `cancelled/`, `fase2/`, `blocked/`.

## Contagem por estado

| Estado | Itens |
|---|---|
| refining | 0 |
| ready | 11 |
| in-progress | 0 |
| qa | 3 |
| done | 0 |
| cancelled | 0 |
| fase2 | 0 |
| blocked | 0 |

## Por épica

### [DES-1](_epicas/DES-1.md) · Cadastros
- [ready] des1-cadastro-tipo-grao — P0
- [ready] des1-cadastro-caminhao — P0
- [qa] des1-cadastro-filial — P0 (aguardando smoke test manual do usuário)
- [qa] des1-cadastro-balanca — P0 (aguardando smoke test manual do usuário)
- [ready] des1-transacao-transporte — P0

### [DES-2](_epicas/DES-2.md) · Recepção dos Dados das Balanças
- [qa] des2-endpoint-recepcao-leituras — P0 (aguardando smoke test manual do usuário)

### [DES-3](_epicas/DES-3.md) · Persistência com Estabilização
- [ready] des3-persistir-pesagem-estabilizada — P0 (depende de todas as histórias de DES-1)

### [DES-4](_epicas/DES-4.md) · Relatórios/Estatísticas
- [ready] des4-relatorio-custo-margem-por-tipo-grao — P1
- [ready] des4-relatorio-volume-por-filial-balanca-periodo — P1
- [ready] des4-relatorio-rastreabilidade-caminhao — P1

### [DES-5](_epicas/DES-5.md) · Extras (Diferenciais)
- [ready] des5-autenticacao-balancas — P2 (código)
- [ready] des5-desenho-arquitetura — P3 (documentação)
- [ready] des5-sugestao-expansao — P3 (documentação)
- [ready] des5-retentativa-idempotencia — P3 (documentação, não implementado)
