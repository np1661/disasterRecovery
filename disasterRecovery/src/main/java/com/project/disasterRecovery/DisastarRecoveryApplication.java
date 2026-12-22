package com.project.disasterRecovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DisastarRecoveryApplication {

	public static void main(String[] args) {
		SpringApplication.run(DisastarRecoveryApplication.class, args);
	}

}
