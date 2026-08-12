# premiersoft-challenge

Desafio Técnico Backend (Serasa) — contexto completo, domínio e workflow de desenvolvimento
em [CLAUDE.md](CLAUDE.md). Histórico de prompts de IA em [ia/prompts.md](ia/prompts.md).

## Como rodar o projeto

Pré-requisitos:
- **JDK 17** instalado, com `JAVA_HOME` do sistema apontando pra ela (não só uma JDK 17
  qualquer no PATH — o Maven lê `JAVA_HOME`). Necessário porque Mockito/Byte Buddy têm um bug
  de compatibilidade com JDK 25 nesta stack — detalhe em
  [backlog/README.md](backlog/README.md#gotchas-conhecidos).
- **Maven** instalado (`mvn` no PATH).
- **Docker** + **Docker Compose**.

Passos:

```bash
docker compose up -d          # sobe o MariaDB
mvn verify                    # compila, roda testes (unitário + integração)
mvn spring-boot:run           # sobe a aplicação em localhost:8080
```

O `mvn verify` já aplica as migrações Flyway automaticamente. Como o cadastro de Filial
ainda não tem endpoint REST (só a entidade), pra testar o cadastro de Balança é preciso
semear uma Filial direto no banco antes:

```bash
docker exec desafio-balancas-mariadb mariadb -udesafio -pdesafio desafio_balancas \
  -e "INSERT INTO filial (nome, cidade, uf) VALUES ('Matriz', 'Sao Paulo', 'SP');"
```

Chamadas de exemplo prontas em [bruno/desafio-balancas-api/](bruno/desafio-balancas-api/)
(collection do [Bruno](https://www.usebruno.com/), opcional — dá pra usar `curl`/Postman
igual). Ajuste a variável `filialId` no ambiente `local.bru` pro `id` da Filial semeada
acima.

# Expansão

- Uso de Redis ao inves de manter de memoria;
- Com o Redis, poderia ser possivel pensar em escalar essa aplicação para mais de 1 pod, hoje a solução não escalaria.