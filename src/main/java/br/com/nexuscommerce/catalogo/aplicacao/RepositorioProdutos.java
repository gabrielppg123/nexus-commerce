package br.com.nexuscommerce.catalogo.aplicacao;

import br.com.nexuscommerce.catalogo.dominio.Produto;
import java.util.Optional;
import java.util.UUID;

public interface RepositorioProdutos {

    // Deve falhar com SkuDuplicado se o SKU já existir.
    void inserir(Produto produto);

    Optional<Produto> buscar(UUID id);
}