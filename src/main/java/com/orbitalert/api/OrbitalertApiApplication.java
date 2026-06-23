package com.orbitalert.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class OrbitalertApiApplication {

	public static void main(String[] args) {

		System.out.println("DB_URL = " + System.getenv("DB_URL"));
		System.out.println("DB_USERNAME = " + System.getenv("DB_USERNAME"));

		SpringApplication.run(OrbitalertApiApplication.class, args);
	}
}