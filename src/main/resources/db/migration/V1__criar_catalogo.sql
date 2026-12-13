CREATE SCHEMA IF NOT EXISTS catalogo;

CREATE TABLE catalogo.produto (
                                  id UUID PRIMARY KEY,
                                  sku VARCHAR(32) NOT NULL,
                                  nome VARCHAR(120) NOT NULL,
                                  preco NUMERIC(12,2) NOT NULL,

                                  CONSTRAINT uq_produto_sku UNIQUE (sku),

                                  CONSTRAINT ck_produto_sku CHECK (
                                      sku ~ '^[A-Z0-9][A-Z0-9-]{2,31}$'
),

    CONSTRAINT ck_produto_nome CHECK (btrim(nome) <> ''),

    CONSTRAINT ck_produto_preco CHECK (preco > 0)
);