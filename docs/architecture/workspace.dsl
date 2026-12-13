workspace "Nexus Commerce" "Arquitetura atual do sistema" {

    !adrs adr

    model {
        consumidor = person "Consumidor da API" "Utiliza as funcionalidades disponíveis."

        nexus = softwareSystem "Nexus Commerce" "Sistema de comércio eletrônico." {

            backend = container "Backend" "Monólito modular com arquitetura hexagonal no Catálogo." "Java 25 / Spring Boot" {

                controller = component "Adaptador HTTP" "CatalogoController: recebe requisições REST." "Spring MVC"

                servico = component "Serviço de Aplicação" "CatalogoService: implementa Catalogo e depende da porta RepositorioProdutos." "Java"

                dominio = component "Domínio" "Produto, Sku e Preco: regras e invariantes de negócio." "Java"

                repositorio = component "Adaptador JDBC" "RepositorioProdutosJdbc: implementa a porta RepositorioProdutos." "Spring JDBC"
            }

            banco = container "Banco de Dados" "Armazena os dados do sistema." "PostgreSQL 16" {
                tags "Database"
            }
        }

        consumidor -> backend "Cadastra e consulta produtos" "HTTP / JSON"
        backend -> banco "Persiste e consulta dados" "JDBC / SQL"

        consumidor -> controller "Envia requisições" "HTTP / JSON"
        controller -> servico "Invoca pela porta Catalogo"
        servico -> dominio "Aplica regras de negócio"
        servico -> repositorio "Utiliza pela porta RepositorioProdutos"
        repositorio -> dominio "Reconstrói entidades"
        repositorio -> banco "Persiste e consulta produtos" "JDBC / SQL"
    }

    views {
        systemContext nexus "C1-Contexto" {
            include *
            autoLayout lr
        }

        container nexus "C2-Containeres" {
            include *
            autoLayout lr
        }

        component backend "C3-Catalogo" {
            include *
            autoLayout tb
        }

        styles {
            element "Person" {
                shape Person
                background #08427b
                color #ffffff
            }

            element "Software System" {
                background #1168bd
                color #ffffff
            }

            element "Container" {
                background #438dd5
                color #ffffff
            }

            element "Component" {
                background #85bbf0
                color #000000
            }

            element "Database" {
                shape Cylinder
                background #438dd5
                color #ffffff
            }
        }
    }
}