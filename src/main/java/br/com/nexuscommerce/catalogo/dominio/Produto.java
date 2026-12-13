package br.com.nexuscommerce.catalogo.dominio;

import java.util.Objects;
import java.util.UUID;

public final class Produto {

    private final UUID id;
    private final Sku sku;
    private final String nome;
    private final Preco preco;

    public Produto(UUID id, Sku sku, String nome, Preco preco) {
        this.id = Objects.requireNonNull(id);
        this.sku = Objects.requireNonNull(sku);
        this.nome = Objects.requireNonNull(nome).strip();

        if (this.nome.isEmpty() || this.nome.length() > 120) {
            throw new IllegalArgumentException("Nome inválido");
        }

        this.preco = Objects.requireNonNull(preco);
    }

    public UUID id() { return id; }

    public Sku sku() { return sku; }

    public String nome() { return nome; }

    public Preco preco() { return preco; }
}