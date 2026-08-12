# Desafio Técnico Backend (Serasa) — Contexto do projeto

Backend (Spring Boot + Java 17 + MariaDB) que recebe leituras de peso de balanças de grãos
(via ESP32, fire-and-forget, a cada 100ms), estabiliza o peso automaticamente e persiste as
pesagens, atendendo aos tópicos do PDF do desafio (`Desafio Técnico - Backend IA - Serasa.pdf`).

## Domínio

- Caminhão parte da filial pra buscar um tipo de grão numa fazenda; no retorno, passa pela
  balança da doca.
- Balança envia `{id, plate, weight}` a cada 100ms enquanto há caminhão presente — sem
  esperar resposta (fire-and-forget). Oscila até estabilizar.
- Preço de venda = preço de compra + margem entre 5% e 20%, inversamente proporcional à
  quantidade disponível do grão na doca (mais escasso → margem maior).

## Uso de IA

Histórico completo de prompts usados na construção da solução (item 6, obrigatório, do
desafio): [ia/prompts.md](ia/prompts.md). Atualizar a cada lote relevante de trabalho feito
com IA.

## Backlog

Vive em `backlog/`, versionado em git, modelo **folder-as-state** (mesmo conceito usado no
`balatro-exe-editor`, adaptado): o estado de cada item é a pasta onde ele vive
(`refining → ready → in-progress → qa → done`, + bandejas `cancelled`, `fase2`, `blocked`).
Uma épica (`DES-<n>`) por tópico do PDF do desafio. Convenção completa e taxonomia de
`sistema` (`infra | api | dominio | persistencia | relatorios`) em
[backlog/README.md](backlog/README.md) — ler antes de mexer no backlog.

Itens são refinados **pelo método socrático** (perguntas guiadas com o usuário) antes de
virarem `item.md` com critérios de aceitação — não gerar o backlog inteiro de uma vez.

## Workflow de desenvolvimento

**TDD é o padrão, não opcional**, sempre que a história permitir teste automatizado — teste
antes da implementação. Suíte: JUnit 5 + Spring Boot Test (`spring-boot-starter-test`).

**Cada história tem um PR separado** (diferente do `balatro-exe-editor`, que faz push direto
— aqui o fluxo é com PR + merge no GitHub, `github.com/hckoalla/premiersoft-challenge`):

1. Criar branch a partir de `main`, nomeada com o `id` da história do backlog
   (ex.: `des3-persistir-pesagem-estabilizada`) — ou `feature/<slug-descritivo>` pra lotes de
   trabalho que ainda não têm item de backlog formal (setup, spikes).
2. Mover o item pra `in-progress/` (se já existir como item de backlog).
3. Desenvolver em TDD até cobrir os critérios de aceitação.
4. Rodar a suíte de testes localmente — `mvn test` (unitário/slice, rápido) e `mvn verify`
   (inclui `*IT.java`, precisa do `docker compose up -d` de pé). Requer `JAVA_HOME` apontando
   pra uma JDK 17 (ver gotchas).
5. Commit(s) em conventional commits, sem atribuição de IA na mensagem.
6. Push da branch + `gh pr create` + mover o item pra `qa/` no mesmo commit da branch.
7. Merge do PR — **um PR por história, nunca acumular várias histórias no mesmo PR.**
8. Usuário revisa o código, testa manualmente e ajusta o que precisar (ver
   [backlog/README.md](backlog/README.md)). Só depois da aprovação o item vai pra `done/`.

## Gotchas conhecidos

- **Por questões de ambiente, o projeto segue apenas com Java 17** — `JAVA_HOME` do sistema
  precisa apontar pra uma JDK 17. Detalhe em
  [backlog/README.md](backlog/README.md#gotchas-conhecidos).
- **`gh pr create`/`gh pr merge` falham com "you are not logged into any github hosts"**: o
  `gh` CLI não está autenticado neste ambiente (separado das credenciais do `git push`, que
  funcionam via Credential Manager). Rodar `gh auth login` numa sessão interativa antes de
  pedir pra criar/mergear PRs por aqui.
- **`git push`/`git fetch` travando (timeout, sem erro)**: o Git Credential Manager tem mais
  de uma conta GitHub associada e fica esperando o usuário escolher qual usar — só que esse
  prompt não aparece em terminais não-interativos, então o comando trava até estourar o
  timeout, sem nenhuma mensagem de erro. Resolvido fixando a conta pra este repo (config
  local, não global): `git config --local credential.https://github.com.username hckoalla`.
  Se voltar a travar, checar se essa config ainda está setada
  (`git config --local --get credential.https://github.com.username`).
- **Testcontainers não funciona neste Windows** e **`mvn test` não roda os testes
  `*IT.java`** (convenção do Failsafe, não do Surefire) — detalhe completo em
  [backlog/README.md](backlog/README.md#gotchas-conhecidos). Resumo: testes de integração de
  repository rodam contra o MariaDB do `docker-compose` via `mvn verify`, não Testcontainers.
