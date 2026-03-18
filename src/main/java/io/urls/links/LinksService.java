package io.urls.links;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import io.urls.cache2M2S.Cache2M2S;
import io.urls.links.user.summary.UserLinksSummary;
import io.urls.model.enums.LinkType;
import org.flywaydb.core.internal.util.Pair;
import org.springframework.stereotype.Service;

import io.urls.clicks.Clicks;
import io.urls.clicks.ClicksService;
import io.urls.exception.InvalidRequestParamException;
import io.urls.exception.ResourceAlreadyReservedException;
import io.urls.exception.ResourceNotFoundException;
import io.urls.model.tables.records.LinksRecord;
import io.urls.users.UsersService;
import io.urls.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 2M2S DOC©
 * LinksService is a service class for handling shortened links.
 * Orchestrates operations between the controller and data access layer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LinksService {

	private final LinksComponent linksComponent;
	private final LinksMapper linksMapper;
	private final UsersService usersService;
	private final ClicksService clicksService;
	private final LinksRandomGenerator randomGenerator;
	private final Cache2M2S<String, String> cache = new Cache2M2S<>(100000);
	// LEGACY LINKS ARE LENGTH 5 -- ALWAYS REMEMBER THIS
	private static final int MAX_SHORT_URL_LENGTH = 340;

	/**
	 * Validates if a string is a properly formatted HTTP/HTTPS URL.
	 *
	 * @param url The URL string to validate.
	 * @return true if valid.
	 */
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

	/**
	 * Inserts a specific short link into the database.
	 *
	 * @param longUrl   The original URL.
	 * @param shortUrl  The desired short identifier.
	 * @param overwrite Whether to overwrite an existing mapping.
	 * @param type      The type of the link (random or custom).
	 * @return The final short URL.
	 */
	public String insertShortLink(String longUrl, String shortUrl, boolean overwrite, LinkType type) {
		if (!isValidUrl(longUrl)) {
			throw new InvalidRequestParamException("Provided URL is not valid");
		}

		io.urls.users.Users currentUser = usersService.getOrCreateUser();
		String username = currentUser.getPreferredUsername();
		if (username == null || username.isEmpty()) {
			username = "u"; // Fallback if no username
		}

		if (type == LinkType.custom && !shortUrl.contains("/")) {
			shortUrl = username + "/" + shortUrl;
		}

		if (shortUrl.length() > MAX_SHORT_URL_LENGTH) {
			throw new InvalidRequestParamException(
					"Shortened links cannot be longer than " + MAX_SHORT_URL_LENGTH + " characters");
		}

		synchronized (this) {
			// TODO: Consider performance impact of this, Consider why overwrite flag exists

			// First check if cache has this record already
			Optional<String> record = Optional.ofNullable(cache.get(shortUrl));
			if (record.isEmpty()) {
				record = linksComponent
						.getLongUrlFromShort(shortUrl)
						.map(linksMapper::longUrlFromRecord);
			}
			if (record.isPresent()) {
				String oldUrl = record.get();
				if (oldUrl.equals(longUrl)) { // 'longUrl' is equal to previous link under 'shortUrl'
					throw new ResourceAlreadyReservedException(
							"Proper url is already assigned to given short link");
				} else if (!overwrite) { // 'longUrl' isn't equal to previous link and overwrite is disabled.
					throw new ResourceAlreadyReservedException(
							"Short link is already assigned to another url. If you want to change it, please enable overwrite");
				}
				// 'longUrl' isn't equal to previous link but overwrite is enabled.
				if (linksComponent.deleteUserLink(record.get(), currentUser.getId()) != 1) {
					throw new ResourceNotFoundException("Previous link could not be deleted");
				} else {
					// Remove old record from cache
					cache.remove(shortUrl);
				}
			}
		}

		int user = currentUser.getId();

		if (linksComponent.putLink(shortUrl, longUrl, user, type) != 1) {
			throw new ResourceAlreadyReservedException("Short link denied when put into db");
		}
		// Add record to cache if no errors
		cache.put(shortUrl, longUrl);
		return shortUrl;
	}

	/**
	 * Renames a short link. Changes type to 'custom' and adds username prefix.
	 *
	 * @param shortened The current short identifier.
	 * @param wanted    The new desired identifier.
	 * @return true if successful.
	 */
	public boolean changeShortUrl(String shortened, String wanted) {
		io.urls.users.Users currentUser = usersService.getOrCreateUser();
		int user = currentUser.getId();
		String username = currentUser.getPreferredUsername();
		if (username == null || username.isEmpty()) {
			username = "u";
		}

		if (shortened.equals(wanted)) {
			throw new InvalidRequestParamException("Cannot change for the same link");
		}

		LinksRecord shortenedRecord;
		try {
			shortenedRecord = linksComponent.getLinksByUserAndShortUrl(user, shortened);
		} catch (IndexOutOfBoundsException e) {
			throw new ResourceNotFoundException("Shortened link not found within user's links");
		}

		int shortenedId = shortenedRecord.getId();
		String longUrl = shortenedRecord.getLongUrl();

		String finalWanted = wanted;
		if (!wanted.contains("/")) {
			finalWanted = username + "/" + wanted;
		}

		if (finalWanted.length() > MAX_SHORT_URL_LENGTH) {
			throw new InvalidRequestParamException(
					"Short link cannot be longer than " + MAX_SHORT_URL_LENGTH + " characters");
		}

		if (userHasAShortUrl(user, finalWanted)) {
			throw new ResourceAlreadyReservedException("Chosen URL is already reserved by the user");
		}

		if (linksComponent.deleteLink(shortenedId) != 1) {
			throw new ResourceNotFoundException("Link could not be deleted");
		}
		// Remove old link from cache
		cache.remove(shortened);

		if (linksComponent.putLink(finalWanted, longUrl, user, LinkType.custom) != 1) {
			throw new ResourceAlreadyReservedException("Wanted short url denied when put into db");
		}
		// Add new record to cache
		cache.put(finalWanted, longUrl);

		return true;
	}

	/**
	 * Automatically generates and inserts a random short link for a long URL.
	 * If the user already has a random short link for this URL, it returns the
	 * existing one.
	 *
	 * @param longUrl The URL to shorten.
	 * @return The generated or existing short URL.
	 */
	public String shortenLongLinkAndInsert(String longUrl) {

		/*
		 * We do not need to check if the URL had already been shortened -
		 * LinkController asks
		 * "getUserRandomShortUrlFromLong" already
		 */
		// Perform a collision check even if the generator claims uniqueness
		String result;
		do {
			result = randomGenerator.generateRandomShortURL();
		} while (getLongUrlFromShort(result).isPresent());

		if (result.isEmpty())
			throw new ResourceAlreadyReservedException("No free shortcuts");

		return insertShortLink(longUrl, result, false, LinkType.random);
	}

	/**
	 * Deletes a link belonging to the current user.
	 *
	 * @param url The short URL to delete.
	 * @return true if deleted.
	 */
	public boolean deleteUserLink(String url) {
		String email = JwtUtils.currentEmail();
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return false;
		}

		if (linksComponent.deleteUserLink(url, userId) > 0) {
			cache.remove(url);
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Retrieves all links belonging to a user with their associated click
	 * statistics.
	 *
	 * @param email User's email address.
	 * @return A stream of Links objects with statistics.
	 */
	public Stream<Links> streamUsersLinksWithStats(String email) {
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			return Stream.empty();
		}

		// This method calls our efficient query and mapper
		return linksComponent
				.streamAllUsersLinksWithStats(userId)
				.map(linksMapper::fromRecordWithStats);
	}

	/**
	 * Resolves a short URL to its original long URL.
	 *
	 * @param shortUrl The shortened URL identifier.
	 * @return An Optional containing the long URL if found.
	 */
	public Optional<String> getLongUrlFromShort(String shortUrl) {
		// DO NOT ADD USER IDENTIFICATION HERE - THIS IS CALLED BY REDIRECT AND
		// MUST WORK EVEN FOR UNREGISTERED USERS!

		Optional<String> longLink = Optional.ofNullable(cache.get(shortUrl));
		if (longLink.isEmpty()) {
			longLink = linksComponent
					.getLongUrlFromShort(shortUrl)
					.map(linksMapper::longUrlFromRecord);
			if (longLink.isPresent())
				cache.put(shortUrl, longLink.get());
		}
		return longLink;
	}

	/**
	 * Retrieves the current user's short URL for a given long URL.
	 *
	 * @param longUrl The original URL.
	 * @return An Optional containing the short URL if found.
	 */
	public Optional<String> getUserRandomShortUrlFromLong(String longUrl) {
		// String email = JwtUtils.currentEmail();
		int userId;
		try {
			// userId = usersService.readUserByEmail(email).getId();
			userId = usersService.getOrCreateUser().getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return Optional.empty();
		}

		return linksComponent
				.getUserRandomShortUrlFromLong(longUrl, userId)
				.map(linksMapper::shortUrlFromRecord);
	}

	/**
	 * Retrieves the current user's long URL for a given short identifier.
	 *
	 * @param shortUrl The short identifier.
	 * @return An Optional containing the long URL if found.
	 */
	public Optional<String> getUserLongUrlFromShort(String shortUrl) {

		int userID;
		try {
			String email = JwtUtils.currentEmail();
			userID = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			throw new IllegalCallerException("User is not registered");
		}
		return linksComponent
				.getUserLongUrlFromShort(shortUrl, userID)
				.map(linksMapper::longUrlFromRecord);
	}

	/**
	 * Retrieves all links belonging to a specific user.
	 *
	 * @param email The user's email.
	 * @return A stream of Links objects.
	 */
	public Stream<Links> streamUsersLinks(String email) {
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return Stream.empty();
		}

		return linksComponent
				.streamAllUsersLinks(userId)
				.map(linksMapper::fromRecord);
	}

	/**
	 * Retrieves a summary of all links for the current user.
	 *
	 * @return An Optional containing the UserLinksSummary.
	 */
	public Optional<UserLinksSummary> getCurrentUsersLinksSummary() {
		int userId;
		try {
			userId = usersService.getOrCreateUser().getId();
		} catch (IndexOutOfBoundsException e) {
			throw new ResourceNotFoundException("User is not registered");
		}

		try (Stream<LinksRecord> s = linksComponent.streamAllUsersLinks(userId)) {
			return Optional.of(new UserLinksSummary(userId, s.map(linksMapper::fromRecordForSummary).toList()));
		}
	}

	/**
	 * Removes all links for the current user that have zero clicks.
	 *
	 * @return The number of links deleted.
	 */
	public int cleanupLinks() {
		int userId;
		try {
			userId = usersService.readUserByEmail(JwtUtils.currentEmail()).getId();
		} catch (Exception e) {
			log.error("User not found for link cleanup", e);
			return 0;
		}

		try (Stream<LinksRecord> deletedLinks = linksComponent.deleteUserLinksWithZeroClicks(userId)) {
			return (int) deletedLinks.peek(record -> {
				try {
					cache.remove(record.getShortUrl());
				} catch (Exception e) {
					log.error("Failed to remove short URL from cache during cleanup: {}", record.getShortUrl(), e);
				}
			}).count();
		} catch (Exception e) {
			log.error("Failed to perform links cleanup", e);
			return 0;
		}
	}

	/**
	 * Checks if a user already owns a specific short URL.
	 *
	 * @param userId   The user ID.
	 * @param shortUrl The short identifier.
	 * @return true if found.
	 */
	private boolean userHasAShortUrl(int userId, String shortUrl) {
		try {
			linksComponent.getLinksByUserAndShortUrl(userId, shortUrl).getId();
		} catch (Exception e) {
			return false;
		}

		return true;
	}

	/**
	 * Retrieves all links stored in the system.
	 *
	 * @return A stream of all Links objects.
	 */
	public Stream<Links> streamAllLinks() {
		return linksComponent
				.streamAllLinks()
				.map(linksMapper::fromRecord);
	}

	/**
	 * Retrieves user links filtered by URL or shortened identifier using wildcards.
	 *
	 * @param url       Filter pattern for the long URL (supports * and ?).
	 * @param shortened Filter pattern for the short URL (supports * and ?).
	 * @return A stream of matching Links objects.
	 */
	public Stream<Links> streamFilteredUserLinks(String url, String shortened) {
		Pattern urlPattern = getRegexFromWildcard(url == null ? "*" : url);
		Pattern shortenedPattern = getRegexFromWildcard(shortened == null ? "*" : shortened);
		// Get a list of all emails that match the email.
		return streamMatchingLinks(urlPattern, shortenedPattern);
	}

	/**
	 * Converts a wildcard string (supporting * and ?) to a regex Pattern.
	 *
	 * @param wildcard The wildcard string.
	 * @return A Pattern object.
	 */
	private static Pattern getRegexFromWildcard(String wildcard) {
		// TODO create a safer wildcard to regex converter
		return Pattern.compile(wildcard
				.replace(".", "\\.")
				.replace("*", ".*")
				.replace("?", "."));
	}

	/**
	 * Filters links based on regex patterns for long URL and short URL.
	 *
	 * @param urlPattern       Pattern for long URL.
	 * @param shortenedPattern Pattern for short URL.
	 * @return A stream of matching Links objects.
	 */
	// TODO: Performance - In-memory filtering bottleneck. As the DB grows,
	// regex filtering should be moved to SQL (JOOQ LIKE/REGEX) when frontend
	// supports it.
	private Stream<Links> streamMatchingLinks(Pattern urlPattern, Pattern shortenedPattern) {
		String currentEmail = JwtUtils.currentEmail();
		try (Stream<Links> allLinks = streamAllLinks()) {
			return allLinks
					.filter(links -> usersService.readUserById(links.getUserId())
							.getEmail()
							.equals(currentEmail))
					.filter(links -> urlPattern.matcher(links.getLongUrl()).matches())
					.filter(links -> shortenedPattern.matcher(links.getShortUrl()).matches())
					.toList().stream(); // Collect to break dependency on lazy connection
		}
	}

	/**
	 * Retrieves all links and their click history for the current user.
	 * 
	 * @return An Optional containing a map of short URLs to link details and
	 *         clicks.
	 */
	// TODO: Performance - O(N) queries. Refactor to a single joined query
	// when the click library logic is updated.
	public Optional<Map<String, Pair<Links, List<Clicks>>>> getUsersLinksAndClicks() {
		String email = JwtUtils.currentEmail();
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return Optional.empty();
		}

		List<Links> userLinks;
		try (Stream<Links> s = streamUsersLinks(email)) {
			userLinks = s.toList();
		}

		List<String> shortUrls;
		try (Stream<LinksRecord> s = linksComponent.streamAllUsersLinks(userId)) {
			shortUrls = s.map(linksMapper::shortUrlFromRecord)
					.toList();
		}

		Map<String, Pair<Links, List<Clicks>>> linksAndClicks = new HashMap<>();
		for (int i = 0; i < userLinks.size(); i++) {
			try (Stream<Clicks> clicks = clicksService.streamClicksByShortUrl(shortUrls.get(i))) {
				linksAndClicks.put(shortUrls.get(i), Pair.of(userLinks.get(i), clicks.toList()));
			}
		}

		return Optional.of(linksAndClicks);
	}

	/**
	 * Returns statistics for a given short URL, such as original URL, shortened
	 * URL, percent shortened, total clicks, and last click date.
	 *
	 * @param shortUrl the shortened URL to get stats for
	 * @return Optional containing LinkStatsDto if found, otherwise Optional.empty()
	 */
	public Optional<LinkStatsDto> getLinkStats(String shortUrl) {

		// Retrieve the link entity from the database using the short URL
		Optional<Links> linkOpt = linksComponent
				.getLongUrlFromShort(shortUrl)
				.map(linksMapper::fromRecord);

		// If the link does not exist, return empty
		if (linkOpt.isEmpty())
			return Optional.empty();

		Links link = linkOpt.get();

		// Get all clicks associated with this short URL
		List<Clicks> clicksList;
		try (Stream<Clicks> clicks = clicksService.streamClicksByShortUrl(shortUrl)) {
			// Since we need to use the stream twice (count and max), we collect it or
			// re-query.
			// For small number of clicks, collecting to a list is fine.
			clicksList = clicks.toList();
		}

		// Count the number of clicks
		int clicksCount = clicksList.size();

		// Find the most recent click date, or null if there are no clicks
		LocalDateTime lastClickDate = clicksList.stream()
				.map(Clicks::getClickedAt)
				.max(LocalDateTime::compareTo)
				.orElse(null);

		// Calculate the percentage by which the URL was shortened
		int percentShortened = 0;
		if (link.getLongUrl() != null && link.getShortUrl() != null) {
			int origLen = link.getLongUrl().length();
			int shortLen = link.getShortUrl().length();
			percentShortened = (int) ((1 - (double) shortLen / origLen) * 100);
		}

		// Return the statistics as a DTO
		return Optional.of(new LinkStatsDto(
				link.getLongUrl(),
				link.getShortUrl(),
				percentShortened,
				clicksCount,
				lastClickDate));
	}
}
