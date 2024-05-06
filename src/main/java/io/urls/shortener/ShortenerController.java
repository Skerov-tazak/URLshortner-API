package io.urls.shortener;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.Random;

import io.urls.exception.InvalidRequestParamException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import io.urls.exception.ResourceNotFoundException;
import io.urls.exception.ResourceAlreadyReservedException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;

@Tag(name = "Poc", description = "Proof of concept for handling URL related requests")
@RequestMapping("/poc")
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

	private static boolean isValidUrl(String url) {
		try {
			URL tmp = new URL(url);
			tmp.toURI();
			// method accepts only http and https urls
			if (!(tmp.getProtocol().equalsIgnoreCase("http") ||
					tmp.getProtocol().equalsIgnoreCase("https"))) {
				return false;
			}
		} catch (MalformedURLException | URISyntaxException e) {
			return false;
		}
		return true;
	}

	// only urls starting with protocol http or https will be accepted
	@PostMapping("/link")
	@Operation(summary = "Submit a URL to the database, and get a short string")
	public String submitUrl(
        @RequestParam(value = "url") String url
    ) {
		synchronized (this) {
			if (!isValidUrl(url)) {
				throw new InvalidRequestParamException("Provided URL is not valid");
			}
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
	// as a new shortened link or throws an appropriate exception otherwise.
	@PutMapping("/link")
	@Operation(summary = "Submit a new short string to the db and set it as a new shortened link if possible")
	public boolean changeUrl(
        @RequestParam(value = "shortened") String shortened,
		@RequestParam(value = "wanted") String wanted
    ) {
		synchronized (this) {
			// Shortened link cannot be changed to itself.
			if (shortened.equals(wanted)) {
				throw new InvalidRequestParamException("Cannot change for the same link");
			}

			// First, we need to ensure that shortened link exists in the db.
			if (!dbMockup.containsKey(shortened)) {
				throw new ResourceNotFoundException("Shortened link not found");
			}

			// wanted was already used before for a DIFFERENT url.
			if (dbMockup.containsKey(wanted)) {
				throw new ResourceAlreadyReservedException("Chosen URL is already reserved");
			}

			// wanted is a new key that doesn't exist in the db.
			String url = dbMockup.remove(shortened);
			dbMockup.put(wanted, url);

			return true;
		}
	}

	@DeleteMapping("/link")
	@Operation(summary = "Delete a link from the database by providing its corresponding short link")
	public ResponseEntity<String> deleteLink(
        @RequestParam(value = "shortLink") String link
    ) {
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
	public String getUrl(
        @RequestParam(value = "url") String url
    ) {
		synchronized (this) {
			String redirectUrl = dbMockup.get(url);
			if (redirectUrl == null) {
				throw new ResourceNotFoundException("Link not found");
			}
			return redirectUrl;
		}
	}

	// Adds new short link with assigned original url to database if it's possible.
	// 'url' is an original url, 'shortened' is the short url, 'overwrite' is a flag that allows short url overwriting.
	// Default 'overwrite' flag's value is false.
	@PostMapping("/short_link")
	@Operation(summary = "Submit an original URL and shortened URL to the database with overwrite flag.")
	public String submitOwnUrl(
        @RequestParam(value = "url") String url,
        @RequestParam(value = "shortened") String shortened,
        @RequestParam(defaultValue = "false") boolean overwrite
    ) {
		synchronized (this) {
			if (dbMockup.containsKey(shortened)){  // 'shortened' exists in database.
				if (dbMockup.get(shortened).equals(url)){  // 'url' is equal to previous link under 'shortened'
                    throw new ResourceAlreadyReservedException("Proper url is already assigned to given short link");
				}
				else if (!overwrite){  // 'url' isn't equal to previous link and overwrite is disabled.
                    throw new ResourceAlreadyReservedException("Short link is already assigned to another url. If you want to change it, please enable overwrite");
				}
				dbMockup.remove(shortened);  // 'url' isn't equal to previous link but overwrite is enabled.
			}
			dbMockup.put(shortened, url);  // Creates new database entry.
			return "Entry added";
		}
	}

}
