package br.com.nexuscommerce.catalogo.configuracao;

import br.com.nexuscommerce.catalogo.api.Catalogo;
import br.com.nexuscommerce.catalogo.aplicacao.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogoConfig {

    @Bean
    Catalogo catalogo(RepositorioProdutos repositorio) {
        return new CatalogoService(repositorio);
    }
}