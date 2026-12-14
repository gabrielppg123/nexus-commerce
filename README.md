# Nexus Commerce

Plataforma modular de comércio eletrônico, com catálogo de produtos, avaliações, persistência relacional e documental, interface React e observabilidade distribuída.

[English version](README.en.md)

## Arquitetura

O sistema adota um monólito modular para manter fronteiras explícitas entre domínios de negócio e reduzir a complexidade operacional. O catálogo utiliza arquitetura hexagonal (ports and adapters), separando domínio, aplicação, entrada HTTP e persistência JDBC. Objetos de valor representam SKU e preço; a unicidade do SKU e a validade do preço fazem parte das regras de negócio.

```mermaid
flowchart LR
    UI[React / TypeScript] --> API[Spring MVC / REST]
    API --> CAT[Catálogo]
    API --> AV[Avaliações]
    CAT --> PG[(PostgreSQL)]
    AV --> MG[(MongoDB)]
    API -. métricas .-> PROM[Prometheus]
    PROM --> GRAF[Grafana]
    API -. traces .-> JAE[Jaeger]
```

As decisões arquiteturais e o modelo C4 estão registrados em [ADR 0001](docs/architecture/adr/0001-monolito-modular.md) e [Structurizr DSL](docs/architecture/workspace.dsl).

## Stack tecnológica

| Camada | Tecnologias |
|---|---|
| Back-end | Java 21 (alvo de compilação), Spring Boot 4.2.0, Spring MVC, Bean Validation, Spring JDBC |
| Front-end | React, TypeScript, Vite, ESLint |
| Dados | PostgreSQL, MongoDB, Flyway |
| Observabilidade | Spring Boot Actuator, Micrometer, Prometheus, Grafana, OpenTelemetry, Jaeger |
| Qualidade | Maven, JUnit, Testcontainers (PostgreSQL e MongoDB), Gitleaks |
| Infraestrutura e arquitetura | Docker Compose, Structurizr, C4 Model, ADR |

## Funcionalidades e decisões técnicas

- Cadastro e consulta de produtos por API REST, com validação de entradas e tratamento de SKU duplicado.
- Modelagem de domínio com objetos de valor e portas de persistência.
- Módulo de avaliações e integração com MongoDB.
- Migração de esquema relacional versionada com Flyway.
- Métricas e rastreamento distribuído para investigação do comportamento da aplicação.
- Configuração de credenciais por variáveis de ambiente e auditoria do histórico Git.

## Evidências de qualidade

A regressão de 14/12/2026 foi concluída com **25 testes Java aprovados**, sem falhas, erros ou testes ignorados. O build do front-end React/TypeScript e a análise ESLint também foram concluídos com sucesso. O Testcontainers 2.0.5 iniciou PostgreSQL 16 e MongoDB 8.0, e o Flyway aplicou a migração V1 do catálogo. A execução utilizou JDK 21.0.13.1.

[Resultados da regressão de 14/12/2026](docs/evidence/regressao-2026-12-14.md).

Na validação do catálogo em 08/12/2026, foram registrados **22 testes automatizados aprovados** e **7 cenários manuais com os resultados esperados**. O ambiente daquela execução utilizava JDK 25; o `pom.xml` atual define Java 21 como alvo de compilação.

| Cenário | HTTP obtido |
|---|---:|
| Cadastro válido | 201 |
| Consulta de produto existente | 200 |
| SKU duplicado | 409 |
| Preço zero | 400 |
| Nome ausente | 400 |
| UUID inexistente | 404 |
| Banco indisponível | 500 |

A unicidade do SKU foi preservada, entradas inválidas não produziram registros e a consulta voltou a funcionar após a recuperação do PostgreSQL, sem reiniciar a aplicação.

[Registro de validação do catálogo](docs/evidence/catalogo-validacao-manual.md).

## Execução local

Pré-requisitos: JDK compatível com Java 21, Docker com Compose, Python 3.15 para os scripts de configuração, Node.js e npm compatíveis com o Vite do projeto.

Na raiz do repositório, gere a configuração local em uma instalação nova:

```powershell
py -3.15 scripts/configurar_nova_instalacao.py
```

O script preserva um `.env` existente e valida as configurações Compose. Em instalações anteriores com containers existentes e sem `.env`, use `scripts/configurar_local.py` para recuperar as credenciais correspondentes. Não versione o `.env`.

Infraestrutura de dados:

```powershell
docker compose up -d
docker compose -p nexuscommerce-mongodb -f compose.mongodb.yaml up -d
```

Para iniciar o back-end fora do Docker, carregue as variáveis `NEXUS_*` do `.env` no ambiente do processo. O Spring Boot não importa automaticamente esse arquivo apenas por ele existir na raiz. Em PowerShell, com o `.env` gerado pelos scripts deste projeto:

```powershell
Get-Content .env | ForEach-Object { if ($_ -match '^(NEXUS_[A-Z0-9_]+)=(.*)$') { [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2].Trim("'"), 'Process') } }
.\mvnw.cmd spring-boot:run
```

Em outro terminal, inicie a interface:

```powershell
npm.cmd --prefix frontend ci
npm.cmd --prefix frontend run dev
```

### Testes e observabilidade

```powershell
.\mvnw.cmd test
npm.cmd --prefix frontend run build
npm.cmd --prefix frontend run lint
```

Os testes com Testcontainers requerem Docker em execução. As configurações de observabilidade estão em `compose.observabilidade.yaml`, `observabilidade/prometheus.yml` e `nexus-commerce-dashboard.json`; os modelos arquiteturais estão em `docs/architecture`.
