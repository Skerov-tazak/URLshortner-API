package io.urls.redirect;

import io.urls.DbContextInitializer;
import io.urls.links.LinksService;
import io.urls.model.enums.LinkType;
import io.urls.utils.JwtUtils;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = {DbContextInitializer.class})
public class RedirectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LinksService linksService;

    @Test
    @WithMockUser
    public void redirect_withSlashInId_shouldWorkCorrectly() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange - satisfy all NOT NULL constraints in the users table
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("potato@example.com");
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("Potato");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("Fries");
            jwtUtils.when(JwtUtils::currentName).thenReturn("Potato Fries");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("potato");

            String longUrl = "https://www.google.com";
            String customShortUrl = "potato/fries" + System.nanoTime();
            
            // Insert the link manually through service
            String insertedUrl = linksService.insertShortLink(longUrl, customShortUrl, true, LinkType.custom);
            System.out.println("INSERTED URL: " + insertedUrl);

            // Verify service layer directly
            Optional<String> retrieved = linksService.getLongUrlFromShort(customShortUrl);
            assertTrue(retrieved.isPresent(), "Service should find the link");
            assertEquals(longUrl, retrieved.get());

            // Act & Assert
            // The endpoint is /redirect/{*id}
            this.mockMvc.perform(get("/redirect/" + customShortUrl))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().string(longUrl));
        }
    }

    @Test
    @WithMockUser
    public void redirect_withDeeplyNestedPath_shouldPreserveAllSegments() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("admin@example.com");
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("Admin");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("User");
            jwtUtils.when(JwtUtils::currentName).thenReturn("Admin User");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("admin");

            String longUrl = "https://deep.link.com";
            String deepShortUrl = "admin/very/deep/path" + System.nanoTime();
            
            linksService.insertShortLink(longUrl, deepShortUrl, true, LinkType.custom);

            // This will capture "/admin/very/deep/path" in the controller
            this.mockMvc.perform(get("/redirect/" + deepShortUrl))
                    .andExpect(status().isOk())
                    .andExpect(content().string(longUrl));
        }
    }

    @Test
    @WithMockUser
    public void redirect_withoutSlashInId_shouldWorkCorrectly() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("user@example.com");
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("User");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("Name");
            jwtUtils.when(JwtUtils::currentName).thenReturn("User Name");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("user");

            String longUrl = "https://simple.link.com";
            String simpleShortUrl = "abc" + System.nanoTime(); // No slash here
            
            // Insert as random link so no username is prepended
            linksService.insertShortLink(longUrl, simpleShortUrl, true, LinkType.random);

            // This will capture "/abc12" in the controller
            this.mockMvc.perform(get("/redirect/" + simpleShortUrl))
                    .andExpect(status().isOk())
                    .andExpect(content().string(longUrl));
        }
    }

    @Test
    @WithMockUser
    public void redirect_withTrailingSlash_shouldWorkCorrectly() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("user2@example.com");
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("User");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("Two");
            jwtUtils.when(JwtUtils::currentName).thenReturn("User Two");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("user2");

            String longUrl = "https://trailing-slash.com";
            String shortUrlWithTrailingSlash = "user2/path/" + System.nanoTime() + "/";

            linksService.insertShortLink(longUrl, shortUrlWithTrailingSlash, true, LinkType.custom);

            // MockMvc might behave differently than a real server regarding trailing slashes
            this.mockMvc.perform(get("/redirect/" + shortUrlWithTrailingSlash))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().string(longUrl));
        }
    }
}

