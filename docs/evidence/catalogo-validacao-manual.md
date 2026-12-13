# Evidências de validação — Catálogo

**Data:** 08/12/2026  
**Projeto:** Nexus Commerce  
**Escopo:** Cadastro e consulta de produtos  
**Ambiente:** Local

## Ambiente tecnológico

- Java 25.0.5.1 LTS
- Spring Boot 4.2.0
- Maven 3.10.2
- PostgreSQL 16.16
- Docker Compose
- Flyway
- Spring JdbcClient

## Testes automatizados

Comando: `.\mvnw.cmd test`

- Executados: 22
- Falhas: 0
- Erros: 0
- Ignorados: 0

## Testes manuais

| Cenário | Esperado | Obtido |
|---|---|---|
| Cadastro válido | 201 | 201 |
| Consulta existente | 200 | 200 |
| SKU duplicado | 409 | 409 |
| Preço zero | 400 | 400 |
| Nome ausente | 400 | 400 |
| UUID inexistente | 404 | 404 |
| Banco indisponível | 5xx | 500 |

## Evidência de cadastro

Produto: Monitor  
SKU: ABC-04  
Preço: 899.90  
UUID: fd18e2e8-0dc2-4e8f-811c-109073f48876

Status HTTP: 201

Location: `/api/produtos/fd18e2e8-0dc2-4e8f-811c-109073f48876`

A consulta posterior retornou HTTP 200 e os mesmos dados.

## Integridade dos dados

- A tentativa de cadastro duplicado não gerou registros adicionais.
- As tentativas de cadastro com preço zero e nome ausente não geraram registros.
- A unicidade do SKU foi preservada.

## Recuperação de infraestrutura

O container PostgreSQL foi interrompido utilizando `docker stop nexus-local-postgres-1`.

Durante a indisponibilidade, a consulta retornou HTTP 500.

Após executar `docker start nexus-local-postgres-1`, a consulta voltou a funcionar sem reiniciar a aplicação Spring Boot.

## Limitações da validação

Os corpos das respostas de erro e o log técnico da indisponibilidade não foram registrados nesta execução.

Os cenários foram executados manualmente e não substituem testes automatizados de integração, concorrência ou carga.

## Conclusão

Todos os cenários funcionais manuais executados apresentaram os resultados esperados. A comunicação entre os componentes da arquitetura hexagonal e a persistência dos produtos foram validadas.