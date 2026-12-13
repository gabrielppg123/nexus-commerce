package br.com.nexuscommerce.catalogo.dominio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PrecoTest {
    @Test
    void deveNormalizarPreco() {
        assertEquals(new BigDecimal("12.50"), new Preco(new BigDecimal("12.5")).valor());
    }

    @Test
    void deveRejeitarPrecoComFracaoDeCentavo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Preco(new BigDecimal("12.501")));
    }

    @Test
    void deveRejeitarPrecoZero() {
        assertThrows(IllegalArgumentException.class,
                () -> new Preco(new BigDecimal("0")));
    }

    @Test
    void deveRejeitarPrecoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Preco(new BigDecimal("-10")));
    }

    @Test
    void deveRejeitarPrecoAcimaDoLimite() {
        assertThrows(IllegalArgumentException.class,
                () -> new Preco(new BigDecimal("10000000000.00")));
    }

    @Test
    void deveAceitarPrecoMaximoPermitido() {
        BigDecimal valorLimite = new BigDecimal("9999999999.99");
        Preco preco = assertDoesNotThrow(() -> new Preco(valorLimite));
        assertEquals(valorLimite, preco.valor());
    }

    @Test
    void deveRejeitarPrecoNulo() {
        assertThrows(NullPointerException.class,
                () -> new Preco(null));
    }

    @Test
    void deveSerIgualParaPrecosIguais() {
        assertEquals(new Preco(new BigDecimal("12.0")),new Preco(new BigDecimal("12.00")));
    }

}