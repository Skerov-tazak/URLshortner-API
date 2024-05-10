package io.urls.redirect;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.exception.ResourceNotFoundException;
import io.urls.links.LinksService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Redirect", description = "Handle redirect")
@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final LinksService linksService;

    @GetMapping("/redirect/{id}")
    @Operation(summary = "Retrieve long url from short url in order to redirect")
    public String getUserLink(@PathVariable String id) {
        return linksService
                .getLongUrlForRedirect(id)
                .orElse("");
    }

}
