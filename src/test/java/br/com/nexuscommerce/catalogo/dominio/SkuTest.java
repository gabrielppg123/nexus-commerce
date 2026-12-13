package br.com.nexuscommerce.catalogo.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkuTest {

    @Test
    void deveNormalizarSku() {

        Sku sku = new Sku(" tv-001 ");

        assertEquals("TV-001", sku.valor());
    }

    @Test
    void deveRejeitarSkuInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Sku("TV@001")
        );
    }

    @Test
    void deveConsiderarSkusEquivalentes() {

        Sku a = new Sku("tv-001");
        Sku b = new Sku("TV-001");

        assertEquals(a, b);
    }
}