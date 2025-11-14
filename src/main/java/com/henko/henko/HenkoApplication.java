package com.henko.henko;

import lombok.extern.log4j.Log4j2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Log4j2
@EnableJpaAuditing
@SpringBootApplication
public class HenkoApplication {

	public static void main(String[] args) {
		SpringApplication.run(HenkoApplication.class, args);
        log.info("========================");
        log.info("== SERVER FUNCIONANDO ==");
        log.info("========================");
	}

}
