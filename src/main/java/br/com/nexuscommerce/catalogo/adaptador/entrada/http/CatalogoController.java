package br.com.nexuscommerce.catalogo.adaptador.entrada.http;

import br.com.nexuscommerce.catalogo.api.Catalogo;
import br.com.nexuscommerce.catalogo.aplicacao.SkuDuplicado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/produtos")
public class CatalogoController {

    private final Catalogo catalogo;

    public CatalogoController(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    public record CadastroRequest(
            @NotBlank String sku,
            @NotBlank String nome,
            @NotNull BigDecimal preco) {
    }

    @PostMapping
    public ResponseEntity<Catalogo.ProdutoView> cadastrar(
            @Valid @RequestBody CadastroRequest req) {

        var p = catalogo.cadastrar(new Catalogo.NovoProduto(
                req.sku(), req.nome(), req.preco()));

        return ResponseEntity.created(
                URI.create("/api/produtos/" + p.id())).body(p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Catalogo.ProdutoView> consultar(
            @PathVariable UUID id) {

        return ResponseEntity.of(catalogo.consultar(id));
    }

    @ExceptionHandler(SkuDuplicado.class)
    ResponseEntity<Map<String, String>> conflito() {
        return ResponseEntity.status(409)
                .body(Map.of("erro", "SKU já cadastrado"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> dadosInvalidos() {
        return ResponseEntity.badRequest()
                .body(Map.of("erro", "Dados de produto inválidos"));
    }
}