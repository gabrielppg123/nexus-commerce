package br.com.nexuscommerce.catalogo.dominio;

import java.util.Locale;
import java.util.Objects;

public record Sku(String valor) {

    public Sku {
        Objects.requireNonNull(valor, "SKU obrigatório");

        valor = valor.strip().toUpperCase(Locale.ROOT);

        if (!valor.matches("[A-Z0-9][A-Z0-9-]{2,31}")) {
            throw new IllegalArgumentException("SKU inválido");
        }
    }
}