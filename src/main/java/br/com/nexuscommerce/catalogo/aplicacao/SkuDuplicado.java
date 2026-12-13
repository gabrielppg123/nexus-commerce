package br.com.nexuscommerce.catalogo.aplicacao;

public final class SkuDuplicado extends RuntimeException {

    public SkuDuplicado(String sku) {
        super("SKU já cadastrado: " + sku);
    }
}