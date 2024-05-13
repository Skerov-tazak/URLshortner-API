package io.urls.greeting;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import io.urls.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicLong;

@Tag(name = "Greeting", description = "Handle greetings")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class GreetingController {

	private static final String template = "Hello, %s!";
	private final AtomicLong counter = new AtomicLong();

	@GetMapping("/greeting")
	@Operation(summary = "Greeting parametrized")
	public Greeting greeting(
			@RequestParam(value = "name", defaultValue = "World") String name
	) {
		return new Greeting(counter.incrementAndGet(), String.format(template, name));
	}

	@GetMapping("/greeting_user")
	@Operation(summary = "Greeting user")
	public Greeting greeting_user() {
		return new Greeting(counter.incrementAndGet(), String.format(template, JwtUtils.currentEmail()));
	}

	@GetMapping("/")
	@Operation(summary = "Greeting default")
	public Greeting greeting() {
		return new Greeting(counter.incrementAndGet(), String.format(template, "World"));
	}

}
