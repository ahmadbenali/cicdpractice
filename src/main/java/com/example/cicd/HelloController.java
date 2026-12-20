package com.example.cicd;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HelloController {

	private final String version;

	// Set by the APP_VERSION environment variable, so you can see which build is deployed.
	HelloController(@Value("${app.version:dev}") String version) {
		this.version = version;
	}

	@GetMapping("/hello")
	Map<String, String> hello() {
		return Map.of("message", "Hello, CI/CD!", "version", version);
	}

}
