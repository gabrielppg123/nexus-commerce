package br.com.nexuscommerce.catalogo.adaptador.saida.jdbc;

import br.com.nexuscommerce.catalogo.aplicacao.*;
import br.com.nexuscommerce.catalogo.dominio.*;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class RepositorioProdutosJdbc implements RepositorioProdutos {

    private final JdbcClient jdbc;

    public RepositorioProdutosJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void inserir(Produto p) {
        int linhas = jdbc.sql("""
                INSERT INTO catalogo.produto (id, sku, nome, preco)
                VALUES (:id, :sku, :nome, :preco)
                ON CONFLICT (sku) DO NOTHING
                """)
                .param("id", p.id())
                .param("sku", p.sku().valor())
                .param("nome", p.nome())
                .param("preco", p.preco().valor())
                .update();

        if (linhas == 0) {
            throw new SkuDuplicado(p.sku().valor());
        }
    }

    @Override
    public Optional<Produto> buscar(UUID id) {
        return jdbc.sql("""
                SELECT id, sku, nome, preco
                FROM catalogo.produto WHERE id = :id
                """)
                .param("id", id)
                .query((rs, row) -> new Produto(
                        rs.getObject("id", UUID.class),
                        new Sku(rs.getString("sku")),
                        rs.getString("nome"),
                        new Preco(rs.getBigDecimal("preco"))))
                .optional();
    }
}