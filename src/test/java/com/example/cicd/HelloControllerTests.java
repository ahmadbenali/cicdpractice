package com.example.cicd;

import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HelloControllerTests {

	@Test
	void returnsMessageAndVersion() {
		assertEquals(Map.of("message", "Hello, broken!", "version", "1.2.3"),
		 new HelloController("1.2.3").hello());
	}

}
