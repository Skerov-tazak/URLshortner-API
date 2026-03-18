package io.urls.links;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.urls.links.user.summary.LinkForSummary;
import io.urls.links.user.summary.UserLinksSummary;
import io.urls.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LinksController.class)
public class LinksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LinksService linksService;

    private Links link;
    private UserLinksSummary userLinksSummary;

    @BeforeEach
    void setUp() {
        link = Links.builder()
                .id(1)
                .userId(1)
                .shortUrl("abc12")
                .longUrl("https://example.com")
                .createdAt(LocalDateTime.now())
                .build();

        List<LinkForSummary> summaryLinks = Collections.singletonList(
                new LinkForSummary(1, "abc12", "https://example.com")
        );
        userLinksSummary = new UserLinksSummary(1, summaryLinks);
    }

    @Test
    @WithMockUser
    void getAllLinks_shouldReturnAllLinks() throws Exception {
        // Arrange
        when(linksService.streamAllLinks()).thenReturn(Stream.of(link));

        // Act & Assert
        mockMvc.perform(get("/links")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(link.getId())))
                .andExpect(jsonPath("$[0].shortUrl", is(link.getShortUrl())))
                .andExpect(jsonPath("$[0].longUrl", is(link.getLongUrl())));

        verify(linksService).streamAllLinks();
    }

    @Test
    @WithMockUser
    void getCurrentUserLinks_shouldReturnUserLinks() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("test@example.com");
            when(linksService.streamUsersLinks("test@example.com")).thenReturn(Stream.of(link));

            // Act & Assert
            mockMvc.perform(get("/current_user_links")
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id", is(link.getId())))
                    .andExpect(jsonPath("$[0].shortUrl", is(link.getShortUrl())));

            verify(linksService).streamUsersLinks("test@example.com");
        }
    }

    @Test
    @WithMockUser
    void getCurrentUserLinksSummary_shouldReturnSummary() throws Exception {
        // Arrange
        when(linksService.getCurrentUsersLinksSummary()).thenReturn(Optional.of(userLinksSummary));

        // Act & Assert
        mockMvc.perform(get("/current_user_links_summary")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is(userLinksSummary.getUserId())))
                .andExpect(jsonPath("$.links", hasSize(1)))
                .andExpect(jsonPath("$.links[0].shortUrl", is("abc12")));

        verify(linksService).getCurrentUsersLinksSummary();
    }

    @Test
    @WithMockUser
    void getCurrentUserLinksSummary_shouldThrowExceptionWhenNotFound() throws Exception {
        // Arrange
        when(linksService.getCurrentUsersLinksSummary()).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/current_user_links_summary")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(linksService).getCurrentUsersLinksSummary();
    }

    @Test
    @WithMockUser
    void getFilteredUserLinks_shouldReturnFilteredLinks() throws Exception {
        // Arrange
        String url = "example";
        String shortened = "abc";
        when(linksService.streamFilteredUserLinks(url, shortened)).thenReturn(Stream.of(link));

        // Act & Assert
        mockMvc.perform(get("/link/filter")
                .param("url", url)
                .param("shortened", shortened)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].shortUrl", is(link.getShortUrl())));

        verify(linksService).streamFilteredUserLinks(url, shortened);
    }

    @Test
    @WithMockUser
    void getUserLink_shouldReturnLongUrl() throws Exception {
        // Arrange
        String shortUrl = "abc12";
        String longUrl = "https://example.com";
        when(linksService.getUserLongUrlFromShort(shortUrl)).thenReturn(Optional.of(longUrl));

        // Act & Assert
        mockMvc.perform(get("/link")
                .param("url", shortUrl)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(longUrl));

        verify(linksService).getUserLongUrlFromShort(shortUrl);
    }

    @Test
    @WithMockUser
    void getUserLink_shouldThrowExceptionWhenNotFound() throws Exception {
        // Arrange
        String shortUrl = "abc12";
        when(linksService.getUserLongUrlFromShort(shortUrl)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/link")
                .param("url", shortUrl)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(linksService).getUserLongUrlFromShort(shortUrl);
    }

    @Test
    @WithMockUser
    void cleanupLinks_shouldReturnCount() throws Exception {
        // Arrange
        when(linksService.cleanupLinks()).thenReturn(5);

        // Act & Assert
        mockMvc.perform(delete("/cleanup_links")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));

        verify(linksService).cleanupLinks();
    }
}
