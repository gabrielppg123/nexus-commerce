package br.com.nexuscommerce.catalogo.aplicacao;

import br.com.nexuscommerce.catalogo.dominio.Produto;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class RepositorioEmMemoria implements RepositorioProdutos {

    private final Map<UUID, Produto> produtos = new HashMap<>();

    @Override
    public void inserir(Produto produto) {
        boolean duplicado = produtos.values().stream()
                .anyMatch(p -> p.sku().equals(produto.sku()));

        if (duplicado) {
            throw new SkuDuplicado(produto.sku().valor());
        }

        produtos.put(produto.id(), produto);
    }

    @Override
    public Optional<Produto> buscar(UUID id) {
        return Optional.ofNullable(produtos.get(id));
    }
}