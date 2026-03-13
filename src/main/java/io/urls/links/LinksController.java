package io.urls.links;

import java.util.List;
import java.util.Map;
<<<<<<< HEAD
=======
import java.util.stream.Stream;
>>>>>>> e97a7b8 (New database, better clicks)

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.links.user.summary.UserLinksSummary;
import lombok.RequiredArgsConstructor;

import org.flywaydb.core.internal.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.urls.config.OpenApiConfig;
import io.urls.exception.ResourceNotFoundException;
import io.urls.utils.JwtUtils;
import io.urls.clicks.Clicks;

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

    /**
     * @return links of the user based on the current token
     */
    @GetMapping("/current_user_links")
    @Operation(summary = "Get all links of the current user")
    public List<Links> getCurrentUserLinks() {
        String email = JwtUtils.currentEmail();
        return getUsersLinks(email);
    }

    /**
     * @return links & details of the user based on the current token
     */
    @GetMapping("/current_user_links/stats")
    @Operation(summary = "Get all links of the current user with click statistics")
    public List<Links> getCurrentUserLinksWithStats() {
        String email = JwtUtils.currentEmail();
        // Call our new service method
        return linksService.getUsersLinksWithStats(email)
                .orElseThrow(() -> new ResourceNotFoundException("Could not retrieve links for user."));
    }

    /**
     * @return links of the user based on the current token
     */
    @GetMapping("/current_user_links_summary")
    @Operation(summary = "Get summary of all current user's links")
    public UserLinksSummary getCurrentUserLinksSummary() {
        return linksService.getCurrentUsersLinksSummary()
                .orElseThrow(() -> new ResourceNotFoundException("User is not registered."));
    }

    @GetMapping("/link/filter")
    @Operation(summary = "Get user's own links with filter")
    public List<Links> getFilteredUserLinks(
            @RequestParam(value = "url", required = false) String url,
            @RequestParam(value = "shortened", required = false) String shortened) {
        return linksService.getFilteredUserLinks(url, shortened);
    }

    @PostMapping("/link")
    @Operation(summary = "Submit a URL to the database, and get a short string")
    public String submitUrl(
            @RequestParam(value = "url") String url
    ) {
        synchronized (this) {
            return linksService.getUserShortUrlFromLong(url)
                    .orElseGet(() -> linksService.insertLink(url));
        }
    }

    @GetMapping("/link")
    @Operation(summary = "Get long url from short url, searching only the user's mappings")
    public String getUserLink(
            @RequestParam(value = "url") String url
    ) {
        return linksService
                .getUserLongUrlFromShort(url)
                .orElseThrow(() -> new ResourceNotFoundException("User link not found."));
    }

    @GetMapping("/users_links")
    @Operation(summary = "Get long url from short url, searching only the user's mappings")
    public List<Links> getUsersLinks(
            @RequestParam(value = "email") String email
    ) {
        return linksService
                .getUsersLinks(email)
                .orElseThrow(() -> new ResourceNotFoundException("User link not found."));
    }

    @DeleteMapping("/link")
    @Operation(summary = "Delete a logged-in user's link from the database by providing its corresponding short link")
    public ResponseEntity<String> deleteUserLink(
            @RequestParam(value = "url") String url
    ) {
        boolean deleted = linksService.deleteUserLink(url);

        if (deleted) {
            return new ResponseEntity<>("Link deleted.", HttpStatus.OK);
        } else {
            throw new ResourceNotFoundException("Link not found.");
        }
    }

    @PutMapping("/link")
    @Operation(summary = "Submit a new short string to the db and set it as a new shortened link if possible")
    public boolean changeUrl(
            @RequestParam(value = "shortened") String shortened,
            @RequestParam(value = "wanted") String wanted
    ) {
        synchronized (this) {
            return linksService.changeShortUrl(shortened, wanted);
        }
    }

    @PostMapping("/short_link")
    @Operation(summary = "Submit an original URL and shortened URL to the database with overwrite flag.")
    public String submitOwnUrl(
            @RequestParam(value = "url") String url,
            @RequestParam(value = "shortened") String shortened,
            @RequestParam(defaultValue = "false") boolean overwrite
    ) {
        return linksService.insertShortLink(url, shortened, overwrite);
    }

    @GetMapping("/users_links/clicks")
    @Operation(summary = "Get all links and their clicks for a user")
    public Map<String, Pair<Links, List<Clicks>>> getAllLinksAndClicksForUser() {
        return linksService
                .getUsersLinksAndClicks()
                .orElseThrow(() -> new ResourceNotFoundException("User link not found."));
    }

    @DeleteMapping("/cleanup_links")
    @Operation(summary = "Delete a logged-in user's links with zero clicks.")
    public ResponseEntity<Integer> cleanupLinks() {
        int count = linksService.cleanupLinks();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @GetMapping("/link/stats")
    @Operation(summary = "Get statistics for a given short link")
    public LinkStatsDto getLinkStats(@RequestParam String shortUrl) {
        return linksService.getLinkStats(shortUrl)
            .orElseThrow(() -> new ResourceNotFoundException("Link not found."));
    }

}
