package io.urls;

import io.urls.config.UrlsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(UrlsProperties.class)
public class UrlsApplication {

	public static void main(String[] args) {
		SpringApplication.run(UrlsApplication.class, args);
	}

}
