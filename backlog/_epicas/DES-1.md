---
id: DES-1
title: "Cadastros"
type: epic
sistema: persistencia
created: "12/ago/26"
---
# DES-1 · Cadastros

Corresponde ao tópico 1 do desafio. Base de dados mestre que os demais tópicos consomem:
sem ela, o tópico 3 (Persistência com Estabilização) não tem de onde buscar a tara da
balança nem o tipo de grão da transação em aberto, e o tópico 4 (Relatórios) não tem contra
o que cruzar as pesagens.

Cadastros a implementar (conforme o PDF):
- Caminhão
- Tipo de grão
- Filial
- Balança
- Transação de transporte — "a transação de compra e pesagem de grãos de um tipo para um
  caminhão, início e fim"

Critérios de sucesso:
- Cada entidade acima é persistida via JPA/MariaDB, com os relacionamentos necessários pros
  tópicos 2-4 funcionarem (ex: Balança precisa da tara cadastrada; Transação de Transporte
  referencia Caminhão + Tipo de Grão + Filial).
- Transação de Transporte modela o ciclo de vida (início na saída da filial rumo à fazenda,
  fim na pesagem/descarga na doca).

## Estado atual (12/ago/26)

**Épica completa** — as 5 histórias (Caminhão, Tipo de Grão, Filial, Balança, Transação de
Transporte) têm CRUD implementado em TDD, com migrações Flyway e testes de integração contra
MariaDB real. Desbloqueia DES-3.
