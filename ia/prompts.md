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

## 8. Backlog em `folder-as-state` + método socrático

> "seguindo o conceito do backlog presente no C:\_GIT\balatro-exe-editor, a ideia é que agora iremos usar o metodo socratico para que possamos preencher todas as tarefas em epicos, então cada item dos 5 topicos presentes no pdf deveram ser uma tarefa. TOdo o desenvolvimento deverá ser feito com TDD. minha parte vai ser revisar o codigo, testa-lo e ajusta-lo. Entendo que com o que temos o item 2 esta pronto e o 3 esta parcialmente feito."

**Entregue:** leitura da convenção `backlog/` do projeto de referência (`folder-as-state`,
épicas, `item.md`, TDD obrigatório até `qa`, só o usuário move pra `done`). Criado
[backlog/README.md](../backlog/README.md) (convenção adaptada) e as 5 épicas
[DES-1](../backlog/_epicas/DES-1.md) a **DES-5** (uma por tópico do PDF). Verificação
importante: nem o tópico 2 nem o 3 tinham teste automatizado nenhum até então (só validação
manual via `curl`/logs) — corrigido o entendimento do usuário sobre "pronto"/"parcial" antes
de aceitar como fato.

## 9. Testes retroativos (exceção combinada, código reaproveitado sem alterar)

> "Escreva testes retroativos, apenas para esse caso, pode reutilizar a logica que ja temos hoje de estaiblização e o endpoint de receber."

**Entregue:** 15 testes (JUnit 5 + MockMvc + Logback `ListAppender`) cobrindo
`SessaoBalanca`, `EstabilizacaoService` (incluindo concorrência entre balanças) e
`PesagemController`, sem alterar nenhum comportamento de produção. No caminho, descoberto e
documentado um gotcha de ambiente: `mvn test` falhava por o Maven rodar na JDK 25
(incompatível com o Mockito), enquanto o `java`/`javac` soltos resolviam pra JDK 17 —
registrado em `backlog/README.md`.

## 10. Convenção de commit/PR/merge (1 história = 1 PR)

> "Faça um commit (pr + merge) do que foi feito ate agora, apos o refinamento, também faça outro commit (pr + merge) e adotaremos o padrão que cada historia teremos um pr separado, anote isso no claude.md"

**Entregue:** [CLAUDE.md](../CLAUDE.md) documentando o workflow (TDD, backlog
`folder-as-state`, 1 história = 1 branch = 1 PR, gotchas de ambiente). Primeiro lote de
trabalho (infra MariaDB, backlog inicial, testes retroativos) commitado em branch própria e
mergeado via PR#2. Bloqueio encontrado: `gh` CLI não autenticado neste ambiente (`git push`
funciona via credencial própria, mas `gh pr create`/`gh pr merge` exigem `gh auth login`) —
usuário criou/mergeou o PR manualmente pelo link gerado no `git push`.

## 11. Refinamento socrático do backlog (DES-1 a DES-5)

> "pode seguir com o refinmaneto" / "CRUD completo" / "concordo" (várias respostas ao longo da sessão de perguntas guiadas)

**Entregue:** as 5 épicas fatiadas em 14 histórias, via perguntas guiadas (não geradas de
uma vez) — decisões técnicas relevantes tomadas junto com o usuário:
- **DES-1** (5 histórias, CRUD completo): quantidade disponível de grão vira consulta
  agregada sobre pesagens (não contador armazenado, pra evitar `UPDATE` concorrente no mesmo
  registro); Balança tem `id` técnico + `codigo` de negócio (o que o ESP32 manda) + pertence
  a uma Filial; Transação de Transporte fecha automaticamente quando a pesagem estabiliza.
- **DES-2**: formalizado retroativamente direto em `qa/` (código + testes já existentes).
- **DES-3**: tara e custo da carga são fotografados no momento da pesagem (não recalculados
  se o cadastro mudar depois); referências a Balança/Transação de Transporte são FK, não
  valor duplicado. Corrigida uma leitura errada do PDF: "Custo da carga" é só peso líquido ×
  preço de compra — margem/preço de venda não fazem parte de DES-3, ficam em DES-4.
- **DES-4**: 3 relatórios escolhidos pelo usuário (custo/margem por grão, volume por
  filial/balança/período, rastreabilidade por caminhão). Fórmula da margem fixada:
  interpolação linear entre 5% (grão mais abundante) e 20% (mais escasso), relativa aos
  tipos de grão cadastrados no momento — com fallback de 12,5% se não houver variação pra
  comparar.
- **DES-5**: só autenticação das balanças (via header HTTP, token por balança) vira código
  nesta rodada; arquitetura, sugestão de expansão e retentativa/idempotência ficam como
  documentação.

Segundo commit/PR (o do refinamento em si) criado em branch própria, aguardando merge manual
pelo mesmo motivo do item 10 (`gh` CLI não autenticado).

## 12. Docker Compose com dois modos + explicação mais clara da estabilização

> "Claude, temos 2 coisas para corrigir no projeto: da pra ver 2 versões do docker? a padrão
> sobe o banco E a aplicação e a outra, somente o banco, como esta hoje. como fazer isso? /
> preciso atualizar o readme com 2 coisas: o que for decidido sobre o docker e uma explicação
> mais clara sobre a estabilização, hoje o readme da a entender sobre os 2 segundos mas não
> cita muito bem o desvio padrão, ou seja, aquela mecanica de estabilização do peso."

**Entregue:** em vez de dois arquivos `docker-compose` separados, um único
[docker-compose.yml](../docker-compose.yml) com dois serviços (`mariadb`, `app`) — `docker
compose up -d` (sem nomear serviço) sobe os dois por padrão; `docker compose up -d mariadb`
sobe só o banco, mesmo comportamento de antes. [Dockerfile](../Dockerfile) multi-stage
(build com Maven, runtime com JRE 17) pra containerizar a aplicação sem exigir JDK/Maven
instalados localmente. Validado de ponta a ponta: build da imagem, os dois modos subindo
(`docker compose up -d` e `docker compose up -d mariadb`), e `mvn verify` completo contra o
modo 2 (fluxo de desenvolvimento) — nada quebrou.

README: nova seção "Mecânica de estabilização: janela deslizante + desvio-padrão" em
Arquitetura, corrigindo uma leitura possível do texto anterior — os "2 segundos" (20 leituras
× 100ms) são a decorrência de encher a janela, não um temporizador; quem decide a
estabilização é o desvio-padrão das últimas 20 leituras caindo abaixo de 2kg, recalculado a
cada leitura nova (não um `setTimeout`). Adicionado exemplo numérico concreto (leituras
oscilando convergindo pra uma média estável).

---

## Estado atual do projeto

Desafio completo — as 17 histórias das 5 épicas (cadastros, recepção, estabilização,
relatórios, diferenciais) em `backlog/done/`, aprovadas pelo usuário. Visão geral do que foi
entregue, arquitetura e sugestões de expansão em [README.md](../README.md). ~157 testes
automatizados (unitário + integração contra MariaDB real), ~97% de cobertura de linha
(JaCoCo). Aplicação roda tanto totalmente em Docker quanto com banco em container + app local
via Maven (ver seção "Como rodar" do README).
