# Backlog-as-code — Desafio Backend Balanças (Serasa)

Backlog do projeto **versionado em git**:
sem Jira/Linear, a fonte de verdade é esta pasta — cada item vive em um arquivo, e seu
**estado é a pasta onde está**.

## Modelo: folder-as-state

```
backlog/
  README.md               ← este arquivo (a convenção)
  BACKLOG.md               ← vista GERADA (quadro + pendentes por épica). NÃO editar à mão.
  _epicas/<ID>.md           ← as épicas (uma por tópico do PDF do desafio)
  <estado>/<ID>/item.md     ← 1 item = 1 pasta. A pasta = o estado.
  <estado>/.gitkeep         ← para o git preservar as pastas de estado mesmo vazias
  fase2/                    ← BANDEJA (não é um estado)
  blocked/                  ← BANDEJA (não é um estado)
  cancelled/                ← BANDEJA (não é um estado)
```

### Estados (mover a pasta = mudar o estado)

```
refining → ready → in-progress → qa → done
```

| Estado | Significado |
|---|---|
| `refining` | Sem refinamento ainda (estamos aqui via método socrático, item por item) |
| `ready` | Refinado, com critérios de aceitação claros — pegável |
| `in-progress` | Em desenvolvimento |
| `qa` | Construído com TDD — testes automatizados passando, critérios de aceite cobertos |
| `done` | Validado manualmente pelo usuário, sem bug aberto contra os critérios de aceite |

**Quem move pra `done`:** só o usuário — "minha parte vai ser revisar o código, testá-lo e
ajustá-lo" (conforme combinado). Desenvolvimento com TDD leva o item até `qa`: testes
automatizados passando é o máximo que o trabalho de código sozinho pode declarar.

### Bandejas (NÃO são estados do fluxo)

| Bandeja | Significado |
|---|---|
| `cancelled` | Descartada / substituída. Terminal. |
| `fase2` | Escopo entendido, conscientemente adiado pra depois do MVP do desafio. |
| `blocked` | Escopo entendido, mas travada por uma dependência concreta ainda não resolvida. |

**Mudar de estado** = mover a pasta pro novo estado + atualizar `status:` no frontmatter,
no mesmo commit.

## Convenção de IDs

- Épicas: `DES-<n>` sequencial — uma por tópico do PDF do desafio (1 a 5; o tópico 6,
  "Obrigatório: uso de IA", não é uma épica de desenvolvimento — é atendido por [ia/prompts.md](../ia/prompts.md)).
- Itens: `des<épica>-slug-descritivo` (kebab-case, minúsculo), ex: `des3-persistir-pesagem-estabilizada`.
- `type`: `story | bug | spike | epic`.
- `sistema`: classifica o item por camada, ortogonal à épica:
  - `infra` — Docker, build, configuração, pipeline
  - `api` — camada REST (controllers, DTOs)
  - `dominio` — regras de negócio (services, cálculo de estabilização, margem/custo)
  - `persistencia` — entidades JPA, repositories, migrations
  - `relatorios` — consultas e relatórios administrativos
- `priority`: `P0` (bloqueia a entrega do desafio) a `P3` (diferencial/polimento).

## O `item.md`

Frontmatter: `id, title, type, status, owner, sistema, domain, domain_title, priority, labels, created, updated`

Corpo: `# <ID> · título` → tabela de metadata → user story (bloco de citação) → `## Contexto` →
`## Critérios de aceitação` → opcional `## Fora de escopo` / `## Abordagem técnica` / `## Progresso`.

## `BACKLOG.md` é GERADO — não editar à mão

É a projeção de todos os `item.md` (quadro + pendentes por épica). A fonte de verdade
continua sendo o `item.md` de cada item.

## Workflow de desenvolvimento (TDD obrigatório)

1. Item é refinado via método socrático (perguntas guiadas) até virar um `item.md` com
   critérios de aceitação claros, em `ready/`.
2. Mover pra `in-progress/`.
3. Desenvolver em **TDD**: teste antes da implementação, sempre que a funcionalidade for
   testável — unitário e/ou integração (`spring-boot-starter-test`).
