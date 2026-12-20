# Vigia

Base de uma aplicação para acompanhar a disponibilidade de serviços HTTP, registrar verificações e organizar incidentes.

## Situação do projeto

O projeto já tem o modelo inicial de serviços, verificações e incidentes, contratos (`gateways`) para persistência e uma interface para executar verificações HTTP. Também inicializa com Spring Boot e configura MariaDB e Flyway.

O caso de uso `VerificarServico` mostra o fluxo de ponta a ponta na camada de aplicação: busca o serviço, consulta a URL pelo verificador HTTP, salva a verificação e retorna o registro criado. Há testes para sucesso, falha HTTP e serviço inexistente.

Esta versão é a fundação do sistema: ainda não há adaptadores concretos de persistência, endpoints REST nem uma rotina agendada de monitoramento implementados.

### Casos de uso implementados

- **Serviços:** salvar, buscar por ID e listar.
- **Verificações:** verificar um serviço e consultar as verificações mais recentes.
- **Incidentes:** consultar por ID ou buscar o incidente ativo de um serviço.

A abertura e a resolução de incidentes ainda não foram definidas como casos de uso, pois as regras para essas mudanças de estado não estão especificadas.

## Tecnologias

- Java 21
- Spring Boot 4
- MariaDB 11.8
- Flyway para migrações do banco
- Maven Wrapper
- JUnit e Testcontainers

## Requisitos

- JDK 21 ou superior
- Docker Desktop com Docker Compose

## Como executar

No PowerShell, na pasta do projeto:

1. Crie seu arquivo local de configuração a partir do exemplo:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Edite `.env` e defina suas próprias senhas. O arquivo `.env` local não deve ser enviado ao controle de versão.
3. Inicie o MariaDB:

   ```powershell
   docker compose up -d
   ```

4. Execute a aplicação:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

A aplicação fica configurada para iniciar na porta `8081`; o MariaDB fica disponível na porta `3306`.

Para parar o banco:

```powershell
docker compose down
```

Os dados do MariaDB são mantidos no volume `mariadb-data`.

## Configuração

As configurações de conexão são lidas do `.env`:

| Variável | Descrição | Valor de exemplo |
| --- | --- | --- |
| `DB_NAME` | Banco de dados | `vigia` |
| `DB_USER` | Usuário da aplicação | `vigia` |
| `DB_PASSWORD` | Senha do usuário da aplicação | Defina localmente |
| `DB_ROOT_PASSWORD` | Senha do usuário root do MariaDB | Defina localmente |
| `DB_HOST` | Host do banco visto pela aplicação | `localhost` |
| `DB_PORT` | Porta do banco | `3306` |

O Spring Boot importa o `.env` ao iniciar, e o Docker Compose usa as mesmas variáveis para configurar o MariaDB.

## Estrutura principal

```text
src/
├── main/
│   ├── java/com/marcelo/vigia/
│   │   ├── core/entities/       # Serviço, verificação, incidente e resultado HTTP
│   │   ├── core/enums/          # Estados do incidente
│   │   ├── core/gateway/        # Contratos para persistência e verificação HTTP
│   │   └── VigiaApplication.java
│   └── resources/
│       ├── application.yaml
│       └── db/migration/        # Migrações Flyway
└── test/                        # Testes de domínio e inicialização
```

## Modelo atual

- **Serviço:** nome, URL e intervalo de verificação; o intervalo mínimo aceito é de 10 segundos.
- **Verificação:** resultado de uma tentativa, com horário, sucesso e tempo de resposta.
- **Incidente:** associado a um serviço e com estados `ABERTO`, `ESCALADO`, `RECONHECIDO` e `RESOLVIDO`.
- **Banco:** a migração inicial cria as tabelas `servico`, `verificacao` e `resultado`.

## Testes

Execute a suíte com:

```powershell
.\mvnw.cmd test
```

Os testes de integração usam Testcontainers e precisam do Docker em execução.
