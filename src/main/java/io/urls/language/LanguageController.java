package io.urls.language;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Language", description = "Handle languages")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class LanguageController {

    private final LanguageService languageService;

    @GetMapping("/language")
    @Operation(summary = "Language list")
    public List<Language> queryForLanguage() {
        return languageService.listAllLanguages();
    }

}
