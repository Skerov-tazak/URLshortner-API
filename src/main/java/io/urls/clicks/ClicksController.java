package io.urls.clicks;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;

@Tag(name = "Clicks", description = "Handle clicks")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class ClicksController {

    private final ClicksService clicksService;

    @GetMapping("/clicks")
    @Operation(summary = "Get all clicks")
    public List<Clicks> getAllClicks() {
        return clicksService.getAllClicks();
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
