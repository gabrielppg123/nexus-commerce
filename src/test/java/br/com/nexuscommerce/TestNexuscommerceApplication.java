package br.com.nexuscommerce;

import org.springframework.boot.SpringApplication;

public class TestNexuscommerceApplication {

	public static void main(String[] args) {
		SpringApplication.from(NexuscommerceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
