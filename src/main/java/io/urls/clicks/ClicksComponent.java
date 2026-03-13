package io.urls.clicks;

import io.urls.model.tables.Clicks;
import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.stream.Stream;

/**
 * 2M2S DOC©
 * ClicksComponent is a data access component for the Clicks table.
 * Handles all raw database operations related to click tracking using jOOQ.
 * This layer contains ONLY data access - business logic belongs in ClicksService.
 */
@Component
@RequiredArgsConstructor
public class ClicksComponent {

	private final DSLContext dslContext;

	/**
	 * Lazy stream of all click records ordered by ID.
	 * 
	 * @return Stream of ClicksRecord.
	 */
	public Stream<ClicksRecord> streamAllClicks() {
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}

	/**
	 * Total number of clicks in the database.
	 * 
	 * @return count of clicks.
	 */
	public long getTotalClicksCount() {
		return dslContext
				.selectCount()
				.from(Clicks.CLICKS)
				.fetchOne(0, long.class);
	}

	/**
	 * Lazy stream of clicks for the specified URL, ordered by ID.
	 * 
	 * @param shortUrl shortened URL to filter by.
	 * @return Stream of ClicksRecord.
	 */
	public Stream<ClicksRecord> streamClicksByShortUrl(String shortUrl) {
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.where(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}

	/**
	 * Records a click for a shortened URL.
	 * 
	 * @param shortUrl shortened URL to record a click for.
	 * @return number of records affected (1 for success).
	 */
	public int insertClick(String shortUrl) {
		return dslContext.insertInto(Clicks.CLICKS)
				.set(Clicks.CLICKS.SHORT_URL, shortUrl)
				.set(Clicks.CLICKS.CLICKED_AT, LocalDateTime.now())
				.execute();
	}

	/**
	 * Lazy stream of clicks from the last 24 hours.
	 * 
	 * @return Stream of ClicksRecord.
	 */
	public Stream<ClicksRecord> streamClicksFromLastDay() {
		LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.where(Clicks.CLICKS.CLICKED_AT.gt(twentyFourHoursAgo))
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}

	/**
	 * Lazy stream of clicks from the last 24 hours for a specific URL.
	 * 
	 * @param shortUrl shortened URL to filter by.
	 * @return Stream of ClicksRecord.
	 */
	public Stream<ClicksRecord> streamClicksFromLastDayByUrl(String shortUrl) {
		LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.where(Clicks.CLICKS.CLICKED_AT.gt(twentyFourHoursAgo))
				.and(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}
}
