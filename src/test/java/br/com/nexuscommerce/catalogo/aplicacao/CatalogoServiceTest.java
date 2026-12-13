package br.com.nexuscommerce.catalogo.aplicacao;

import br.com.nexuscommerce.catalogo.api.Catalogo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class   CatalogoServiceTest {

    private CatalogoService catalogoService;

    @BeforeEach
    void setUp() {
        catalogoService = new CatalogoService(
                new RepositorioEmMemoria());
    }


    @Test
    void deveCadastrarProdutoValido() {

        String sku = "TV-001";
        String nome = "Televisão Samsung";
        BigDecimal preco = new BigDecimal("2500");

        Catalogo.NovoProduto novoProduto = new Catalogo.NovoProduto(sku, nome, preco);

        Catalogo.ProdutoView cadastrado = catalogoService.cadastrar(novoProduto);

        assertNotNull(cadastrado.id());
        assertEquals(sku, cadastrado.sku());
        assertEquals(nome, cadastrado.nome());
        assertEquals(new BigDecimal("2500.00"), cadastrado.preco());
    }

    @Test
    void deveConsultarProdutoCadastrado() {
        // 1. Criar um Catalogo.NovoProduto válido.
        // 2. Cadastrar o produto utilizando catalogoService.cadastrar().
        // 3. Consultar o produto utilizando o ID retornado pelo cadastro.
        // 4. Verificar se o Optional retornado contém um produto.
        // 5. Verificar se os dados consultados correspondem aos dados cadastrados.
    }

}