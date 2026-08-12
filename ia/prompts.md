# Histórico de Prompts — Uso de IA no Desafio

Este documento atende ao item 6 (Obrigatório) do desafio: *"Utilização de IA na construção da solução"* e *"Compartilhamento do prompt utilizado e código gerado no desafio"*.

**Ferramenta:** Claude Code (Anthropic), modelo Claude Sonnet 5, integrado ao VS Code.
**Formato:** cada entrada traz o prompt do usuário (verbatim), o que foi decidido/produzido, e os arquivos afetados. As respostas completas da IA foram resumidas — o raciocínio técnico integral está no histórico da sessão, disponível sob demanda.

---

## 1. Estratégia de estabilização do peso

> "Claude, estou com duvida sobre o ponto 3. Persistência com Estabilização, me sugira opções para implementar isso, talvez seja necessario ler todo o desafio para me dizer isso. Pensei em salvar no banco todos os registros, mas o desafio deixa claro o 'Salve os dados de pesagem apenas quando o peso esPver estabilizado'"

**Entregue:** leitura do PDF do desafio; explicação de que o problema exige uma máquina de estados por balança (não um filtro simples), já que o protocolo do ESP32 não traz um identificador de sessão de pesagem. Estratégia proposta: janela deslizante das últimas ~20 leituras (2s a 100ms) + desvio-padrão como métrica de ruído; estado em memória por balança (`Map` no Spring), com nota sobre a necessidade de Redis caso a aplicação escale horizontalmente sem sticky session.

## 2. Prova de conceito em Java puro

> "ta dificil visualizar aqui, crie um .java"

**Entregue:** [poc/EstabilizacaoBalanca.java](../poc/EstabilizacaoBalanca.java) — classe única, sem dependências, com a máquina de estados (`IDLE → TRACKING → STABLE`), simulação de leituras oscilando até estabilizar, e um `main` demonstrando o comportamento. Compilado e executado (`javac` + `java`) para validar a lógica antes de levar pro Spring Boot.

## 3. Endpoint + Service no Spring Boot (sem persistência)

> "eu ainda to meio confuso, vamos fazer o seguinte, faça a implementação do spring boot um endpoint para receber essa chamada e o core no @Service. não implemente nada além disso como salvar no bnaco ou coisas assim, por enquanto, quero entender melhor o que estamos fazendo"

**Entregue:** projeto Maven inicial (`pom.xml`), `DesafioBalancasApplication`, `PesagemController` (`POST /api/balancas/leituras`, retorna `202 Accepted`) e `EstabilizacaoService` com a mesma lógica do POC, portada para um `@Service`. Testado ponta a ponta subindo o servidor e simulando leituras via `curl` — confirmado log único de estabilização.

## 4. Coleção de exemplo no Bruno

> "crie uma chamada no bruno, o projeto C:\_GIT\lite-fit, na pasta bruno, tem um exemplo, crie a chamada de exemplo"

**Entregue:** [bruno/desafio-balancas-api/](../bruno/desafio-balancas-api/), seguindo a estrutura observada no projeto de referência (`bruno.json`, `environments/local.bru`, request por domínio) — `balancas/enviar-leitura.bru` simulando o payload do ESP32.

## 5. Tradução completa do código para português

> "fiz algumas alterações no codigo, agora traduza para mim o codigo, deixe eme inteiramente em portugues"

**Entregue:** renomeação de classes, métodos, campos e enums para português (`ScaleStatus→StatusBalanca`, `ScaleSession→SessaoBalanca`, `StableWeighingDto→PesagemEstabilizadaDto`, etc.). Ressalva técnica registrada: os campos `id`/`plate`/`weight` do DTO de entrada são o contrato de protocolo do ESP32 (fixado no PDF do desafio) — não podiam ser renomeados sem `@JsonProperty`, senão o Jackson deixaria de mapear o JSON recebido. Recompilado e retestado via `curl` para confirmar que o contrato de wire continuou intacto.

## 6. Esclarecimento conceitual: janela deslizante vs. timer fixo

> "Eu to MUITO louco, ou basicamente o codigo espera dar a janela de tempo, ou sej,a o endpoint vai ser chamado varias vezes a cada 100ms ate completar 2 segundos e ao fazer isso, vamos considerar o peso ESTAVEL, então a gente faz uma media do que foi feito pesado ate agora, certo? e o restante é ignorar a pesagem, afinal esta pesado. E essa variavel fica em contexto do spring, se fossemos trabalhar muito pod, deveriamos modificar um pouco o docidog para armazenar isso no redis"

**Entregue:** correção pontual — a janela é deslizante (`Deque`, descarta a leitura mais antiga a cada nova), não um contador que fecha aos 2s; os 2s são o mínimo, não uma garantia. Confirmado o restante do entendimento (média das últimas leituras, ignorar após estabilizado, estado em memória no contexto do Spring). Validado o raciocínio sobre Redis, com o ajuste de que o problema começa a partir de 2 réplicas sem sticky session, não apenas "muito pod" — e que sticky session é uma alternativa ao Redis nesse cenário.

## 7. Escolha de banco de dados: H2 vs. MariaDB

> "Claude banco m2 ou mariadb com docker? eu prefiro mariadb pero o que voce indica?" / "sim, faça"

**Entregue:** recomendação por MariaDB (concorrência real de escrita simultânea entre balanças, tipos numéricos precisos para peso/custo, mais representativo de produção). Criado [docker-compose.yml](../docker-compose.yml) (MariaDB 11.4 com healthcheck e volume), dependências `spring-boot-starter-data-jpa` e `mariadb-java-client` no `pom.xml`, e [application.yml](../src/main/resources/application.yml) com o datasource. Validado subindo o container e a aplicação — `HikariPool` conectou e o `EntityManagerFactory` inicializou sem erro; removido um `database-platform` redundante que o Hibernate 6 já detecta sozinho.

---

## Estado atual do projeto

- Endpoint de ingestão + lógica de estabilização: implementados e testados, sem persistência ainda.
- Banco (MariaDB via Docker) provisionado e conectado à aplicação, sem entidades/schema ainda.
- Próximo passo combinado antes deste resumo: modelagem das entidades JPA do ponto 1 do desafio (Caminhão, Tipo de Grão, Filial, Balança, Transação de Transporte) — pausado a pedido do usuário para reorganizar o trabalho via SDD/TDD.
