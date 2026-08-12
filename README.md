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

Pra testar a estabilização e persistência da pesagem (DES-3) de ponta a ponta: crie os
cadastros com os valores padrão das requisições (Filial, Balança `BAL-01`, Caminhão
`ABC1D23`, Tipo de Grão), abra uma "Criar Transação de Transporte" pra esse caminhão/grão, e
rode a pasta [`bruno/desafio-balancas-api/pesagem/`](bruno/desafio-balancas-api/pesagem/)
inteira (Bruno Runner, executa as 20 leituras em sequência — é o tamanho da janela de
estabilização) simulando o ESP32. A 20ª leitura estabiliza; confira o resultado direto no
banco (`SELECT * FROM pesagem`) — ainda não existe endpoint de consulta pra pesagem (isso é
DES-4).

# Expansão

- Uso de Redis ao inves de manter de memoria;
- Com o Redis, poderia ser possivel pensar em escalar essa aplicação para mais de 1 pod, hoje a solução não escalaria.