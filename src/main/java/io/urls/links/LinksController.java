package io.urls.links;

import java.util.List;
import java.util.Map;
<<<<<<< HEAD
<<<<<<< HEAD
=======
import java.util.stream.Stream;
>>>>>>> e97a7b8 (New database, better clicks)
=======
import java.util.stream.Collectors;
<<<<<<< HEAD
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)
=======
import java.util.stream.Stream;
>>>>>>> 293e05d (FULLY FUNCTIONAL USERNAMESPACES AND NAME CHANGES)

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.links.user.summary.UserLinksSummary;
import io.urls.model.enums.LinkType;
import lombok.RequiredArgsConstructor;

import org.flywaydb.core.internal.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.urls.config.OpenApiConfig;
import io.urls.exception.ResourceNotFoundException;
import io.urls.utils.JwtUtils;
import io.urls.clicks.Clicks;

/**
 * REST Controller for handling link-related operations.
 */
@Tag(name = "Links", description = "Handle links")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class LinksController {

	private final LinksService linksService;

	/**
	 * Retrieves all links stored in the system.
	 *
	 * @return List of all links.
	 */
	@GetMapping("/links")
	@Operation(summary = "Get all links")
	public List<Links> getAllLinks() {
		try (Stream<Links> s = linksService.streamAllLinks()) {
			return s.toList();
		}
	}

	/**
	 * Retrieves all links belonging to the currently authenticated user.
	 *
	 * @return List of current user's links.
	 */
	@GetMapping("/current_user_links")
	@Operation(summary = "Get all links of the current user")
	public List<Links> getCurrentUserLinks() {
		String email = JwtUtils.currentEmail();
		return getUsersLinks(email);
	}

	/**
	 * Retrieves all links of the current user along with their click statistics.
	 *
	 * @return List of links with stats.
	 */
	@GetMapping("/current_user_links/stats")
	@Operation(summary = "Get all links of the current user with click statistics")
	public List<Links> getCurrentUserLinksWithStats() {
		String email = JwtUtils.currentEmail();
		// Call our new service method
		try (Stream<Links> s = linksService.streamUsersLinksWithStats(email)) {
			return s.toList();
		}
	}

	/**
	 * Retrieves a summary of links for the current user.
	 *
	 * @return UserLinksSummary object.
	 */
	@GetMapping("/current_user_links_summary")
	@Operation(summary = "Get summary of all current user's links")
	public UserLinksSummary getCurrentUserLinksSummary() {
		return linksService.getCurrentUsersLinksSummary()
				.orElseThrow(() -> new ResourceNotFoundException("User is not registered."));
	}

	/**
	 * Filters the user's own links based on provided search criteria.
	 *
	 * @param url Long URL filter (optional).
	 * @param shortened Short URL filter (optional).
	 * @return List of filtered links.
	 */
	@GetMapping("/link/filter")
	@Operation(summary = "Get user's own links with filter")
	public List<Links> getFilteredUserLinks(
			@RequestParam(value = "url", required = false) String url,
			@RequestParam(value = "shortened", required = false) String shortened) {
		try (Stream<Links> s = linksService.streamFilteredUserLinks(url, shortened)) {
			return s.toList();
		}
	}

	/**
	 * Submits a long URL to be shortened. Returns existing random short URL if it exists for the user.
	 *
	 * @param url The original long URL.
	 * @return The generated short identifier.
	 */
	@PostMapping("/link")
	@Operation(summary = "Submit a URL to the database, and get a short string")
	public String submitUrl(
			@RequestParam(value = "url") String url) {
		synchronized (this) {
			return linksService.getUserShortUrlFromLong(url)
					.orElseGet(() -> linksService.shortenLongLinkAndInsert(url));
		}
	}

	/**
	 * Resolves a short URL to a long URL, searching only within the current user's links.
	 *
	 * @param url The short identifier.
	 * @return The long URL string.
	 */
	@GetMapping("/link")
	@Operation(summary = "Get long url from short url, searching only the user's mappings")
	public String getUserLink(
			@RequestParam(value = "url") String url) {
		return linksService
				.getUserLongUrlFromShort(url)
				.orElseThrow(() -> new ResourceNotFoundException("User link not found."));
	}

	/**
	 * Retrieves all links for a user identified by their email.
	 *
	 * @param email The user's email.
	 * @return List of Links.
	 */
	@GetMapping("/users_links")
	@Operation(summary = "Get long url from short url, searching only the user's mappings")
	public List<Links> getUsersLinks(
			@RequestParam(value = "email") String email) {
		try (Stream<Links> s = linksService.streamUsersLinks(email)) {
			List<Links> links = s.toList();
			if (links.isEmpty()) {
				throw new ResourceNotFoundException("User link not found.");
			}
			return links;
		}
	}

	/**
	 * Deletes a link belonging to the current user.
	 *
	 * @param url The short URL identifier.
	 * @return ResponseEntity indicating success.
	 */
	@DeleteMapping("/link")
	@Operation(summary = "Delete a logged-in user's link from the database by providing its corresponding short link")
	public ResponseEntity<String> deleteUserLink(
			@RequestParam(value = "url") String url) {
		boolean deleted = linksService.deleteUserLink(url);

		if (deleted) {
			return new ResponseEntity<>("Link deleted.", HttpStatus.OK);
		} else {
			throw new ResourceNotFoundException("Link not found.");
		}
	}

	/**
	 * Renames an existing short URL identifier for the current user.
	 *
	 * @param shortened The current identifier.
	 * @param wanted The new desired identifier.
	 * @return true if successful.
	 */
	@PutMapping("/link")
	@Operation(summary = "Submit a new short string to the db and set it as a new shortened link if possible")
	public boolean changeUrl(
			@RequestParam(value = "shortened") String shortened,
			@RequestParam(value = "wanted") String wanted) {
		synchronized (this) {
			return linksService.changeShortUrl(shortened, wanted);
		}
	}

	/**
	 * Manually submits a custom short URL mapping.
	 *
	 * @param url Original URL.
	 * @param shortened Desired short identifier.
	 * @param overwrite Whether to overwrite existing mapping.
	 * @return The used short URL.
	 */
	@PostMapping("/short_link")
	@Operation(summary = "Submit an original URL and shortened URL to the database with overwrite flag.")
	public String submitOwnUrl(
			@RequestParam(value = "url") String url,
			@RequestParam(value = "shortened") String shortened,
			@RequestParam(defaultValue = "false") boolean overwrite) {
		return linksService.insertShortLink(url, shortened, overwrite, LinkType.custom);
	}

	/**
	 * Retrieves all links and their click details for the current user.
	 *
	 * @return Map of short URLs to link details and clicks.
	 */
	@GetMapping("/users_links/clicks")
	@Operation(summary = "Get all links and their clicks for a user")
	public Map<String, Pair<Links, List<Clicks>>> getAllLinksAndClicksForUser() {
		return linksService
				.getUsersLinksAndClicks()
				.orElseThrow(() -> new ResourceNotFoundException("User link not found."));
	}

	/**
	 * Deletes all links for the current user that have no clicks.
	 *
	 * @return Number of deleted links.
	 */
	@DeleteMapping("/cleanup_links")
	@Operation(summary = "Delete a logged-in user's links with zero clicks.")
	public ResponseEntity<Integer> cleanupLinks() {
		int count = linksService.cleanupLinks();
		return new ResponseEntity<>(count, HttpStatus.OK);
	}

	/**
	 * Retrieves statistics for a specific short link.
	 *
	 * @param shortUrl The short identifier.
	 * @return LinkStatsDto containing statistics.
	 */
	@GetMapping("/link/stats")
	@Operation(summary = "Get statistics for a given short link")
	public LinkStatsDto getLinkStats(@RequestParam String shortUrl) {
		return linksService.getLinkStats(shortUrl)
				.orElseThrow(() -> new ResourceNotFoundException("Link not found."));
	}

}
