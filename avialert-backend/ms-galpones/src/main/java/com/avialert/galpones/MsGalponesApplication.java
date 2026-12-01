package com.avialert.galpones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio 1: gestiona galpones y sus mediciones de temperatura/humedad. */
@SpringBootApplication
public class MsGalponesApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsGalponesApplication.class, args);
	}

}
