package io.urls.links;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
<<<<<<< HEAD
=======
import java.util.stream.Stream;
>>>>>>> e97a7b8 (New database, better clicks)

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
import io.urls.users.UsersComponent;
import io.urls.users.UsersService;
import io.urls.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service class for managing shortened links.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LinksService {

	private final LinksComponent linksComponent;
	private final LinksMapper linksMapper;
	private final UsersService usersService;
	private final UsersComponent usersComponent;
	private final ClicksService clicksService;
	// Using Base58 - English alphabet without characters: '0', 'O', 'I', 'l'.
	private static final String shortUrlChars = "ABCDEFGHJKLMNPQRSTUVWXYZ" +
			"abcdefghijkmnopqrstuvwxyz" +
			"123456789";

	// LEGACY LINKS ARE LENGTH 5 -- ALWAYS REMEMBER THIS
	private static final int RANDOM_SHORTENED_LENGTH = 7;
	private static final int MAX_SHORT_URL_LENGTH = 340;

	/**
	 * Retrieves all links belonging to a user with their associated click
	 * statistics.
	 *
	 * @param email User's email address.
	 * @return A stream of Links objects with statistics.
	 */
	public Stream<Links> getUsersLinksWithStats(String email) {
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			return Stream.empty();
		}

		// This method calls our efficient query and mapper
		return linksComponent
				.getAllUsersLinksWithStats(userId)
				.map(linksMapper::fromRecordWithStats);
	}

	/**
	 * Resolves a short URL to its original long URL.
	 *
	 * @param shortUrl The shortened URL identifier.
	 * @return An Optional containing the long URL if found.
	 */
	public Optional<String> getLongUrlFromShort(String shortUrl) {
		return linksComponent
				.getLongUrlFromShort(shortUrl)
				.map(linksMapper::longUrlFromRecord);
	}

	/**
	 * Retrieves all links stored in the system.
	 *
	 * @return A stream of all Links objects.
	 */
	public Stream<Links> getAllLinks() {
		return linksComponent
				.getAllLinks()
				.map(linksMapper::fromRecord);
	}

	/**
	 * Retrieves user links filtered by URL or shortened identifier using wildcards.
	 *
	 * @param url       Filter pattern for the long URL (supports * and ?).
	 * @param shortened Filter pattern for the short URL (supports * and ?).
	 * @return A stream of matching Links objects.
	 */
	public Stream<Links> getFilteredUserLinks(String url, String shortened) {
		Pattern urlPattern = getRegexFromWildcard(url == null ? "*" : url);
		Pattern shortenedPattern = getRegexFromWildcard(shortened == null ? "*" : shortened);
		// Get a list of all emails that match the email.
		return getMatchingLinks(urlPattern, shortenedPattern);
	}

	/**
	 * Generates a random alphanumeric string.
	 *
	 * @param random Random number generator instance.
	 * @param len    Desired length of the string.
	 * @return A random string.
	 */
	private static String generateRandomString(Random random, int len) {
		StringBuilder builder = new StringBuilder();

		for (int i = 0; i < len; i++) {
			int r = random.nextInt(shortUrlChars.length());
			builder.append(shortUrlChars.charAt(r));
		}

		return builder.toString();
	}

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

		String finalShortUrl = shortUrl;
		if (type == LinkType.custom && !shortUrl.startsWith("c/")) {
			finalShortUrl = "c/" + shortUrl;
		}

		if (finalShortUrl.length() > MAX_SHORT_URL_LENGTH) {
			throw new InvalidRequestParamException(
					"Shortened links cannot be longer than " + MAX_SHORT_URL_LENGTH + " characters");
		}

		synchronized (this) {
			// TODO: Consider performance impact of this
			Optional<LinksRecord> record = linksComponent.getLongUrlFromShort(finalShortUrl);
			if (record.isPresent()) {
				String oldUrl = record.get().getLongUrl();
				if (oldUrl.equals(longUrl)) { // 'longUrl' is equal to previous link under 'shortUrl'
					throw new ResourceAlreadyReservedException(
							"Proper url is already assigned to given short link");
				} else if (!overwrite) { // 'longUrl' isn't equal to previous link and overwrite is disabled.
					throw new ResourceAlreadyReservedException(
							"Short link is already assigned to another url. If you want to change it, please enable overwrite");
				}
				// 'longUrl' isn't equal to previous link but overwrite is enabled.
				if (linksComponent.deleteLink(record.get().getId()) != 1)
					throw new ResourceNotFoundException("Previous link could not be deleted");
			}
			int user;
			try {
				user = usersService.getOrCreateUser().getId();
			} catch (IndexOutOfBoundsException e) {
				throw new ResourceNotFoundException("User is not registered");
			}
			if (linksComponent.putLink(finalShortUrl, longUrl, user, type) != 1) {
				throw new ResourceAlreadyReservedException("Short link denied when put into db");
			}
			return finalShortUrl;
		}
	}

	/**
	 * Renames a short link. Changes type to 'custom' and adds 'c/' prefix.
	 *
	 * @param shortened The current short identifier.
	 * @param wanted    The new desired identifier.
	 * @return true if successful.
	 */
	public boolean changeShortUrl(String shortened, String wanted) {
		int user;
		try {
			user = usersComponent.queryUsersByEmail(
					JwtUtils.currentEmail()).getId();
		} catch (IndexOutOfBoundsException e) {
			throw new ResourceNotFoundException("User is not registered");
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
		if (!wanted.startsWith("c/")) {
			finalWanted = "c/" + wanted;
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

		if (linksComponent.putLink(finalWanted, longUrl, user, LinkType.custom) != 1) {
			throw new ResourceAlreadyReservedException("Wanted short url denied when put into db");
		}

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
	public String ShortenLongLinkAndInsert(String longUrl) {
		int userId;
		try {
			userId = usersService.getOrCreateUser().getId();
		} catch (IndexOutOfBoundsException e) {
			throw new ResourceNotFoundException("User is not registered");
		}

		// Optimal Index Query Checks if this long link had already been shortened
		Optional<LinksRecord> existing = linksComponent.getUserRandomShortUrlFromLong(longUrl, userId);
		if (existing.isPresent()) {
			return existing.get().getShortUrl();
		}

		String result;
		Random r = new Random();
		do {
			result = generateRandomString(r, RANDOM_SHORTENED_LENGTH);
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

		return linksComponent.deleteUserLink(url, userId) > 0;
	}

	/**
	 * Retrieves the current user's short URL for a given long URL.
	 *
	 * @param longUrl The original URL.
	 * @return An Optional containing the short URL if found.
	 */
	public Optional<String> getUserShortUrlFromLong(String longUrl) {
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
				.getUserShortUrlFromLong(longUrl, userId)
				.map(linksMapper::shortUrlFromRecord);
	}

	/**
	 * Retrieves the current user's long URL for a given short identifier.
	 *
	 * @param shortUrl The short identifier.
	 * @return An Optional containing the long URL if found.
	 */
	public Optional<String> getUserLongUrlFromShort(String shortUrl) {
		String email = JwtUtils.currentEmail();
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return Optional.empty();
		}

<<<<<<< HEAD
        Map<String, Pair<Links, List<Clicks>>> linksAndClicks = new HashMap<>();
        for (int i = 0; i < userLinks.size(); i++) {
<<<<<<< HEAD
            List<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrls.get(i));
            linksAndClicks.put(shortUrls.get(i), Pair.of(userLinks.get(i), clicks));
=======
            Stream<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrls.get(i));
            linksAndClicks.put(shortUrls.get(i), Pair.of(userLinks.get(i), clicks.toList()));
>>>>>>> e97a7b8 (New database, better clicks)
        }
=======
		return linksComponent
				.getUserLongUrlFromShort(shortUrl, userId)
				.map(linksMapper::longUrlFromRecord);
	}
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)

	/**
	 * Retrieves all links belonging to a specific user.
	 *
	 * @param email The user's email.
	 * @return A stream of Links objects.
	 */
	public Stream<Links> getUsersLinks(String email) {
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return Stream.empty();
		}

		return linksComponent
				.getAllUsersLinks(userId)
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

		var links = linksComponent
				.getAllUsersLinks(userId)
				.map(linksMapper::fromRecordForSummary)
				.collect(Collectors.toList());
		var summary = new UserLinksSummary(userId, links);
		return Optional.of(summary);
	}

	/**
	 * Removes all links for the current user that have zero clicks.
	 *
	 * @return The number of links deleted.
	 */
	public int cleanupLinks() {
		return linksComponent
				.deleteUserLinksWithZeroClicks(usersService.readUserByEmail(JwtUtils.currentEmail()).getId());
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
	 * Retrieves all links and their click history for the current user.
	 *
	 * @return An Optional containing a map of short URLs to link details and
	 *         clicks.
	 */
	public Optional<Map<String, Pair<Links, List<Clicks>>>> getUsersLinksAndClicks() {
		String email = JwtUtils.currentEmail();
		int userId;
		try {
			userId = usersService.readUserByEmail(email).getId();
		} catch (IndexOutOfBoundsException e) {
			// This is thrown when there is no user with the provided email address.
			return Optional.empty();
		}

<<<<<<< HEAD
        // Get all clicks associated with this short URL
<<<<<<< HEAD
        List<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrl);

        // Count the number of clicks
        int clicksCount = clicks.size();

        // Find the most recent click date, or null if there are no clicks
        LocalDateTime lastClickDate = clicks.stream()
=======
        Stream<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrl);
