# Backlog — visão geral

> View gerada — não editar à mão. Atualize movendo pastas entre `refining/`, `ready/`,
> `in-progress/`, `qa/`, `done/`, e as bandejas `cancelled/`, `blocked/`.

## Contagem por estado

| Estado | Itens |
|---|---|
| refining | 0 |
| ready | 4 |
| in-progress | 0 |
| qa | 5 |
| done | 7 |
| cancelled | 2 |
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
- [done] des4-relatorio-custo-margem-por-tipo-grao — P1
- [done] des4-relatorio-volume-por-filial-balanca-periodo — P1
- [done] des4-relatorio-rastreabilidade-caminhao — P1

### [DES-5](_epicas/DES-5.md) · Extras (Diferenciais)
- [qa] des5-autenticacao-balancas — P2 (código, 401/403 no endpoint de recepção — aguardando smoke test manual do usuário)
- [ready] des5-reescrever-readme — P2 (documentação — substitui des5-desenho-arquitetura + des5-sugestao-expansao)
- [qa] des5-cobertura-testes — P1 (código, JaCoCo, 96.88% — aguardando smoke test manual do usuário)
- [ready] des5-retentativa-idempotencia — P3 (documentação, não implementado)
- [ready] des5-sugestao-teste-carga — P3 (documentação, não implementado)
- [cancelled] des5-desenho-arquitetura — substituída por des5-reescrever-readme
- [cancelled] des5-sugestao-expansao — substituída por des5-reescrever-readme
