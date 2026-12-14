# Validação de regressão — 14/12/2026

## Back-end

| Classe | Testes aprovados |
|---|---:|
| CatalogoServiceTest | 2 |
| PrecoTest | 8 |
| ProdutoTest | 10 |
| SkuTest | 3 |
| NexuscommerceApplicationTests | 2 |
| **Total** | **25** |

Resultado do Maven: `BUILD SUCCESS`. Falhas: 0; erros: 0; ignorados: 0.

- Java 21.0.13.1 e Spring Boot 4.2.0.
- Testcontainers 2.0.5, PostgreSQL 16.16 e imagem MongoDB 8.0.
- Migração Flyway V1 aplicada com sucesso em banco de teste.

## Front-end

| Comando | Resultado |
|---|---|
| `npm.cmd --prefix frontend run build` | Compilação TypeScript e build Vite 8.4.2 concluídos |
| `npm.cmd --prefix frontend run lint` | ESLint concluído sem apontamentos exibidos |

## Comando de teste do back-end

```powershell
.\mvnw.cmd test
```

Os resultados registram a execução de regressão em ambiente local. A [validação funcional do catálogo de 08/12/2026](catalogo-validacao-manual.md) permanece como evidência dos sete cenários manuais e da recuperação da conexão com PostgreSQL.
