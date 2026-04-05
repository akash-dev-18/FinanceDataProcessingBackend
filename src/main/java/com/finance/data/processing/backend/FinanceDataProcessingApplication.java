package com.finance.data.processing.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class FinanceDataProcessingApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinanceDataProcessingApplication.class, args);
	}

}
