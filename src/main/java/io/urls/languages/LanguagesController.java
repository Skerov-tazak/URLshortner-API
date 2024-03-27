package io.urls.languages;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Languages", description = "Handle languages")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class LanguagesController {

    private final LanguagesService languagesService;

    @GetMapping("/languages")
    @Operation(summary = "Languages list")
    public List<Languages> queryForLanguages() {
        return languagesService.listAllLanguages();
    }

}
