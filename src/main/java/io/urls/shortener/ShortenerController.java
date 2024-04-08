package io.urls.shortener;

import java.util.HashMap;
import java.util.Random;
import io.urls.exception.ResourceAlreadyReservedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import io.urls.exception.ResourceNotFoundException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

	@PostMapping("/link")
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

	// This function returns true, if we were able to set 'wanted'
	// as a new shortened link and false otherwise.
	@PutMapping("/link")
	@Operation(summary = "Submit a new short string to the db and set it as a new shortened link if possible")
	public boolean changeUrl(@RequestParam(value = "shortened") String shortened,
							 @RequestParam(value = "wanted") String wanted) {
		synchronized (this) {
			// If user passes the same abbreviation as the previously generated url,
			// we treat it as it was a valid proposition.
			if (shortened.equals(wanted)) {
				return true;
			} // wanted is a new key that doesn't exist in the db.
			else if (!dbMockup.containsKey(wanted)) {
				String url = dbMockup.remove(shortened);
				dbMockup.put(wanted, url);
				return true;
			} // wanted was already used before for a DIFFERENT url.
			else {
				throw new ResourceAlreadyReservedException("Chosen URL is already reserved");
			}
		}
	}

	@DeleteMapping("/link")
	@Operation(summary = "Delete a link from the database by providing its corresponding short link")
	public ResponseEntity<String> deleteLink(@RequestParam(value = "shortLink") String link) {
		synchronized (this) {
			if (dbMockup.containsKey(link)) {
				dbMockup.remove(link);
				return new ResponseEntity<>("Link deleted", HttpStatus.OK);
			}
			else {
				throw new ResourceNotFoundException("Link not found");
			}
        }
    }

	@GetMapping("/link")
	@Operation(summary = "Get a url to which user should be redirected, based on a short url.")
	public String getUrl(@RequestParam(value = "url") String url) {
		synchronized (this) {
			String redirectUrl = dbMockup.get(url);
			if (redirectUrl == null) {
				throw new ResourceNotFoundException("Link not found");
			}
			return redirectUrl;
		}
	}
    
}
