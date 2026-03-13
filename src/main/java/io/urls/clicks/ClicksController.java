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

<<<<<<< HEAD
=======
/*
 * 2M2S DOC©
 * ClicksController is a REST controller providing endpoints for click data.
 * Handles HTTP requests related to click tracking and analytics.
 * All endpoints require authentication except /clicks/total/public.
 *
 * GET /clicks
 * Returns all clicks as a list. Data is fetched from the service layer.
 * !WARNING: This endpoint may return a large amount of data if there are many clicks.
 * Use with caution in production environments. This should be replaced by a streaming
 * endpoint or paginated results in a real application. WARNING!
 *
 * GET /clicks/total
 * Returns the total count of all clicks in the database.
 *
 * GET /clicks/total/public
 * Returns the total count of all clicks. Public endpoint (no authentication required).
 *
 * GET /clicks/total/activity?shortUrl={optional}
 * Returns aggregated click counts per hour for the last 24 hours.
 * If shortUrl parameter is provided, returns activity only for that URL.
 * Response: Map<Integer, Integer> where key is hour (0-23), value is click count.
 * */

>>>>>>> e97a7b8 (New database, better clicks)
@Tag(name = "Clicks", description = "Handle clicks")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class ClicksController {

    private final ClicksService clicksService;

    @GetMapping("/clicks")
    @Operation(summary = "Get all clicks")
    public List<Clicks> getAllClicks() {
<<<<<<< HEAD
<<<<<<< HEAD
<<<<<<< HEAD
        return clicksService.getAllClicks();
=======
        return clicksService.getAllClicks().toList();
>>>>>>> e97a7b8 (New database, better clicks)
=======
        return clicksService.streamAllClicks().toList();
>>>>>>> 1e86aba (Functional with new features)
=======
        try (Stream<Clicks> s = clicksService.streamAllClicks()) {
            return s.toList();
        }
>>>>>>> 293e05d (FULLY FUNCTIONAL USERNAMESPACES AND NAME CHANGES)
    }

    @GetMapping("/clicks/total")
    @Operation(summary = "Get total click count")
    public long getTotalClicksCount() {
        return clicksService.getTotalClicksCount();
    }

    @GetMapping("/clicks/total/public")
    @Operation(summary = "Get total click count available for unauthenticated users")
    public long getTotalClicksCountPublic() {
        return clicksService.getTotalClicksCount();
    }

    @GetMapping("/clicks/total/activity")
    @Operation(summary = "Get total clicks count for every of last 24 hours, or the same thing only for given shortUrl")
    public Map<Integer, Integer> getLastDayActivity(
        @RequestParam(value = "shortUrl", required = false) String shortUrl 
    ) {
        return clicksService.getLastDayActivity(shortUrl);
    }
    
}
