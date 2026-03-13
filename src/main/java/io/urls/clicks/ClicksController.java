package io.urls.clicks;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;

/**
 * 2M2S DOC©
 * ClicksController is a REST controller providing endpoints for click data.
 * Handles HTTP requests related to click tracking and analytics.
 * All endpoints require authentication except /clicks/total/public.
 */
@Tag(name = "Clicks", description = "Handle clicks")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class ClicksController {

	private final ClicksService clicksService;

	/**
	 * Returns all clicks as a list.
	 * !WARNING: This endpoint may return a large amount of data if there are many clicks.
	 * 
	 * @return List of all clicks.
	 */
	@GetMapping("/clicks")
	@Operation(summary = "Get all clicks")
	public List<Clicks> getAllClicks() {
		try (Stream<Clicks> s = clicksService.streamAllClicks()) {
			return s.toList();
		}
	}

	/**
	 * Returns the total count of all clicks in the database.
	 * 
	 * @return total click count.
	 */
	@GetMapping("/clicks/total")
	@Operation(summary = "Get total click count")
	public long getTotalClicksCount() {
		return clicksService.getTotalClicksCount();
	}

	/**
	 * Returns the total count of all clicks (public endpoint).
	 * 
	 * @return total click count.
	 */
	@GetMapping("/clicks/total/public")
	@Operation(summary = "Get total click count available for unauthenticated users")
	public long getTotalClicksCountPublic() {
		return clicksService.getTotalClicksCount();
	}

	/**
	 * Returns aggregated click counts per hour for the last 24 hours.
	 * 
	 * @param shortUrl optional shortened URL to filter activity.
	 * @return Map of hour to click count.
	 */
	@GetMapping("/clicks/total/activity")
	@Operation(summary = "Get total clicks count for every of last 24 hours, or the same thing only for given shortUrl")
	public Map<Integer, Integer> getLastDayActivity(
			@RequestParam(value = "shortUrl", required = false) String shortUrl) {
		return clicksService.getLastDayActivity(shortUrl);
	}

}
