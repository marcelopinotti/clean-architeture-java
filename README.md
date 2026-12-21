<div align="center">

# Vigia - Clean Architeture

**Monitor de disponibilidade de serviços HTTP, feito com Clean Architecture em Java + Spring Boot**

Cadastre URLs, verifique se elas estão no ar, guarde o histórico de verificações (sucesso e tempo de resposta) e acompanhe incidentes.

<br>

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-11.8-003545?style=for-the-badge&logo=mariadb&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white)
![Hibernate](https://img.shields.io/badge/JPA-Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-wrapper-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![JUnit5](https://img.shields.io/badge/JUnit-5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Testcontainers](https://img.shields.io/badge/Testcontainers-tests-2E8B57?style=for-the-badge&logo=docker&logoColor=white)
![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-observability-425CC7?style=for-the-badge&logo=opentelemetry&logoColor=white)
![Prometheus](https://img.shields.io/badge/Prometheus-metrics-E6522C?style=for-the-badge&logo=prometheus&logoColor=white)
![Postman](https://img.shields.io/badge/Postman-collection-FF6C37?style=for-the-badge&logo=postman&logoColor=white)
![Terraform](https://img.shields.io/badge/Terraform-IaC-844FBA?style=for-the-badge&logo=terraform&logoColor=white)
![AWS](https://img.shields.io/badge/AWS-EC2-FF9900?style=for-the-badge&logo=amazonwebservices&logoColor=white)

</div>

---

## 📑 Sumário

- [Sobre o projeto](#-sobre-o-projeto)
- [Funcionalidades](#-funcionalidades)
- [Stack](#-stack)
- [Arquitetura](#-arquitetura)
- [Fluxo de uma verificação](#-fluxo-de-uma-verificação)
- [Modelo de dados](#-modelo-de-dados)
- [Ciclo de vida do incidente](#-ciclo-de-vida-do-incidente)
- [Como rodar](#-como-rodar)
- [Deploy na AWS com Terraform](#️-deploy-na-aws-com-terraform)
- [Endpoints da API](#-endpoints-da-api)
- [Testes](#-testes)
- [Estrutura de pastas](#-estrutura-de-pastas)

---

## 🔎 Sobre o projeto

O **Vigia** responde a uma pergunta simples: *"meu serviço está no ar?"*

1. Você cadastra um **serviço** (nome, URL e intervalo de verificação em segundos, mínimo de 10).
2. O Vigia faz um `GET` na URL e grava uma **verificação**: deu certo (status 2xx) ou não, e quanto tempo levou.
3. Um agendador repete isso sozinho, respeitando o intervalo de cada serviço.
4. Quando um serviço cai, o Vigia abre um **incidente**. Se continuar caindo, o incidente é escalado. Quando o serviço volta, o incidente é resolvido sozinho.

O projeto também serve de estudo de **Clean Architecture**: as regras de negócio (`core`) não conhecem Spring, JPA nem HTTP. Tudo que é framework fica em `infra` e conversa com o `core` por interfaces (gateways).

---

## ✨ Funcionalidades

| Módulo | O que faz |
| --- | --- |
| 🧩 **Serviços** | Cadastrar, listar, buscar, atualizar, pausar, retomar e remover |
| 📡 **Verificações** | Verificar um serviço sob demanda, consultar as N últimas e buscar uma por ID |
| ⏱️ **Agendador** | A cada 10 s verifica os serviços **ativos** cujo intervalo já venceu. A última verificação vem do banco, então reiniciar o app não faz verificar tudo de novo |
| 🚨 **Incidentes** | Abertos, escalados e resolvidos sozinhos pelo resultado das verificações. Reconhecimento e resolução manuais pela API. Busca por ID, incidente ativo e histórico |
| 🛡️ **Erros** | Respostas no padrão `ProblemDetail` (RFC 9457): 404 para recurso inexistente, 400 para entrada inválida, 409 para transição de estado proibida |

---

## 🧰 Stack

| Camada | Tecnologia | Para quê |
| --- | --- | --- |
| Linguagem | **Java 25** | Records, `Optional`, streams |
| Framework | **Spring Boot 4.2** (Web MVC, Validation, Scheduling) | API REST, validação de entrada, tarefas agendadas |
| Cliente HTTP | **Spring `RestClient`** | Fazer o `GET` nos serviços monitorados (timeout de 5 s) |
| Persistência | **Spring Data JPA / Hibernate** | Repositórios e mapeamento das entidades |
| Banco | **MariaDB 11.8** | Armazenamento |
| Migrações | **Flyway** | Versionamento do schema (`ddl-auto: validate`) |
| Observabilidade | **Actuator, OpenTelemetry, Micrometer + Prometheus, datasource-micrometer** | Saúde, métricas e tracing (inclusive das queries) |
| Infra local | **Docker Compose** | Sobe o MariaDB |
| Nuvem | **Terraform + AWS** (VPC, EC2 Graviton, Security Group) | Sobe a aplicação e o banco numa EC2 |
| Testes | **JUnit 5, Mockito, Spring MVC Test, Testcontainers** (MariaDB + Grafana LGTM) | Unitários, de controller e de integração |
| Build | **Maven Wrapper** | Não precisa ter Maven instalado |

---

## 🏛️ Arquitetura

As dependências apontam **sempre para dentro**: a `infra` conhece o `core`, o `core` não conhece a `infra`.

```mermaid
flowchart LR
    subgraph Entrada["🚪 Entradas (infra)"]
        C1[ServicoController]
        C2[VerificacaoController]
        C3[IncidenteController]
        S[VerificacaoScheduler<br/>⏱️ a cada 10s]
    end

    subgraph Core["💎 Core: regras de negócio, sem framework"]
        UC[Use Cases<br/>Salvar / Atualizar / Pausar / Remover<br/>VerificarServico<br/>Reconhecer / Resolver incidente ...]
        E[Entidades<br/>Servico · Verificacao<br/>Incidente · ResultadoHttp]
        G{{Gateways<br/>ServicoGateway<br/>VerificacaoGateway<br/>IncidenteGateway<br/>VerificadorHttp}}
        UC --> E
        UC --> G
    end

    subgraph Saida["🔌 Adaptadores (infra)"]
        RG[RepositoryGateways<br/>+ Mappers]
        RC[RestClientVerificadorHttp]
        JPA[(Spring Data JPA)]
    end

    C1 & C2 & C3 & S --> UC
    RG -. implementa .-> G
    RC -. implementa .-> G
    RG --> JPA --> DB[(🐬 MariaDB)]
    RC --> WEB((🌐 URL monitorada))
```

**Quem é quem:**

- **Entidades** (`core/entities`): `Servico` é um record que se valida sozinho (nome obrigatório, intervalo ≥ 10 s) e tem a flag `ativo`. `Verificacao` e `ResultadoHttp` são records. `Incidente` é mutável e guarda as regras de transição de status (`escalar`, `reconhecer`, `resolver`).
- **Use cases** (`core/usecase`): uma classe por ação, com um método `executar(...)`. São Java puro; os beans são registrados em `infra/config/BeanConfig`.
- **Gateways** (`core/gateway`): interfaces (portas) que o core precisa. Nenhuma delas sabe que existe banco ou HTTP.
- **Infra**: controllers e scheduler são as portas de entrada; `*RepositoryGateway` + `*EntityMapper` traduzem domínio ⇄ JPA; `RestClientVerificadorHttp` faz a chamada HTTP real.

---

## 🔁 Fluxo de uma verificação

```mermaid
sequenceDiagram
    autonumber
    actor U as Cliente / Scheduler
    participant C as VerificacaoController
    participant UC as VerificarServicoUseCase
    participant SG as ServicoGateway
    participant VH as VerificadorHttp
    participant VG as VerificacaoGateway
    participant DB as MariaDB
    participant W as URL monitorada

    U->>C: POST /verificacoes { servicoId }
    C->>UC: executar(servicoId)
    UC->>SG: buscarPorId(servicoId)
    SG->>DB: SELECT servico
    alt serviço não existe
        UC-->>C: ServicoNaoEncontradoException
        C-->>U: 404 ProblemDetail
    else serviço encontrado
        UC->>VH: verificar(url)
        VH->>W: GET url (timeout 5s)
        W-->>VH: status HTTP / timeout / erro
        VH-->>UC: ResultadoHttp(sucesso = 2xx, tempoRespostaMs)
        UC->>VG: salvar(Verificacao)
        VG->>DB: INSERT verificacoes
        UC->>DB: busca incidente ativo
        alt falhou e não há incidente ativo
            UC->>DB: INSERT incidente ABERTO
        else falhou de novo com incidente ABERTO
            UC->>DB: UPDATE status = ESCALADO
        else respondeu e há incidente ativo
            UC->>DB: UPDATE status = RESOLVIDO
        end
        UC-->>C: Verificacao
        C-->>U: 201 Created + VerificacaoResponse
    end
```

> Timeout, DNS que não resolve, conexão recusada e respostas 4xx/5xx contam como `sucesso: false`. Nenhum desses casos derruba a requisição.

---

## 🗄️ Modelo de dados

Criado pelas migrações Flyway em `src/main/resources/db/migration`:

```mermaid
erDiagram
    SERVICO ||--o{ VERIFICACOES : "é verificado em"
    SERVICO ||--o{ INCIDENTES : "tem"

    SERVICO {
        uuid id PK
        varchar nome
        varchar url
        int intervalo_segundos
        boolean ativo
    }
    VERIFICACOES {
        uuid id PK
        uuid servico_id FK
        timestamp momento
        boolean sucesso
        bigint tempo_resposta_ms
    }
    INCIDENTES {
        uuid id PK
        uuid servico_id FK
        timestamp aberto_em
        varchar status
        timestamp resolvido_em
    }
```

| Migração | O que faz |
| --- | --- |
| `V1__Create_Table.sql` | Cria `servico`, `verificacao` e `resultado` |
| `V2__Create_incidentes_table.sql` | Cria `incidentes` com índice `(servico_id, status, aberto_em)` |
| `V3__Rename_verificacao_table.sql` | Renomeia `verificacao` → `verificacoes` |
| `V4__Servico_ativo_e_remove_resultado.sql` | Adiciona `servico.ativo` (padrão `true`) e remove a tabela `resultado`, que não era usada |

---

## 🚨 Ciclo de vida do incidente

```mermaid
stateDiagram-v2
    [*] --> ABERTO: verificação falhou
    ABERTO --> ESCALADO: falhou de novo
    ABERTO --> RECONHECIDO: PATCH /reconhecer
    ESCALADO --> RECONHECIDO: PATCH /reconhecer
    ABERTO --> RESOLVIDO: voltou a responder / PATCH
    ESCALADO --> RESOLVIDO: voltou a responder / PATCH
    RECONHECIDO --> RESOLVIDO: voltou a responder / PATCH
    RESOLVIDO --> [*]
```

| Evento | O que acontece |
| --- | --- |
| Verificação falha e não há incidente ativo | Abre um incidente `ABERTO` |
| Verificação falha e o incidente está `ABERTO` | Passa para `ESCALADO` |
| Verificação falha e o incidente está `ESCALADO` ou `RECONHECIDO` | Nada muda |
| Verificação dá certo e há incidente ativo | Passa para `RESOLVIDO` e grava `resolvidoEm` |
| `PATCH /incidentes/{id}/reconhecer` | Passa para `RECONHECIDO` (alguém assumiu). Em incidente resolvido devolve `409` |
| `PATCH /incidentes/{id}` | Resolve na mão. Num incidente já resolvido, não muda nada |

**Ativo** é qualquer incidente cujo status não é `RESOLVIDO`.

---

## 🚀 Como rodar

### Pré-requisitos

- ☕ **JDK 25**: o `maven-compiler-plugin` compila com `source/target 25`
- 🐳 **Docker** com Docker Compose (Docker Desktop no Windows)

### Passo a passo

**1. Clone o repositório**

```bash
git clone https://github.com/marcelopinotti/clean-architeture-java.git
cd clean-architeture-java
```

**2. Crie o `.env` a partir do exemplo e troque as senhas**

```bash
cp .env.example .env              # Linux / macOS / WSL
Copy-Item .env.example .env       # PowerShell
```

| Variável | Descrição | Exemplo |
| --- | --- | --- |
| `DB_NAME` | Nome do banco | `vigia` |
| `DB_USER` | Usuário da aplicação | `vigia` |
| `DB_PASSWORD` | Senha do usuário da aplicação | *defina a sua* |
| `DB_ROOT_PASSWORD` | Senha do root do MariaDB | *defina a sua* |
| `DB_HOST` | Host do banco | `localhost` |
| `DB_PORT` | Porta do banco | `3306` |

O Spring lê o `.env` sozinho (`spring.config.import`) e o Docker Compose usa as mesmas variáveis. O `.env` está no `.gitignore`: não faça commit dele.

**3. Suba o banco**

```bash
docker compose up -d
```

> Como o projeto tem `spring-boot-docker-compose`, o Spring também sobe o `compose.yaml` sozinho ao iniciar, se o banco ainda não estiver de pé.

**4. Rode a aplicação**

```bash
./mvnw spring-boot:run            # Linux / macOS / WSL
.\mvnw.cmd spring-boot:run        # Windows
```

O Flyway aplica as migrações na subida. A API fica em **http://localhost:8081**.

**5. Teste**

```bash
curl http://localhost:8081/actuator/health
```

Para parar o banco: `docker compose down`. Os dados ficam guardados no volume `mariadb-data`. Para apagar tudo: `docker compose down -v`.

---

## ☁️ Deploy na AWS com Terraform

A pasta `terraform/` sobe o Vigia numa EC2 da AWS, com o MariaDB rodando em Docker na mesma máquina.

```mermaid
flowchart LR
    DEV([💻 Seu IP]) -- "SSH :22 · API :8081" --> SG
    subgraph VPC["VPC 10.0.0.0/16"]
        subgraph SUB["Subnet pública 10.0.1.0/24"]
            SG[[Security Group<br/>só libera o seu IP]] --> EC2
            subgraph EC2["EC2 t4g.small · Amazon Linux 2023"]
                APP[☕ vigia.jar<br/>systemd] --> DB[(🐬 MariaDB<br/>Docker · 127.0.0.1)]
            end
        end
    end
    EC2 -- "GET nas URLs monitoradas" --> IGW((🌐 Internet Gateway))
```

| Arquivo | O que cria |
| --- | --- |
| `vpc.tf` | VPC, subnet pública, internet gateway e rota para a internet |
| `security_groups.tf` | Libera SSH (22) e API (8081) **só para o seu IP**. Saída liberada, porque a app precisa chamar as URLs monitoradas |
| `key_pair.tf` | Par de chaves a partir da sua chave pública local (`~/.ssh/id_ed25519.pub`) |
| `ec2.tf` | EC2 ARM (Graviton). O `user_data` instala Java 25 e Docker, sobe o MariaDB ouvindo só em `localhost` e cria o serviço `vigia` no systemd |
| `outputs.tf` | IP público, URL da API e o comando de SSH |

### Pré-requisitos

- **Terraform** e **AWS CLI** com credenciais configuradas (`aws configure`)
- Uma chave SSH em `~/.ssh/id_ed25519.pub` (crie com `ssh-keygen -t ed25519` se não tiver)

### Passo a passo

**1. Configure as variáveis**

```bash
cd terraform
cp terraform.tfvars.example terraform.tfvars
```

| Variável | Descrição | Padrão |
| --- | --- | --- |
| `meu_ip` | Seu IP público com `/32` (`curl ifconfig.me`) | *obrigatória* |
| `db_password` | Senha do banco | *obrigatória* |
| `public_key_path` | Chave pública enviada para a EC2 | `~/.ssh/id_ed25519.pub` |
| `instance_type` | Tamanho da EC2 (precisa ser ARM) | `t4g.small` |
| `aws_region` | Região | `us-east-1` |

O `terraform.tfvars` e o `terraform.tfstate` estão no `.gitignore`: não faça commit deles.

**2. Suba a infraestrutura**

```bash
terraform init
terraform apply
```

A máquina leva uns 2 minutos para terminar de instalar tudo.

**3. Gere o jar e envie para a EC2**

```bash
cd ..
./mvnw clean package -DskipTests
scp -i ~/.ssh/id_ed25519 target/vigia-0.0.1-SNAPSHOT.jar ec2-user@<ip_publico>:/tmp/vigia.jar
ssh -i ~/.ssh/id_ed25519 ec2-user@<ip_publico> 'sudo mv /tmp/vigia.jar /opt/vigia/ && sudo systemctl restart vigia'
```

O `<ip_publico>` aparece no fim do `apply` (ou em `terraform output`). Para atualizar a aplicação depois, repita este passo.

**4. Teste**

```bash
curl http://<ip_publico>:8081/actuator/health
```

### Acessar a máquina

```bash
ssh -i ~/.ssh/id_ed25519 ec2-user@<ip_publico>

systemctl status vigia            # a aplicação está rodando?
sudo journalctl -u vigia -f       # log da aplicação ao vivo
sudo docker logs mariadb          # log do banco
```

> Se o seu IP mudar, o SSH e a API param de responder. Atualize `meu_ip` no `terraform.tfvars` e rode `terraform apply` de novo (só o Security Group é alterado).

### Destruir

```bash
terraform destroy
```

A EC2 cobra por hora. Destrua quando não estiver usando. O banco é apagado junto.

---

## 📡 Endpoints da API

Base URL: `http://localhost:8081`

### 🧩 Serviços: `/servicos`

| Método | Rota | Descrição | Resposta |
| --- | --- | --- | --- |
| `POST` | `/servicos` | Cadastra um serviço (começa ativo) | `201` · `400` se inválido |
| `GET` | `/servicos` | Lista todos | `200` |
| `GET` | `/servicos/{id}` | Busca por ID | `200` · `404` |
| `PUT` | `/servicos/{id}` | Atualiza nome, URL e intervalo (mantém pausado ou ativo) | `200` · `400` · `404` |
| `PATCH` | `/servicos/{id}/pausar` | Para o monitoramento automático | `200` · `404` |
| `PATCH` | `/servicos/{id}/retomar` | Volta a monitorar | `200` · `404` |
| `DELETE` | `/servicos/{id}` | Remove o serviço **com as verificações e os incidentes dele** | `204` · `404` |

```bash
curl -X POST http://localhost:8081/servicos \
  -H "Content-Type: application/json" \
  -d '{ "nome": "API de exemplo", "url": "https://example.com", "intervaloSegundos": 30 }'
```

```json
{
  "id": "04f7d6a5-7268-42be-a4a6-ff9474f30923",
  "nome": "API de exemplo",
  "url": "https://example.com",
  "intervaloSegundos": 30,
  "ativo": true
}
```

Validação: `nome` e `url` obrigatórios, `intervaloSegundos` ≥ 10. O `PUT` usa o mesmo corpo do `POST`.

> A verificação manual (`POST /verificacoes`) funciona também com o serviço pausado. Pausar só desliga o agendador.

### 📡 Verificações: `/verificacoes`

| Método | Rota | Descrição | Resposta |
| --- | --- | --- | --- |
| `POST` | `/verificacoes` | Verifica um serviço agora | `201` · `404` se o serviço não existe |
| `GET` | `/verificacoes?servicoId={id}&quantidade={n}` | As `n` verificações mais recentes, da mais nova para a mais antiga | `200` · `400` se `n` ≤ 0 |
| `GET` | `/verificacoes/{id}` | Busca uma verificação | `200` · `404` |

```bash
curl -X POST http://localhost:8081/verificacoes \
  -H "Content-Type: application/json" \
  -d '{ "servicoId": "04f7d6a5-7268-42be-a4a6-ff9474f30923" }'
```

```json
{
  "id": "9b1c2f0e-3d4a-4f5b-8c6d-7e8f9a0b1c2d",
  "servicoId": "04f7d6a5-7268-42be-a4a6-ff9474f30923",
  "momento": "2026-12-20T19:30:00Z",
  "sucesso": true,
  "tempoRespostaMs": 142
}
```

### 🚨 Incidentes: `/incidentes`

| Método | Rota | Descrição | Resposta |
| --- | --- | --- | --- |
| `GET` | `/incidentes/{id}` | Busca por ID | `200` · `404` |
| `GET` | `/incidentes/ativo/{servicoId}` | Incidente ativo do serviço | `200` · `404` se não há |
| `GET` | `/incidentes?servicoId={id}` | Histórico do serviço, do mais recente para o mais antigo | `200` |
| `PATCH` | `/incidentes/{id}/reconhecer` | Marca como reconhecido | `200` · `404` · `409` se já resolvido |
| `PATCH` | `/incidentes/{id}` | Resolve o incidente | `200` · `404` |

```json
{
  "id": "10000000-0000-0000-0000-000000000002",
  "servicoId": "04f7d6a5-7268-42be-a4a6-ff9474f30923",
  "abertoEm": "2026-12-20T18:00:00Z",
  "status": "RESOLVIDO",
  "resolvidoEm": "2026-12-20T19:31:00Z"
}
```

### ❌ Formato de erro

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Serviço não encontrado: 04f7d6a5-7268-42be-a4a6-ff9474f30923",
  "instance": "/servicos/04f7d6a5-7268-42be-a4a6-ff9474f30923"
}
```

### 📮 Postman

Importe o arquivo [`api.postman_collection.json`](api.postman_collection.json). Funciona no Postman e no **Bruno** (Import Collection → Postman Collection). Tem todas as rotas, e os requests de criar, verificar e listar salvam `servicoId`, `verificacaoId` e `incidenteId` nas variáveis sozinhos. Para ver o ciclo de um incidente: **Criar serviço que falha** → **Executar verificação** 2x (abre e escala) → **Buscar incidente ativo** → **Reconhecer** → **Resolver**.

### 📈 Actuator

| Rota | Descrição |
| --- | --- |
| `/actuator/health` | Saúde da aplicação e do banco |

Para expor mais endpoints (`metrics`, `prometheus`), use `management.endpoints.web.exposure.include` no `application.yaml`.

---

## 🧪 Testes

```bash
./mvnw test            # Linux / macOS / WSL
.\mvnw.cmd test        # Windows
```

| Tipo | Classes | O que cobre |
| --- | --- | --- |
| Domínio | `ServicoTest` | Validações do record `Servico` |
| Use cases (unitário, com fakes em memória e `Clock` fixo) | `ServicoUseCasesTest`, `VerificarServicoUseCaseTest`, `BuscarUltimasVerificacoesUseCaseTest`, `IncidenteUseCasesTest` | Regras de negócio sem Spring: CRUD e pausa de serviço, abrir/escalar/resolver incidente pela verificação, reconhecer, quantidade inválida |
| Controller | `ServicoControllerTest`, `VerificacaoControllerTest` | Rotas, status HTTP e validação (400, 404, 204) |
| Agendador | `VerificacaoSchedulerTest` | Pula serviços pausados e com intervalo não vencido; um erro não para os outros |
| Infra | `IncidenteEntityMapperTest`, `IncidenteRepositoryGatewayTest` | Tradução domínio ⇄ JPA |
| Integração | `VigiaApplicationTests`, `PersistenciaIntegrationTest` | Contexto inteiro e migrações reais com **Testcontainers** (MariaDB + Grafana LGTM): `LIMIT` das últimas verificações, flag `ativo`, remoção em cascata |

> ⚠️ Os testes de integração precisam do **Docker rodando**.

Para subir a aplicação com banco e observabilidade em containers, sem `.env`, rode a classe `TestVigiaApplication` pela IDE.

---

## 🗂️ Estrutura de pastas

```text
src/
├── main/
│   ├── java/com/marcelo/vigia/
│   │   ├── VigiaApplication.java           # @SpringBootApplication + @EnableScheduling
│   │   ├── core/                           # 💎 regras de negócio, Java puro
│   │   │   ├── entities/                   # Servico, Verificacao, Incidente, ResultadoHttp
│   │   │   ├── enums/                      # Status do incidente
│   │   │   ├── exceptions/                 # ServicoNaoEncontrado, QuantidadeInvalida
│   │   │   ├── gateway/                    # Portas: ServicoGateway, VerificacaoGateway, IncidenteGateway, VerificadorHttp
│   │   │   └── usecase/
│   │   │       ├── servico/                # Salvar, Atualizar, AlterarAtivo, Remover, BuscarPorId, Listar
│   │   │       ├── verificacao/            # VerificarServico (+ incidentes), BuscarUltimas, BuscarPorId
│   │   │       └── incidente/              # BuscarPorId, BuscarAtivo, BuscarPorServico, Atualizar, Reconhecer
│   │   └── infra/                          # 🔌 tudo que é framework
│   │       ├── config/BeanConfig.java      # Registra os use cases como beans
│   │       ├── controller/                 # REST: Servico, Verificacao, Incidente
│   │       ├── dto/                        # Requests/Responses (records + Bean Validation)
│   │       ├── exception/                  # GlobalExceptionHandler → ProblemDetail
│   │       ├── gateway/                    # Implementações das portas + mappers
│   │       ├── persistence/                # Entidades JPA + Spring Data repositories
│   │       └── scheduler/                  # VerificacaoScheduler
│   └── resources/
│       ├── application.yaml
│       └── db/migration/                   # V1 a V4 (Flyway)
└── test/                                   # Unitários, controller, infra e integração
terraform/                                  # ☁️ VPC, Security Group, key pair e EC2 na AWS
```

---

<div align="center">

Feito por **Marcelo Pinotti** · Clean Architecture na prática ☕

</div>
