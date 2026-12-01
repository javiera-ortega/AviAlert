package com.avialert.alertas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio 2: gestiona las alertas de temperatura y su atencion por parte del personal. */
@SpringBootApplication
public class MsAlertasApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsAlertasApplication.class, args);
	}

}
