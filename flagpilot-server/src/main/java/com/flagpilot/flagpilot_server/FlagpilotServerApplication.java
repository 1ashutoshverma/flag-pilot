package com.flagpilot.flagpilot_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.session.jdbc.config.annotation.web.http.EnableJdbcHttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@EnableJpaAuditing
public class FlagpilotServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlagpilotServerApplication.class, args);
		System.out.println("Hello World!");
	}

	@GetMapping("/health")
	public ResponseEntity<String> healthCheck(){
		return ResponseEntity.ok("Server is healthy!");
	}

}
