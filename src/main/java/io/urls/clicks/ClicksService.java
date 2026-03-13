package io.urls.clicks;

import java.util.Map;
import java.util.stream.Stream;
import java.util.HashMap;

import io.urls.exception.ResourceNotFoundException;
import io.urls.model.tables.records.ClicksRecord;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 2M2S DOC©
 * ClicksService is a service class for handling business logic regarding clicks.
 * Orchestrates operations between the controller and data access layer.
 * Contains all business logic, delegates data access to ClicksComponent.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClicksService {

	private final ClicksComponent clicksComponent;
	private final ClicksMapper clicksMapper;

	/**
	 * Lazy stream of all clicks mapped from database records.
	 * 
	 * @return Stream of Clicks.
	 */
	public Stream<Clicks> streamAllClicks() {
		return clicksComponent.streamAllClicks()
				.map(clicksMapper::fromRecord);
	}

	/**
	 * Total count of clicks in the database.
	 * 
	 * @return total clicks.
	 */
	public long getTotalClicksCount() {
		return clicksComponent.getTotalClicksCount();
	}

	/**
	 * Aggregated click counts by hour (0-23) for the last 24 hours.
	 * Ensures all 24 hours are present in the returned map (missing hours default to 0).
	 * 
	 * @param shortUrl shortened URL (optional, null includes all URLs).
	 * @return Map of hour to click count.
	 */
	public Map<Integer, Integer> getLastDayActivity(String shortUrl) {
		// Initialize map with all 24 hours set to 0
		Map<Integer, Integer> activity = new HashMap<>();
		for (int i = 0; i < 24; i++) {
			activity.put(i, 0);
		}

		// Aggregate clicks by hour using try-with-resources to ensure the stream is closed
		try (Stream<ClicksRecord> clicks = (shortUrl == null) ? clicksComponent.streamClicksFromLastDay()
				: clicksComponent.streamClicksFromLastDayByUrl(shortUrl)) {
			clicks.forEach(record -> {
				int hour = record.getClickedAt().getHour();
				activity.put(hour, activity.get(hour) + 1);
			});
		}

		return activity;
	}

	/**
	 * Lazy stream of clicks for the specified short URL.
	 * 
	 * @param shortUrl shortened URL to filter by.
	 * @return Stream of Clicks.
	 */
	public Stream<Clicks> streamClicksByShortUrl(String shortUrl) {
		return clicksComponent
				.streamClicksByShortUrl(shortUrl)
				.map(clicksMapper::fromRecord);
	}

	/**
	 * Records a click for a shortened URL.
	 * 
	 * @param shortUrl shortened URL to record a click for.
	 * @throws ResourceNotFoundException if the insert operation fails.
	 */
	public void insertClick(String shortUrl) {
		if (clicksComponent.insertClick(shortUrl) != 1) {
			throw new ResourceNotFoundException("Couldn't insert click");
		}
	}
}
