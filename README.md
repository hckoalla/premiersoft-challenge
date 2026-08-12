# premiersoft-challenge

Desafio Técnico Backend (Serasa) — contexto completo, domínio e workflow de desenvolvimento
em [CLAUDE.md](CLAUDE.md). Histórico de prompts de IA em [ia/prompts.md](ia/prompts.md).

## Como rodar o projeto

Pré-requisitos:
- **JDK 17** instalado, com `JAVA_HOME` do sistema apontando pra ela — por questões de
  ambiente, o projeto segue apenas com Java 17 (detalhe em
  [backlog/README.md](backlog/README.md#gotchas-conhecidos)).
- **Maven** instalado (`mvn` no PATH).
- **Docker** + **Docker Compose**.

Passos:

```bash
docker compose up -d          # sobe o MariaDB
mvn verify                    # compila, roda testes (unitário + integração)
mvn spring-boot:run           # sobe a aplicação em localhost:8080
```

O `mvn verify` já aplica as migrações Flyway automaticamente.

Chamadas de exemplo prontas em [bruno/desafio-balancas-api/](bruno/desafio-balancas-api/)
(collection do [Bruno](https://www.usebruno.com/), opcional — dá pra usar `curl`/Postman
igual). Rode "Criar Filial" antes de "Criar Balança" — o `filialId` é preenchido
automaticamente na variável de ambiente a partir da resposta.

# Expansão

- Uso de Redis ao inves de manter de memoria;
- Com o Redis, poderia ser possivel pensar em escalar essa aplicação para mais de 1 pod, hoje a solução não escalaria.