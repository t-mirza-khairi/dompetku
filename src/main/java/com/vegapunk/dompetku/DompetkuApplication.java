package com.vegapunk.dompetku;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DompetkuApplication {

	public static void main(String[] args) {
		SpringApplication.run(DompetkuApplication.class, args);
	}

}