4. Implementar até cobrir todos os critérios de aceitação do `item.md`.
5. Rodar a suíte de testes localmente.
6. Mover pra `qa/` — testes automatizados passando é o máximo que o desenvolvimento sozinho
   pode declarar.
7. Usuário revisa o código, testa manualmente e ajusta o que precisar. Só depois da aprovação
   o item vai pra `done/`.

**Nota de estado inicial (12/ago/26):** parte do código dos tópicos 2 (Recepção) e 3
(Persistência com Estabilização) já existia e tinha sido validada só manualmente (`curl`,
logs) — não construída em TDD. Em 12/ago/26 foram escritos testes retroativos pra esse
código específico (exceção combinada com o usuário; daqui pra frente, todo item novo é
test-first). Ver `_epicas/DES-2.md` e `_epicas/DES-3.md` para o estado real de cada um.

## Gotchas conhecidos

- **Mockito/Byte Buddy não funcionam na JDK 25 nessa máquina**: testado com Mockito 5.18.0
  (versão com suporte real a JDK 25) e ainda assim quebra — o Byte Buddy não consegue
  resolver a versão dessa build específica da JDK 25 Oracle (25.0.4) pra fazer o self-attach
  do agente de instrumentação (`Unknown Java version: 0`), nem com
  `-Djdk.attach.allowAttachSelf=true`. Não é config de projeto, é incompatibilidade de
  ferramenta com essa build de JDK — não tem como contornar sem trocar de JDK pra rodar o
  build. **Decisão (12/ago/26):** em vez de Maven Toolchains (ficou descartado — usuário
  preferiu não ter um plugin extra/config adicional no `pom.xml`), o `JAVA_HOME` da máquina
  foi trocado globalmente pra apontar pra JDK 17. **Setup necessário em máquina nova:**
  instalar JDK 17 e apontar `JAVA_HOME` do sistema pra ela — sem isso, `mvn test`/`verify`/
  `spring-boot:run` tentam usar a JDK padrão da máquina e podem esbarrar no mesmo bug do
  Mockito se ela for uma JDK 25 com o mesmo problema.
- **Testcontainers não sobe nenhum container nesse ambiente** (`Could not find a valid Docker
  environment`, `BadRequestException Status 400`, mesmo com `docker`/`docker compose` funcionando
  normalmente pela CLI): a lib Java do Testcontainers não fala com o named pipe do Docker
  Desktop nesse Windows, nem apontando `DOCKER_HOST` pro pipe correto
  (`npipe:////./pipe/dockerDesktopLinuxEngine`, visível via `docker context ls`). Não
  investigado a fundo — contorno adotado: testes de integração de repository (`*IT.java`)
  rodam contra o MariaDB real do `docker-compose` (não efêmero), com
  `@AutoConfigureTestDatabase(replace = NONE)`. Exige `docker compose up -d` rodando antes de
  `mvn verify`.
- **`mvn test` não roda os testes `*IT.java`**: são convenção do plugin Failsafe (integração),
  não do Surefire (unitário/slice) — rodam só com `mvn verify` (plugin já configurado no
  `pom.xml`). `mvn test` continua rápido e sem depender do banco; `mvn verify` roda tudo,
  precisa do `docker compose up -d` de pé.
- **Migração Flyway com tipo de coluna "óbvio" quebra o `ddl-auto: validate` do Hibernate**:
  o Hibernate valida contra o tipo SQL que ele mesmo geraria, não contra "o que faz sentido"
  — `Double` do Java espera `DOUBLE`, não `DECIMAL(10,2)`; `String` espera `VARCHAR`, não
  `CHAR`, mesmo pra campos de tamanho fixo como `uf`. Escrever a migração pensando no que o
  Hibernate vai comparar, não só no que é "mais correto" em SQL puro — ou testar cedo (é
  exatamente pra isso que serve o `BalancaRepositoryIT` rodando de verdade contra o MariaDB).
