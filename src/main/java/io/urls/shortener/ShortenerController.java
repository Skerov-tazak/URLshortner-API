package io.urls.shortener;

import java.util.HashMap;
import java.util.Random;

import io.urls.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;

@Tag(name = "URL Shortener", description = "Handle URL related requests")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class ShortenerController {

	private HashMap<String, String> dbMockup = new HashMap<>();
	private static final String shortUrlChars =
			"ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
			"abcdefghijklmnopqrstuvwxyz" +
			"0123456789";

	private static final int SHORTENED_LENGTH = 5;

	private static String generateRandomString(Random random, int len) {
		StringBuilder builder = new StringBuilder();

		for (int i = 0; i < len; i++) {
			int r = random.nextInt(shortUrlChars.length());
			builder.append(shortUrlChars.charAt(r));
		}

		return builder.toString();
	}

	@PostMapping("/submit-url")
	@Operation(summary = "Submit a URL to the database, and get a short string")
	public String submitUrl(@RequestParam(value = "url") String url) {
		synchronized (this) {
			Random r = new Random(url.hashCode() + System.nanoTime());
			String result;
			do {
				result = generateRandomString(r, SHORTENED_LENGTH);
			} while (dbMockup.containsKey(result));
			dbMockup.put(result, url);
			return result;
		}
	}

	@GetMapping("/link")
	@Operation(summary = "Get a url to which user should be redirected, based on a short url.")
	public String getUrl(@RequestParam(value = "url") String url) {
		synchronized (this) {
			String redirectUrl = dbMockup.get(url);
			if (redirectUrl == null) {
				throw new ResourceNotFoundException("Short url was not found in the database");
			}
			return redirectUrl;
		}
	}
}
