package br.com.nexuscommerce.catalogo.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoTest {

    private UUID uuid;
    private Sku sku;
    private String nome;
    private Preco preco;

    @BeforeEach
    void prepararDados() {
        uuid = UUID.randomUUID();
        sku = new Sku("TV-001");
        nome = "Televisão Samsung";
        preco = new Preco(new BigDecimal("2500.00"));
    }

    @Test
    void deveCriarProduto(){
        Produto produto = assertDoesNotThrow(() -> new Produto(uuid, sku, nome, preco));

        assertEquals(uuid, produto.id());
        assertEquals(sku, produto.sku());
        assertEquals(nome, produto.nome());
        assertEquals(preco, produto.preco());

    }

    @Test
    void deveNormalizarNomeProduto(){
        String nomeNaoNormalizado = "  Televisão Samsung  ";
        String nomeNormalizado = "Televisão Samsung";

        Produto produto = new Produto(uuid, sku, nomeNaoNormalizado, preco);

        assertEquals(nomeNormalizado, produto.nome());
    }

    @Test
    void deveRejeitarNomeVazio(){
        String nomeInvalido = "";

        assertThrows(IllegalArgumentException.class, () -> new Produto(uuid, sku, nomeInvalido, preco));
    }

    @Test
    void deveRejeitarNomeComApenasEspacos(){
        String nomeInvalido = "     ";

        assertThrows(IllegalArgumentException.class, () -> new Produto(uuid, sku, nomeInvalido, preco));
    }

    @Test
    void deveRejeitarNomeComMaisDe120Caracteres(){
        String nomeInvalido = "A".repeat(121);

        assertThrows(IllegalArgumentException.class, () -> new Produto(uuid, sku, nomeInvalido, preco));
    }


    @Test
    void deveCriarProdutoComNomeCom120Caracteres(){
        String nomeValido = "A".repeat(120);

        Produto produto = assertDoesNotThrow(() -> new Produto(uuid, sku, nomeValido, preco));

        assertEquals(nomeValido, produto.nome());
    }

    @Test
    void







    deveRejeitarIdNulo(){
        UUID uuidInvalido = null;

        assertThrows(NullPointerException.class,() -> new Produto(uuidInvalido, sku, nome, preco));
    }

    @Test
    void deveRejeitarSkuNulo(){
        Sku skuInvalido = null;

        assertThrows(NullPointerException.class,() -> new Produto(uuid, skuInvalido, nome, preco));
    }

    @Test
    void deveRejeitarPrecoNulo(){
        Preco precoInvalido = null;

        assertThrows(NullPointerException.class,() -> new Produto(uuid, sku, nome, precoInvalido));
    }

    @Test
    void deveRejeitarNomeNulo(){
        String nomeInvalido = null;
        assertThrows(NullPointerException.class,() -> new Produto(uuid, sku, nomeInvalido, preco));
    }
}