=======
		List<Links> userLinks = getUsersLinks(email).toList();
		List<String> shortUrls = linksComponent
				.getAllUsersLinks(userId)
				.map(linksMapper::shortUrlFromRecord)
				.collect(Collectors.toList());
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)

		Map<String, Pair<Links, List<Clicks>>> linksAndClicks = new HashMap<>();
		for (int i = 0; i < userLinks.size(); i++) {
			Stream<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrls.get(i));
			linksAndClicks.put(shortUrls.get(i), Pair.of(userLinks.get(i), clicks.toList()));
		}

<<<<<<< HEAD
        // Find the most recent click date, or null if there are no clicks
        LocalDateTime lastClickDate = clicks
>>>>>>> e97a7b8 (New database, better clicks)
            .map(Clicks::getClickedAt)
            .max(LocalDateTime::compareTo)
            .orElse(null);
=======
		return Optional.of(linksAndClicks);
	}
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)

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
	private Stream<Links> getMatchingLinks(Pattern urlPattern, Pattern shortenedPattern) {
		String currentEmail = JwtUtils.currentEmail();
		return getAllLinks()
				.filter(links -> usersService.readUserById(links.getUserId())
						.getEmail()
						.equals(currentEmail))
				.filter(links -> urlPattern.matcher(links.getLongUrl()).matches())
				.filter(links -> shortenedPattern.matcher(links.getShortUrl()).matches());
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
		Stream<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrl);

		// Since we need to use the stream twice (count and max), we collect it or
		// re-query.
		// For small number of clicks, collecting to a list is fine.
		List<Clicks> clicksList = clicks.toList();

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
