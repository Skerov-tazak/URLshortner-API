package io.urls.clicks;

import io.urls.model.tables.Clicks;
import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
<<<<<<< HEAD
import java.util.List;
import java.util.stream.Collectors;
=======
import java.util.stream.Stream;

/*
* 2M2S DOC©
* ClicksComponent is a data access component for the Clicks table.
* Handles all raw database operations related to click tracking using jOOQ.
* This layer contains ONLY data access - business logic belongs in ClicksService.
*
* streamAllClicks()
* @params: none
* @returns: Stream<ClicksRecord> - lazy stream of all click records ordered by ID.
*
* getAllClicks()
* @params: none
* @returns: List<ClicksRecord> - collects the stream into a list of all clicks.
*
* getTotalClicksCount()
* @params: none
* @returns: long - total number of clicks in the database.
*
* streamClicksByShortUrl(String shortUrl)
* @params: shortUrl - shortened URL to filter by.
* @returns: Stream<ClicksRecord> - lazy stream of clicks for the specified URL, ordered by ID.
*
* getClicksByShortUrl(String shortUrl)
* @params: shortUrl - shortened URL to filter by.
* @returns: List<ClicksRecord> - collects the stream into a list of clicks for the specified URL.
*
* insertClick(String shortUrl)
* @params: shortUrl - shortened URL to record a click for.
* @returns: int - 1 for success, 0 for failure. Sets clicked_at to current timestamp.
*
* streamClicksFromLastDay()
* @params: none
* @returns: Stream<ClicksRecord> - lazy stream of clicks from the last 24 hours.
*
* streamClicksFromLastDayByUrl(String shortUrl)
* @params: shortUrl - shortened URL to filter by.
* @returns: Stream<ClicksRecord> - lazy stream of clicks from last 24 hours for the specified URL.
* */
>>>>>>> e97a7b8 (New database, better clicks)

@Component
@RequiredArgsConstructor
public class ClicksComponent {
<<<<<<< HEAD
<<<<<<< HEAD

    private final DSLContext dslContext;

    public List<ClicksRecord> getAllClicks() {
        return dslContext
            .selectFrom(Clicks.CLICKS)
            .fetch()
            .sortAsc(Clicks.CLICKS.ID)
            .stream()
            .collect(Collectors.toList());
=======
    private final DSLContext dslContext;
=======
	private final DSLContext dslContext;
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)

	public Stream<ClicksRecord> streamAllClicks() {
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}

<<<<<<< HEAD
    public Stream<ClicksRecord> streamAllClicks() {
        return dslContext
                .selectFrom(Clicks.CLICKS)
                .orderBy(Clicks.CLICKS.ID)
                .fetchStream();
>>>>>>> e97a7b8 (New database, better clicks)
    }

    public long getTotalClicksCount() {
        return dslContext
<<<<<<< HEAD
            .selectCount()
            .from(Clicks.CLICKS)
            .fetchOne(0, long.class);
    }

    public List<ClicksRecord> getClicksByShortUrl(String shortUrl) {
        return dslContext
            .selectFrom(Clicks.CLICKS)
            .where(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
            .fetch()
            .sortAsc(Clicks.CLICKS.ID)
            .stream()
            .collect(Collectors.toList());
=======
                .selectCount()
                .from(Clicks.CLICKS)
                .fetchOne(0, long.class);
    }

    public Stream<ClicksRecord> streamClicksByShortUrl(String shortUrl) {
        return dslContext
            .selectFrom(Clicks.CLICKS)
            .where(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
            .orderBy(Clicks.CLICKS.ID)
            .fetchStream();
>>>>>>> e97a7b8 (New database, better clicks)
    }

    public int insertClick(String shortUrl) {
       return dslContext.insertInto(Clicks.CLICKS)
                .set(Clicks.CLICKS.SHORT_URL, shortUrl)
                .set(Clicks.CLICKS.CLICKED_AT, LocalDateTime.now())
                .execute();
    }
<<<<<<< HEAD
=======

    public Stream<ClicksRecord> streamClicksFromLastDay() {
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        return dslContext
                .selectFrom(Clicks.CLICKS)
                .where(Clicks.CLICKS.CLICKED_AT.gt(twentyFourHoursAgo))
                .orderBy(Clicks.CLICKS.ID)
                .fetchStream();
    }

    public Stream<ClicksRecord> streamClicksFromLastDayByUrl(String shortUrl) {
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        return dslContext
                .selectFrom(Clicks.CLICKS)
                .where(Clicks.CLICKS.CLICKED_AT.gt(twentyFourHoursAgo))
                .and(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
                .orderBy(Clicks.CLICKS.ID)
                .fetchStream();
    }
>>>>>>> e97a7b8 (New database, better clicks)
=======
	public long getTotalClicksCount() {
		return dslContext
				.selectCount()
				.from(Clicks.CLICKS)
				.fetchOne(0, long.class);
	}

	public Stream<ClicksRecord> streamClicksByShortUrl(String shortUrl) {
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.where(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}

	public int insertClick(String shortUrl) {
		return dslContext.insertInto(Clicks.CLICKS)
				.set(Clicks.CLICKS.SHORT_URL, shortUrl)
				.set(Clicks.CLICKS.CLICKED_AT, LocalDateTime.now())
				.execute();
	}

	public Stream<ClicksRecord> streamClicksFromLastDay() {
		LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.where(Clicks.CLICKS.CLICKED_AT.gt(twentyFourHoursAgo))
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}

	public Stream<ClicksRecord> streamClicksFromLastDayByUrl(String shortUrl) {
		LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
		return dslContext
				.selectFrom(Clicks.CLICKS)
				.where(Clicks.CLICKS.CLICKED_AT.gt(twentyFourHoursAgo))
				.and(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
				.orderBy(Clicks.CLICKS.ID)
				.fetchStream();
	}
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)
}
