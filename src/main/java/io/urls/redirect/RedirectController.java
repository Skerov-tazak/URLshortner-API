package io.urls.redirect;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;


@Tag(name = "Redirect", description = "Redirect to the long URL from the short URL")
@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final RedirectService redirectService;

    @GetMapping("/redirect/{*id}")
    @Operation(summary = "Redirect to the long URL from the short URL")
    public String getLongUrl(@PathVariable @Parameter(description = "Short URL") String id) {
        String finalId = id;
        if (id.startsWith("/")) {
            finalId = id.substring(1);
        }
        return redirectService.redirect(finalId);
    }

}
