package br.com.nexuscommerce.avaliacoes;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AvaliacaoRepository
        extends MongoRepository<Avaliacao, String> {

    List<Avaliacao> findByProdutoId(String produtoId);
}
