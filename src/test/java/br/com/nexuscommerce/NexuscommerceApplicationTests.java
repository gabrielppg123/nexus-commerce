package br.com.nexuscommerce;

import br.com.nexuscommerce.avaliacoes.Avaliacao;
import br.com.nexuscommerce.avaliacoes.AvaliacaoRepository;
import br.com.nexuscommerce.catalogo.api.Catalogo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
		"NEXUS_DB_PASSWORD=teste",
		"NEXUS_MONGO_PASSWORD=teste",
		"management.tracing.sampling.probability=0.0"
})
class NexuscommerceApplicationTests {

	@Autowired
	private Catalogo catalogo;

	@Autowired
	private AvaliacaoRepository avaliacaoRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void devePersistirProdutoEAvaliacaoEmBancosDistintos() {

		var produto = catalogo.cadastrar(
				new Catalogo.NovoProduto(
						"TESTE-" + UUID.randomUUID()
								.toString().substring(0, 8),
						"Produto de teste",
						new BigDecimal("150.00")
				)
		);

		var produtoRecuperado = catalogo.consultar(produto.id());

		assertTrue(produtoRecuperado.isPresent());
		assertEquals("Produto de teste",
				produtoRecuperado.get().nome());

		var avaliacao = new Avaliacao(
				null,
				produto.id().toString(),
				5,
				"Excelente produto!"
		);

		var avaliacaoSalva = avaliacaoRepository.save(avaliacao);

		assertNotNull(avaliacaoSalva.id());

		var avaliacoes = avaliacaoRepository.findByProdutoId(
				produto.id().toString());

		assertEquals(1, avaliacoes.size());
		assertEquals(5, avaliacoes.getFirst().nota());
		assertEquals("Excelente produto!",
				avaliacoes.getFirst().comentario());
	}
}
