# 1. Adotar arquitetura de monólito modular

Date: 2026-12-09

## Status

Accepted

## Contexto

O Nexus Commerce é um sistema de comércio eletrônico em desenvolvimento incremental.

Precisamos estabelecer uma arquitetura que permita evoluir funcionalidades, preservar a separação dos domínios de negócio e controlar a complexidade operacional e os custos de infraestrutura.

## Alternativas consideradas

### Monólito tradicional

- Menor complexidade inicial.
    
- Risco de acoplamento excessivo entre funcionalidades caso não existam fronteiras bem definidas.
    

### Monólito modular

- Uma única aplicação implantável.
    
- Separação lógica entre módulos de negócio.
    
- Menor complexidade operacional que microsserviços.
    
- Possibilidade de extração futura de módulos.
    

### Microsserviços

- Implantação e escalabilidade independentes.
    
- Maior complexidade de comunicação, observabilidade, consistência de dados e operação.
    

## Decisão

Adotar inicialmente um monólito modular utilizando Java 25, Spring Boot e PostgreSQL.

Organizar os módulos de negócio com fronteiras explícitas e aplicar arquitetura hexagonal para proteger o núcleo das dependências de infraestrutura.

## Consequências

### Positivas

- Simplificação da implantação.
    
- Menor custo operacional inicial.
    
- Maior facilidade de desenvolvimento e testes integrados.
    
- Evolução incremental da arquitetura.
    

### Negativas

- Implantação conjunta dos módulos.
    
- Escalabilidade inicialmente compartilhada.
    
- Necessidade de disciplina para preservar as fronteiras arquiteturais.
    

## Critérios para revisão

Reavaliar a decisão quando existirem evidências de:

- Necessidade de escalabilidade independente.
    
- Necessidade de isolamento de falhas.
    
- Conflitos recorrentes nos ciclos de implantação.
    
- Gargalos operacionais ou organizacionais.
    

A adoção de microsserviços deverá ser motivada por necessidades concretas, e não apenas por tendências tecnológicas.