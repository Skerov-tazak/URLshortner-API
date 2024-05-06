package io.urls.links;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import io.urls.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Links", description = "Handle links")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class LinksController {

    private final LinksService linksService;

    @GetMapping("/links")
    @Operation(summary = "Get all links")
    public List<Links> getAllLinks() {
        return linksService.getAllLinks();
    }

    @GetMapping("/user_link")
    @Operation(summary = "Get long url from short url, searching only the user's mappings.")
    public String getUserLink(
            @RequestParam(value = "url") String url
    ) {
        return linksService
                .getUserLongUrlFromShort(url)
                .orElseThrow(() -> new ResourceNotFoundException("User link not found."));
    }
}
