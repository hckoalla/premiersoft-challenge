# premiersoft-challenge

Backend do Desafio Técnico (Serasa): recebe leituras de peso de balanças de grãos via ESP32
(fire-and-forget, a cada 100ms), estabiliza o peso automaticamente e persiste a pesagem,
vinculando à transação de transporte do caminhão.

Contexto completo do domínio e workflow de desenvolvimento em [CLAUDE.md](CLAUDE.md).
Histórico de prompts de IA (item 6, obrigatório, do desafio) em [ia/prompts.md](ia/prompts.md).

## Sumário

- [O que o projeto faz](#o-que-o-projeto-faz)
- [O que foi entregue](#o-que-foi-entregue)
- [Como rodar](#como-rodar)
- [Arquitetura](#arquitetura)
- [Testes](#testes)
- [Sugestões de expansão](#sugestões-de-expansão)

## O que o projeto faz

Um caminhão sai da filial pra buscar um tipo de grão numa fazenda; no retorno, passa pela
balança da doca antes de descarregar. A balança (ESP32) manda `{id, plate, weight}` a cada
100ms enquanto detecta peso sobre a plataforma — sem esperar resposta do servidor — até o
peso parar de oscilar.

O backend:
1. Recebe cada leitura (fire-and-forget, sempre `202 Accepted`).
2. Detecta **presença** (peso acima de um mínimo — abaixo disso a plataforma está vazia, não
   há caminhão) e, só então, quando o peso **estabilizou** (não é uma leitura isolada — é uma
   decisão baseada no histórico recente daquela balança).
3. Só aí persiste a pesagem — vinculando à transação de transporte aberta do caminhão,
   descontando a tara da balança, calculando o custo da carga, e fechando a transação. Quando
   o caminhão sai da plataforma, a balança fica livre pra pesar o próximo.
4. Expõe relatórios administrativos sobre esse histórico (custo/margem por grão, volume por
   filial/balança/período, rastreabilidade por caminhão).

## O que foi entregue

Mapeado pelos 6 tópicos do PDF do desafio. Estado real em [backlog/BACKLOG.md](backlog/BACKLOG.md)
(fonte de verdade, atualizada a cada história).

### 1 — Cadastros

CRUD completo (criar, listar, buscar por id, atualizar, remover) pra **Filial**, **Balança**,
**Caminhão**, **Tipo de Grão** e **Transação de Transporte** — com validação de referência
(não deixa cadastrar balança apontando pra filial inexistente, por exemplo) e regras de
integridade (não deixa remover filial em uso, transação fechada não é editável). A
`Transação de Transporte` modela a viagem do caminhão: abre quando ele sai da filial, fecha
sozinha quando a pesagem estabiliza (item 3).

### 2 — Recepção dos dados das balanças

`POST /api/balancas/leituras`, aceitando o contrato fixo do protocolo ESP32 (`id`, `plate`,
`weight`) sem exigir nenhum campo — o protocolo é fire-and-forget, então o endpoint nunca
rejeita uma leitura malformada por falta de dado, só por JSON inválido.

### 3 — Persistência com estabilização

O núcleo do desafio. Cada balança tem uma máquina de estados própria (`OCIOSA → RASTREANDO →
ESTÁVEL`) com uma **janela deslizante** das últimas 20 leituras — a cada leitura nova, a mais
antiga sai da janela. Quando a janela está cheia e o desvio-padrão das últimas 20 leituras
fica abaixo de 2kg, o peso é considerado estável e a pesagem é persistida **uma única vez**
por presença do caminhão na balança — leituras abaixo de um peso mínimo (50kg) não contam como
presença e, se chegam depois de já ter estabilizado, liberam a balança pro próximo caminhão.
Detalhe da fórmula e do porquê em [Arquitetura](#arquitetura).

### 4 — Relatórios/estatísticas

O PDF deixa o escopo em aberto ("crie os relatórios que você acha importante"). Escolhidos 3,
todos como endpoints `GET`:

| Endpoint | O que responde |
|---|---|
| `GET /api/relatorios/tipos-grao` | Por tipo de grão: quantidade disponível (soma das pesagens), margem aplicada (5% a 20%, inversamente proporcional ao estoque), preço de venda sugerido, custo total comprado. |
| `GET /api/relatorios/volume?filialId=&balancaId=&dataInicio=&dataFim=` | Peso líquido total e quantidade de pesagens, por filial/balança, com filtros opcionais de período. |
| `GET /api/relatorios/rastreabilidade-caminhao?placa=` | Histórico cronológico de transações de um caminhão, com a pesagem vinculada (quando existir). |

### 5 — Extras (diferenciais)

- **Autenticação das balanças** (implementado): `Authorization: Bearer <token>` no endpoint
  de recepção — `401` sem token/token inexistente, `403` se o token não pertence à balança
  informada no corpo. Ver [Arquitetura](#arquitetura).
- **Desenho de arquitetura** e **sugestões de expansão**: nas seções abaixo, em vez de
  documentos separados.
- **Retentativa/idempotência** e **teste de carga**: só como sugestão documentada, sem
  implementação — ver [Sugestões de expansão](#sugestões-de-expansão).

### 6 — Uso de IA (obrigatório)

Histórico completo de prompts em [ia/prompts.md](ia/prompts.md), atualizado a cada lote
relevante de trabalho.

## Como rodar

Dois modos, dependendo do que você quer.

### Modo 1 — tudo em container (só precisa de Docker)

```bash
docker compose up -d --build   # sobe MariaDB + aplicação, localhost:8080
```

`docker compose up -d` (sem nomear serviço) sobe **todos** os serviços do `docker-compose.yml`
— hoje isso é `mariadb` + `app`. Não precisa de JDK/Maven instalados: o `Dockerfile` é
multi-stage, compila com Maven dentro do container e roda com JRE 17. As migrações Flyway são
aplicadas automaticamente na subida da aplicação.

### Modo 2 — banco em container, aplicação local via Maven (recomendado pra desenvolver)

Pré-requisitos:
- **JDK 17** instalado, com `JAVA_HOME` do sistema apontando pra ela — por questões de
  ambiente, o projeto segue apenas com Java 17 (detalhe em
  [backlog/README.md](backlog/README.md#gotchas-conhecidos)).
- **Maven** instalado (`mvn` no PATH).

```bash
docker compose up -d mariadb   # sobe só o banco (nomeando o serviço, ignora o resto)
mvn verify                     # compila, roda testes (unitário + integração)
mvn spring-boot:run            # sobe a aplicação em localhost:8080
```

Esse é o modo usado no dia a dia do desenvolvimento (TDD, os testes de integração `*IT.java`
rodam contra esse MariaDB real, ciclo de rebuild rápido sem reconstruir imagem). Os dois modos
não devem rodar ao mesmo tempo — ambos ocupam a porta 8080.

Em qualquer um dos dois modos as migrações Flyway são aplicadas automaticamente.

Chamadas de exemplo prontas em [bruno/desafio-balancas-api/](bruno/desafio-balancas-api/)
(collection do [Bruno](https://www.usebruno.com/), opcional — dá pra usar `curl`/Postman
igual). Rode "Criar Filial" antes de "Criar Balança" — o `filialId` é preenchido
automaticamente na variável de ambiente a partir da resposta, e "Criar Balança" também salva
o `token` da balança (necessário pras leituras, ver autenticação abaixo).

Pra testar a estabilização e persistência da pesagem (item 3) de ponta a ponta: crie os
cadastros com os valores padrão das requisições (Filial, Balança `BAL-01`, Caminhão
`ABC1D23`, Tipo de Grão), abra uma "Criar Transação de Transporte" pra esse caminhão/grão, e
rode a pasta [`bruno/desafio-balancas-api/pesagem/`](bruno/desafio-balancas-api/pesagem/)
inteira (Bruno Runner, executa as 20 leituras em sequência — é o tamanho da janela de
estabilização) simulando o ESP32. A 20ª leitura estabiliza; confira o resultado via
`GET /api/relatorios/rastreabilidade-caminhao?placa=ABC1D23`.

## Arquitetura

```mermaid
sequenceDiagram
    participant ESP32 as Balança (ESP32)
    participant Ctrl as PesagemController
    participant Auth as AutenticacaoBalancaService
    participant Estab as EstabilizacaoService
    participant Persist as PersistenciaPesagemService
    participant DB as MariaDB

    loop a cada 100ms enquanto peso >= 50kg (presença) na plataforma
        ESP32->>Ctrl: POST /leituras {id, plate, weight}<br/>Authorization: Bearer token
        Ctrl->>Auth: autenticar(token, id)
        Auth-->>Ctrl: OK (ou 401/403, interrompe aqui)
        Ctrl->>Estab: processarLeitura(id, plate, weight)
        Estab->>Estab: janela deslizante (20 leituras)<br/>desvio-padrão <= 2kg?
        Ctrl-->>ESP32: 202 Accepted
    end
    Note over Estab: janela cheia + estável
    Estab->>Persist: aoEstabilizar(evento)<br/>via port PesagemEstabilizadaListener
    Persist->>DB: salva Pesagem, fecha TransacaoTransporte
    Note over Estab: peso cai abaixo de 50kg (caminhão sai)<br/>sessão reinicia (OCIOSA), balança livre pro próximo
```

### Camadas

Organização por camada (`controllers/`, `services/`, `entities/`, `repositories/`,
`exceptions/`), não por feature — decisão do desenvolvimento, revisada e mantida.

- **`controllers/`**: REST, DTOs de entrada/saída, tratamento de exceção
  (`CadastroExceptionHandler` mapeia exceção de domínio → status HTTP).
- **`services/`**: regra de negócio — cálculo de estabilização, margem, custo, autenticação.
- **`entities/`** + **`repositories/`**: JPA/Hibernate, migrações Flyway versionadas.

### A decisão de porta: `EstabilizacaoService` não conhece o banco

`EstabilizacaoService` (a máquina de estados de estabilização) depende só da interface
`PesagemEstabilizadaListener` — não do JPA, não do `PesagemRepository`. Quem implementa essa
interface é `PersistenciaPesagemService`, que resolve a balança e a transação de transporte
aberta, calcula peso líquido e custo, e persiste.

Por quê: a lógica de estabilização é pura (só matemática sobre uma janela de leituras) e
precisa ser testável sem banco — os testes de `EstabilizacaoService` usam um listener mockado
e são instantâneos. Se amanhã a persistência mudasse (outro banco, uma fila, etc.), a máquina
de estados nem precisaria saber.

Balança ou transação não encontrada durante a persistência **não lança exceção** — só loga um
aviso e ignora a leitura. É proposital: o protocolo é fire-and-forget, então quebrar a
recepção por causa de um cadastro faltando derrubaria o fluxo de ingestão inteiro.

### Mecânica de estabilização: janela deslizante + desvio-padrão

O "2 segundos" que aparece pelo projeto (20 leituras × 100ms) é a **decorrência** da janela
mínima, não um temporizador — fácil de ler errado. Não existe um `setTimeout` esperando 2s
pra decidir nada; a lógica é inteiramente sobre o quanto as últimas leituras **variam** entre
si:

1. Cada leitura entra numa janela deslizante (`Deque` de tamanho fixo, 20 posições). Com a
   janela já cheia, a leitura mais antiga sai pra dar lugar à nova — por isso "deslizante",
   não um contador que zera ao chegar em 20.
2. A cada leitura, com a janela cheia, calcula-se o **desvio-padrão** das 20 leituras atuais.
   Desvio-padrão mede o quanto os valores se espalham em torno da própria média: leituras
   ainda oscilando (peso se acomodando na balança) geram desvio alto; leituras praticamente
   iguais entre si (peso já parado) geram desvio baixo — é a métrica de "ruído" da janela.
3. Quando esse desvio-padrão cai abaixo de **2kg**, a **média** das 20 leituras da janela é
   considerada o peso estabilizado — é esse valor que vira `pesoBrutoEstabilizado` na
   `Pesagem` persistida.

Exemplo concreto: um caminhão de ~32000kg sobe na balança. As primeiras leituras oscilam
bastante — `31850, 32200, 31900, 32150, ...` — desvio-padrão alto, nada acontece, a sessão só
fica `RASTREANDO`. Conforme o peso se acomoda na plataforma, as leituras convergem —
`32001, 31999, 32000, 32002, ...` — o desvio-padrão cai, e assim que fica abaixo de 2kg (com
a janela já cheia), a pesagem estabiliza nessa média.

Por que desvio-padrão e não só "esperar 2 segundos e pronto": 2 segundos é o **mínimo** —
tempo pra encher a janela de 20 leituras a 100ms — não uma garantia de que o peso já parou de
balançar. Se o caminhão demorar mais que isso pra acomodar (vento, rampa, frenagem brusca), a
janela continua deslizando normalmente; o desvio-padrão das leituras **mais recentes** é quem
decide o momento certo, não um cronômetro fixo. Isso evita persistir um peso "quase estável"
só porque um timer estourou no momento errado.

### Detecção de presença e reinício da sessão

A máquina de estados de `EstabilizacaoService` não reage só ao desvio-padrão — antes disso,
cada leitura passa por um filtro de **presença mínima** (`peso >= 50kg`). Abaixo desse limite,
a plataforma é considerada vazia:

- Se a sessão da balança ainda não estava `ESTÁVEL`, a leitura é só ignorada (ruído de
  plataforma vazia entre um caminhão e outro).
- Se a sessão **já estava `ESTÁVEL`** (pesagem anterior já persistida) e o peso cai abaixo do
  mínimo, a sessão é **reiniciada** (`OCIOSA`, janela limpa) — é o sinal de que o caminhão
  saiu da balança, liberando-a pro próximo. Sem esse reinício, a balança ficaria travada em
  `ESTÁVEL` para sempre depois da primeira pesagem.
- Enquanto a sessão está `ESTÁVEL` e o peso continua acima do mínimo (caminhão parado na
  balança depois de já ter pesado), novas leituras são ignoradas sem reiniciar nada — é o que
  garante a persistência **uma única vez** por presença, mesmo que o ESP32 continue mandando
  leituras a cada 100ms.

Cada balança tem sua própria `SessaoBalanca` num `Map` (`ConcurrentHashMap`), com o acesso a
cada sessão individual sincronizado (`synchronized (sessao)`) — balanças diferentes processam
leituras concorrentemente sem se bloquear uma à outra; só leituras da **mesma** balança
serializam entre si.

### Autenticação das balanças

Contrato do JSON é fixo pelo protocolo do ESP32 (`id`, `plate`, `weight`) — não dá pra
acrescentar um campo de token no corpo sem quebrá-lo. Autenticação entra via **header HTTP**
(`Authorization: Bearer <token>`), validada por um service comum (`AutenticacaoBalancaService`)
chamado no início do `PesagemController`, não por um filtro/interceptor Spring Security —
evita trazer uma dependência nova só pra essa checagem, já que a separação
HTTP/regra-de-negócio continua garantida com um service isolado e testável.

O `token` é gerado automaticamente na criação da `Balanca` e pertence a ela especificamente —
por isso o `403` quando o token é válido mas o `id` do corpo não bate com o dono do token
(evita que um token vazado de uma balança seja usado pra forjar leituras em nome de outra).

### `quantidadeDisponivel` nunca é um contador armazenado

O relatório de custo/margem por tipo de grão calcula `quantidadeDisponivel` somando
`pesoLiquido` de todas as pesagens daquele grão (`SUM(...) GROUP BY tipoGrao`), a cada
chamada — nunca um contador incrementado a cada pesagem. Um contador exigiria `UPDATE`
concorrente no mesmo registro toda vez que uma pesagem estabiliza (potencialmente várias
balanças ao mesmo tempo), o que é exatamente o tipo de disputa que se quer evitar. Somar
direto do histórico é sempre correto, sem lock — o preço é uma query um pouco mais pesada,
irrelevante nesse volume de dados.

### Limitação conhecida: estado de estabilização em memória

O `Map<String, SessaoBalanca>` de `EstabilizacaoService` vive na memória da instância — cada
balança tem sua sessão de janela deslizante isolada por processo. Isso funciona perfeitamente
com **1 réplica** da aplicação. Com 2+ réplicas atrás de um load balancer sem sticky session,
leituras da mesma balança podem cair em instâncias diferentes, e cada uma veria só uma parte
da janela — nunca estabilizaria corretamente. Discussão e alternativas em
[Sugestões de expansão](#sugestões-de-expansão).

## Testes

TDD como padrão em todo o projeto (teste antes da implementação, sempre que a história
permitia teste automatizado) — exceção documentada e explícita: os tópicos 2 e 3 tiveram uma
primeira versão validada só manualmente (`curl`/logs) antes do backlog formal existir;
testes retroativos foram escritos depois, reaproveitando a lógica sem alterar comportamento
(ver [backlog/README.md](backlog/README.md)).

- **JUnit 5 + Mockito** pra unidade/slice (`mvn test`, rápido, sem depender de banco).
- **Testes de integração** (`*IT.java`, sufixo do Maven Failsafe) rodam contra o **MariaDB
  real** do `docker-compose` — Testcontainers não funciona neste ambiente Windows (detalhe em
  [backlog/README.md](backlog/README.md#gotchas-conhecidos)). `mvn verify` roda tudo, precisa
  de `docker compose up -d` de pé.
- **JaCoCo**: `mvn test` já gera `target/site/jacoco/index.html`. Cobertura atual: **~97% de
  linha**. O projeto já partia de ~95% graças ao TDD praticado desde o início — as lacunas
  reais encontradas e fechadas eram métodos inteiros nunca exercitados (ex: o caminho de
  sucesso de alguns endpoints `GET /{id}` só tinha teste do 404), não branches de validação
  esquecidos. Conscientemente não perseguidos: construtores protegidos exigidos pelo JPA e o
  `main()` da aplicação — boilerplate sem lógica.

## Sugestões de expansão

Diferenciais discutidos e decididos como **documentação apenas** nesta rodada (não
implementados) — refinamento socrático do backlog, 12/ago/26.

### Escala horizontal (Redis)

Ver [limitação conhecida](#limitação-conhecida-estado-de-estabilização-em-memória) acima. Pra
escalar pra múltiplas réplicas sem sticky session, a `SessaoBalanca` (janela deslizante de
cada balança) precisaria sair da memória do processo e ir pra um store compartilhado — Redis
é a escolha natural (estrutura de dados nativa pra lista/deque, TTL pra expirar sessões
órfãs se uma balança parar de mandar leitura no meio de uma pesagem). Alternativa mais barata
sem mudar nada de código: sticky session no load balancer, roteando sempre a mesma balança
(por IP ou por `id`) pra mesma réplica — funciona até um certo número de balanças, sem a
complexidade operacional de mais um serviço.

### Retentativa e idempotência do lado da balança

O protocolo é fire-and-forget — a balança não espera resposta, então uma retentativa de
verdade só poderia ser implementada no firmware do ESP32, fora do controle deste backend.

Do lado do servidor, "idempotência" nesse cenário é menos sobre rejeitar duplicatas exatas (o
peso muda a cada 100ms, então dois envios nunca são idênticos) e mais sobre a garantia que já
existe hoje: `EstabilizacaoService` só chama o listener de persistência **uma vez** por
presença estabilizada do caminhão na balança — reenvios (mesmo fora de ordem ou duplicados)
não geram pesagens duplicadas no banco. Essa proteção "de fato" já vem de graça da máquina de
estados.

O que faltaria pra retentativa real: a balança guardar localmente a última leitura enviada
com sucesso e reenviar em caso de falha de rede, com um identificador de sequência pro
servidor descartar reenvios da mesma leitura já processada — mudança de firmware, não de
backend.

### Sugestão de teste de carga/volume

Cenário de carga conhecido: N balanças, cada uma mandando uma leitura a cada 100ms enquanto
detecta peso (até 20 leituras/~2s por estabilização). `POST /api/balancas/leituras` é o
endpoint que sofre essa carga — os demais (cadastro, relatórios) são de uso
esporádico/administrativo.

Proposta (não executada, só documentada):
- **Ferramenta**: [k6](https://k6.io/) — script em JavaScript, output direto de percentis
  (p95/p99), relevante porque o endpoint é fire-and-forget e não pode acumular latência sob
  concorrência.
- **Cenário principal**: M balanças concorrentes (ex: 50, 200, 1000), cada uma enviando ~20
  leituras a 100ms de intervalo (replicando o ESP32), medindo throughput e p95/p99 de
  latência.
- **Cenário de estabilização sob concorrência**: taxa de estabilizações corretas vs. leituras
  enviadas, validando que o `SessaoBalanca` por balança não sofre corrupção sob concorrência
  entre balanças diferentes.
- **Métrica de sucesso sugerida**: p95 < 100ms (tem que ser mais rápido que o intervalo de
  envio da balança, senão leituras começam a se acumular), sem erros 5xx.
- **Limitação a documentar**: como o estado de estabilização é em memória por instância
  (ver acima), o teste de carga só é representativo com **1 réplica** — testar múltiplas
  réplicas exigiria primeiro resolver o compartilhamento de estado (Redis).

### Próximos relatórios

Fora do escopo consciente desta rodada (sem história aberta pra isso): saúde operacional das
balanças — tempo médio de estabilização, taxa de leituras rejeitadas antes de estabilizar,
balanças que nunca estabilizam (possível indício de sensor com problema).
