package com.henko.henko;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HenkoApplication {

	public static void main(String[] args) {
		SpringApplication.run(HenkoApplication.class, args);
		System.out.println("------------------");
		System.out.println("Server Funcionando");
		System.out.println("------------------");
	}

}
