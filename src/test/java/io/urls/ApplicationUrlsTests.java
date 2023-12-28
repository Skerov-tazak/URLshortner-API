package io.urls;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = {DbContextInitializer.class})
public class ApplicationUrlsTests {

	@Test
	public void contextLoads() {
	}

}
