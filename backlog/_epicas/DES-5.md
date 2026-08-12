---
id: DES-5
title: "Extras (Diferenciais)"
type: epic
sistema: infra
created: "12/ago/26"
---
# DES-5 · Extras (Diferenciais)

Corresponde ao tópico 5 do desafio — diferenciais, não bloqueiam a entrega do MVP:
- Sugestões/Desenho da arquitetura.
- Autenticação das balanças (validar se a requisição é de uma balança autorizada).
- Retentativa e idempotência nas requisições da balança.
- Sugestão de como expandir e melhorar o processo.

Refinado com o usuário (12/ago/26): apenas **autenticação das balanças** vira código; os
outros 3 ficam como documentação/sugestão nesta rodada:

1. **Autenticação das balanças** (código) — [des5-autenticacao-balancas](../qa/des5-autenticacao-balancas/item.md)
2. **Retentativa/idempotência** (documentação, não implementado) — [des5-retentativa-idempotencia](../ready/des5-retentativa-idempotencia/item.md)

Ampliado com o usuário (12/ago/26, segunda rodada): mais 3 histórias pra fechar o projeto —

3. **Cobertura de testes unitários ~90%** (código, JaCoCo) — [des5-cobertura-testes](../ready/des5-cobertura-testes/item.md)
4. **Reescrever o README** (documentação — arquitetura + o que foi entregue + sugestões de
   expansão, tudo concentrado num só arquivo) — [des5-reescrever-readme](../ready/des5-reescrever-readme/item.md)
5. **Sugestão de teste de carga/volume** (documentação, não implementado) — [des5-sugestao-teste-carga](../ready/des5-sugestao-teste-carga/item.md)

As histórias originais **"Desenho da arquitetura"** e **"Sugestão de expansão"** foram
**canceladas/substituídas** por `des5-reescrever-readme`, que consolida os dois documentos
`docs/*.md` planejados originalmente dentro do `README.md` — ver
[des5-desenho-arquitetura](../cancelled/des5-desenho-arquitetura/item.md) e
[des5-sugestao-expansao](../cancelled/des5-sugestao-expansao/item.md).

## Estado atual (12/ago/26)

`des5-cobertura-testes` (96.88% de cobertura de linha) e `des5-autenticacao-balancas`
(401/403 no endpoint de recepção) construídas, em `qa/`, aguardando smoke test manual do
usuário. Restam 3 em `ready/` (retentativa/idempotência, reescrever README, sugestão de
teste de carga); 2 canceladas/substituídas.
