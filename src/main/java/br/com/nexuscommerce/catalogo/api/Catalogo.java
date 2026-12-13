package br.com.nexuscommerce.catalogo.api;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface Catalogo {

    record NovoProduto(String sku, String nome, BigDecimal preco) {}

    record ProdutoView(UUID id, String sku, String nome, BigDecimal preco) {}

    ProdutoView cadastrar(NovoProduto comando);

    Optional<ProdutoView> consultar(UUID id);
}