package br.com.nexuscommerce.avaliacoes;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "avaliacoes")
public record Avaliacao(
        @Id String id,
        String produtoId,
        Integer nota,
        String comentario
) {
}
