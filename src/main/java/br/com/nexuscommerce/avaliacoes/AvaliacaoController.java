package br.com.nexuscommerce.avaliacoes;

import br.com.nexuscommerce.catalogo.api.Catalogo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/produtos/{produtoId}/avaliacoes")
public class AvaliacaoController {

    private final AvaliacaoRepository repository;
    private final Catalogo catalogo;

    public AvaliacaoController(
            AvaliacaoRepository repository,
            Catalogo catalogo) {

        this.repository = repository;
        this.catalogo = catalogo;
    }

    public record CadastroRequest(
            @NotNull @Min(1) @Max(5) Integer nota,
            @NotBlank @Size(max = 500) String comentario
    ) {
    }

    @PostMapping
    public ResponseEntity<Avaliacao> cadastrar(
            @PathVariable UUID produtoId,
            @Valid @RequestBody CadastroRequest request) {

        validarProduto(produtoId);

        var avaliacao = new Avaliacao(
                null,
                produtoId.toString(),
                request.nota(),
                request.comentario()
        );

        var resultado = repository.save(avaliacao);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resultado);
    }

    @GetMapping
    public List<Avaliacao> consultar(
            @PathVariable UUID produtoId) {

        validarProduto(produtoId);

        return repository.findByProdutoId(
                produtoId.toString());
    }

    private void validarProduto(UUID produtoId) {
        if (catalogo.consultar(produtoId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Produto não encontrado"
            );
        }
    }
}
