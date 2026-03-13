package io.urls.clicks;

<<<<<<< HEAD
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import io.urls.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

=======
import java.util.Map;
import java.util.stream.Stream;
import java.util.HashMap;

import io.urls.exception.ResourceNotFoundException;
import io.urls.model.tables.records.ClicksRecord;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/*
 * 2M2S DOC©
 * ClicksService is a service class for handling business logic regarding clicks.
 * Orchestrates operations between the controller and data access layer.
 * Contains all business logic, delegates data access to ClicksComponent.
 *
 * streamAllClicks()
 * @params: none
 * @returns: Stream<Clicks> - lazy stream of all clicks mapped from database records.
 *
 * getTotalClicksCount()
 * @params: none
 * @returns: long - total count of clicks in the database.
 *
 * getLastDayActivity(String shortUrl)
 * @params: shortUrl - shortened URL (optional, null includes all URLs).
 * @returns: Map<Integer, Integer> - aggregated click counts by hour (0-23) for the last 24 hours.
 * Business Logic: Fetches raw click data and aggregates it by hour in Java.
 * Ensures all 24 hours are present in the returned map (missing hours default to 0).
 *
 * streamClicksByShortUrl(String shortUrl)
 * @params: shortUrl - shortened URL to filter by.
 * @returns: Stream<Clicks> - lazy stream of clicks for the specified short URL.
 *
 * insertClick(String shortUrl)
 * @params: shortUrl - shortened URL to record a click for.
 * @returns: void
 * @throws: ResourceNotFoundException if the insert operation fails.
 * */

>>>>>>> e97a7b8 (New database, better clicks)
@Slf4j
@Service
@RequiredArgsConstructor
public class ClicksService {

	private final ClicksComponent clicksComponent;
	private final ClicksMapper clicksMapper;

<<<<<<< HEAD
<<<<<<< HEAD
<<<<<<< HEAD
    public List<Clicks> getAllClicks() {
        return clicksComponent
                .getAllClicks()
                .stream()
                .map(clicksMapper::fromRecord)
                .collect(Collectors.toList());
=======
    public Stream<Clicks> getAllClicks() {
        return clicksComponent.streamAllClicks()
                .map(clicksMapper::fromRecord);
>>>>>>> e97a7b8 (New database, better clicks)
    }
=======
	public Stream<Clicks> getAllClicks() {
=======
	public Stream<Clicks> streamAllClicks() {
>>>>>>> 1e86aba (Functional with new features)
		return clicksComponent.streamAllClicks()
				.map(clicksMapper::fromRecord);
	}
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)

	public long getTotalClicksCount() {
		return clicksComponent.getTotalClicksCount();
	}

<<<<<<< HEAD
    public Map<Integer, Integer> getLastDayActivity(String shortUrl) {
<<<<<<< HEAD
        List<ClicksRecord> allClicks = clicksComponent.getAllClicks();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twentyFourHoursAgo = now.minusHours(24);

        Map<Integer, Integer> clicksCount = new HashMap<>();

        for (int i = 0; i < 24; i++) {
            clicksCount.put(i, 0);
        }

        for (ClicksRecord record : allClicks) {
            LocalDateTime clickTime = record.getClickedAt();
            String clickShortUrl = record.getShortUrl();

            if (shortUrl == null || Objects.equals(clickShortUrl, shortUrl)) {
                if (clickTime.isAfter(twentyFourHoursAgo) && clickTime.isBefore(now)) {
                    int hour = clickTime.getHour();
                    clicksCount.put(hour, clicksCount.getOrDefault(hour, 0) + 1);
                }
            }
        }

        return clicksCount;
    }

    public List<Clicks> getClicksByShortUrl(String shortUrl) {
        return clicksComponent
                .getClicksByShortUrl(shortUrl)
                .stream()
                .map(clicksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public void insertClick(String shortUrl) {
        if (clicksComponent.insertClick(
                shortUrl
        ) != 1) {
=======
        // Get raw click data from the last 24 hours
        Stream<ClicksRecord> clicks = shortUrl == null ?
            clicksComponent.streamClicksFromLastDay() :
            clicksComponent.streamClicksFromLastDayByUrl(shortUrl);
=======
	public Map<Integer, Integer> getLastDayActivity(String shortUrl) {
<<<<<<< HEAD
		// Get raw click data from the last 24 hours
		Stream<ClicksRecord> clicks = shortUrl == null ? clicksComponent.streamClicksFromLastDay()
				: clicksComponent.streamClicksFromLastDayByUrl(shortUrl);
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)

=======
>>>>>>> 05d9ba0 (testing username changing)
		// Initialize map with all 24 hours set to 0
		Map<Integer, Integer> activity = new HashMap<>();
		for (int i = 0; i < 24; i++) {
			activity.put(i, 0);
		}

		// Aggregate clicks by hour using try-with-resources to ensure the stream is closed
		try (Stream<ClicksRecord> clicks = shortUrl == null ? clicksComponent.streamClicksFromLastDay()
				: clicksComponent.streamClicksFromLastDayByUrl(shortUrl)) {
			clicks.forEach(record -> {
				int hour = record.getClickedAt().getHour();
				activity.put(hour, activity.get(hour) + 1);
			});
		}

		return activity;
	}

	public Stream<Clicks> streamClicksByShortUrl(String shortUrl) {
		return clicksComponent
				.streamClicksByShortUrl(shortUrl)
				.map(clicksMapper::fromRecord);
	}

<<<<<<< HEAD
    public void insertClick(String shortUrl) {
        if (clicksComponent.insertClick(shortUrl) != 1) {
>>>>>>> e97a7b8 (New database, better clicks)
            throw new ResourceNotFoundException("Couldn't insert click");
        }
    }
=======
	public void insertClick(String shortUrl) {
		if (clicksComponent.insertClick(shortUrl) != 1) {
			throw new ResourceNotFoundException("Couldn't insert click");
		}
	}
>>>>>>> b024f42 (Changed lists into streams, added custom link prefix)
}
