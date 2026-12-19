package com.paylite;

import org.springframework.boot.SpringApplication;

public class TestPayliteApplication {

	public static void main(String[] args) {
		SpringApplication.from(PayliteApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
