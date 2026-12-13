package br.com.nexuscommerce.catalogo.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Preco(BigDecimal valor) {

    private static final BigDecimal MAXIMO = new BigDecimal("9999999999.99");

    public Preco {
        Objects.requireNonNull(valor, "Preço obrigatório");

        try {
            valor = valor.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Preço com fração inválida", e);
        }

        if (valor.signum() <= 0 || valor.compareTo(MAXIMO) > 0) {
            throw new IllegalArgumentException("Preço fora do intervalo");
        }
    }

}
