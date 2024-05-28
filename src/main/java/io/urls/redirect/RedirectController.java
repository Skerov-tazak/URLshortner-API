package io.urls.redirect;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.links.LinksService;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Redirect", description = "Redirect to the long URL from the short URL")
@RestController
public class RedirectController {

    private final LinksService linksService;

    @Autowired
    public RedirectController(LinksService linksService) {
        this.linksService = linksService;
    }

    @GetMapping("/redirect/{id}")
    @Operation(summary = "Redirect to the long URL from the short URL")
    public Optional<String> getLongUrl(@PathVariable @Parameter(description = "Short URL") String id) {
        return linksService.getLongUrlFromShort(id);
    }
}