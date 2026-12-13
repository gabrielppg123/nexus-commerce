package br.com.nexuscommerce.catalogo.aplicacao;

import br.com.nexuscommerce.catalogo.api.Catalogo;
import br.com.nexuscommerce.catalogo.dominio.*;

import java.util.Optional;
import java.util.UUID;

public final class CatalogoService implements Catalogo {

    private final RepositorioProdutos repositorio;

    public CatalogoService(RepositorioProdutos repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public ProdutoView cadastrar(NovoProduto comando) {
        var produto = new Produto(
                UUID.randomUUID(),
                new Sku(comando.sku()),
                comando.nome(),
                new Preco(comando.preco())
        );

        repositorio.inserir(produto);

        return view(produto);
    }

    @Override
    public Optional<ProdutoView> consultar(UUID id) {
        return repositorio.buscar(id).map(CatalogoService::view);
    }

    private static ProdutoView view(Produto p) {
        return new ProdutoView(
                p.id(),
                p.sku().valor(),
                p.nome(),
                p.preco().valor()
        );
    }
}