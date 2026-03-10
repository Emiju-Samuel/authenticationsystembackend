package com.emijusamuel.authenticate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import io.github.cdimascio.dotenv.Dotenv;


@SpringBootApplication

@EnableAsync
public class AuthenticateApplication {

	public static void main(String[] args) {

		// Load .env file before Spring starts
		Dotenv dotenv = Dotenv.configure()
				.directory("./authenticate")
				.filename(".env")
				.ignoreIfMissing()
				.load();
		
		// Set environment variables as system properties
		dotenv.entries().forEach(entry -> 
			System.setProperty(entry.getKey(), entry.getValue())
		);

		SpringApplication.run(AuthenticateApplication.class, args);
	}

}