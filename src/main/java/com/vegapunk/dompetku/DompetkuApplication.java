package com.vegapunk.dompetku;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
public class DompetkuApplication {

	public static void main(String[] args) {
		SpringApplication.run(DompetkuApplication.class, args);
	}

}
