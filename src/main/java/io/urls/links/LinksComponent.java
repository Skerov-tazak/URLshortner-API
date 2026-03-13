package io.urls.links;

import io.urls.model.enums.LinkType;
import io.urls.model.tables.Links;
import io.urls.model.tables.Clicks;
import io.urls.model.tables.records.LinksRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;
import org.jooq.Record;
import org.jooq.impl.DSL;

import java.util.stream.Stream;
import java.util.Optional;

/**
 * Component for direct database interactions regarding links using JOOQ.
 */
@Component
@RequiredArgsConstructor
public class LinksComponent {
	private final DSLContext create;

	/**
	 * Retrieves all links for a user with aggregated click count and latest click
	 * date.
	 *
	 * @param userId The user's ID.
	 * @return A stream of records containing link data and statistics.
	 */
	public Stream<Record> streamAllUsersLinksWithStats(int userId) {
		// Create table aliases for clarity in the JOIN
		Links l = Links.LINKS.as("l");
		Clicks c = Clicks.CLICKS.as("c");

		return create
				.select(
						l.asterisk(), // Select all columns from the links table
						DSL.count(c.ID).as("clicks"), // Count the clicks and name the result "clicks"
						DSL.max(c.CLICKED_AT).as("lastClickedAt") // Get the latest click date
				)
				.from(l)
				// LEFT JOIN ensures we still get links that have zero clicks
				.leftJoin(c).on(l.SHORT_URL.eq(c.SHORT_URL))
				.where(l.USER_ID.eq(userId))
				.groupBy(l.ID) // Group results for each link to aggregate its clicks
				.fetch()
				.stream();
	}

	/**
	 * Retrieves a link record by its short URL.
	 *
	 * @param shortUrl The short identifier.
	 * @return An Optional containing the LinksRecord.
	 */
	public Optional<LinksRecord> getLongUrlFromShort(String shortUrl) {
		return create
				.selectFrom(Links.LINKS)
				.where(Links.LINKS.SHORT_URL.eq(shortUrl))
				.fetchOptional();
	}

	/**
	 * Retrieves all link records in the database, sorted by ID.
	 *
	 * @return A stream of LinksRecord objects.
	 */
	public Stream<LinksRecord> streamAllLinks() {
		return create
				.selectFrom(Links.LINKS)
				.fetch()
				.sortAsc(Links.LINKS.ID)
				.stream();
	}

	/**
	 * Retrieves a specific link for a user by its short identifier.
	 *
	 * @param userId   The user's ID.
	 * @param shortUrl The short identifier.
	 * @return The LinksRecord.
	 * @throws IndexOutOfBoundsException if the link is not found.
	 */
	// Singular return type since no one can have multiple short urls that are
	// equal to one another
	public LinksRecord getLinksByUserAndShortUrl(int userId, String shortUrl) {
		return create
				.selectFrom(Links.LINKS)
				.where(Links.LINKS.USER_ID.eq(userId))
				.and(Links.LINKS.SHORT_URL.eq(shortUrl))
				.fetch()
				.sortAsc(Links.LINKS.ID)
				.stream()
				.findFirst()
				.orElseThrow(() -> new IndexOutOfBoundsException("Link not found"));
	}

	/**
	 * Deletes a link record by its internal ID.
	 *
	 * @param linkId The internal link ID.
	 * @return The number of records deleted.
	 */
	public int deleteLink(int linkId) {
		return create
				.deleteFrom(Links.LINKS)
				.where(Links.LINKS.ID.eq(linkId))
				.execute();
	}

	/**
	 * Inserts a new link mapping into the database.
	 *
	 * @param shortUrl The short identifier.
	 * @param longUrl  The original long URL.
	 * @param userId   The ID of the owner user.
	 * @param status   The type of the link (random/custom).
	 * @return The number of records inserted.
	 */
	public int putLink(String shortUrl, String longUrl, int userId, LinkType status) {
		return create
				.insertInto(Links.LINKS)
				.set(Links.LINKS.SHORT_URL, shortUrl)
				.set(Links.LINKS.LONG_URL, longUrl)
				.set(Links.LINKS.USER_ID, userId)
				.set(Links.LINKS.STATUS, status)
				.execute();
	}

	/**
	 * Retrieves a user's long URL mapping for a specific short identifier.
	 *
	 * @param shortUrl The short identifier.
	 * @param userId   The user's ID.
	 * @return An Optional containing the LinksRecord.
	 */
	public Optional<LinksRecord> getUserLongUrlFromShort(String shortUrl, int userId) {
		return create
				.selectFrom(Links.LINKS)
				.where(Links.LINKS.SHORT_URL.eq(shortUrl))
				.and(Links.LINKS.USER_ID.eq(userId))
				.fetchOptional();
	}

	/**
	 * Retrieves any short URL mapping for a user given a long URL.
	 *
	 * @param longUrl The original long URL.
	 * @param userId  The user's ID.
	 * @return An Optional containing the LinksRecord.
	 */
	public Optional<LinksRecord> getUserShortUrlFromLong(String longUrl, int userId) {
		return create
				.selectFrom(Links.LINKS)
				.where(Links.LINKS.LONG_URL.eq(longUrl))
				.and(Links.LINKS.USER_ID.eq(userId))
				.limit(1)
				.fetchOptional();
	}

	/**
	 * Retrieves a random-type short URL mapping for a user given a long URL.
	 * Really cool and uses a partial index on users and random link
	 * 
	 * @param longUrl The original long URL.
	 * @param userId  The user's ID.
	 * @return An Optional containing the LinksRecord.
	 */
	public Optional<LinksRecord> getUserRandomShortUrlFromLong(String longUrl, int userId) {
		return create
				.selectFrom(Links.LINKS)
				.where(Links.LINKS.STATUS.eq(LinkType.random))
				.and(Links.LINKS.USER_ID.eq(userId))
				.and(Links.LINKS.LONG_URL.eq(longUrl))
				.limit(1)
				.fetchOptional();
	}

	/**
	 * Retrieves all links belonging to a specific user.
	 *
	 * @param userId The user's ID.
	 * @return A stream of LinksRecord objects.
	 */
	public Stream<LinksRecord> streamAllUsersLinks(int userId) {
		return create
				.selectFrom(Links.LINKS)
				.where(Links.LINKS.USER_ID.eq(userId))
				.fetch()
				.stream();
	}

	/**
	 * Deletes a user's link by its short identifier.
	 *
	 * @param shortUrl The short identifier.
	 * @param userId   The user's ID.
	 * @return The number of records deleted.
	 */
	public int deleteUserLink(String shortUrl, int userId) {
		return create
				.deleteFrom(Links.LINKS)
				.where(Links.LINKS.SHORT_URL.eq(shortUrl))
				.and(Links.LINKS.USER_ID.eq(userId))
				.execute();
	}

	/**
	 * Deletes all links for a user that have no associated clicks.
	 *
	 * @param userId The user's ID.
	 * @return The number of records deleted.
	 */
	public int deleteUserLinksWithZeroClicks(int userId) {
		return create
				.deleteFrom(Links.LINKS)
				.whereNotExists(
						create.selectFrom(Clicks.CLICKS)
								.where(Clicks.CLICKS.SHORT_URL.eq(Links.LINKS.SHORT_URL)))
				.and(Links.LINKS.USER_ID.eq(userId))
				.execute();
	}

	/**
	 * Increments and returns the next value of the global link counter sequence.
	 * 
	 * @return The next counter value.
	 */
	public Long getNextGlobalCounterValue() {
		return create.nextval(DSL.sequence(DSL.name("global_link_counter"), Long.class));
	}
}
