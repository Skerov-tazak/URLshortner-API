package io.urls.links;

import io.urls.clicks.ClicksService;
import io.urls.exception.InvalidRequestParamException;
import io.urls.links.user.summary.LinkForSummary;
import io.urls.links.user.summary.UserLinksSummary;
import io.urls.model.tables.records.LinksRecord;
import io.urls.users.UsersComponent;
import io.urls.users.UsersService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LinksServiceTest {

    @Mock
    private LinksComponent linksComponent;

    @Mock
    private LinksMapper linksMapper;

    @Mock
    private UsersService usersService;

    @Mock
    private UsersComponent usersComponent;

    @Mock
    private ClicksService clicksService;

    @InjectMocks
    private LinksService linksService;

    private LinksRecord linksRecord;
    private Links links;
    private LinkForSummary linkForSummary;
    private io.urls.users.Users user;

    @BeforeEach
    void setUp() {
        linksRecord = new LinksRecord();
        linksRecord.setId(1);
        linksRecord.setUserId(1);
        linksRecord.setShortUrl("abc12");
        linksRecord.setLongUrl("https://example.com");
        linksRecord.setCreatedAt(LocalDateTime.now());

        links = Links.builder()
                .id(1)
                .userId(1)
                .shortUrl("abc12")
                .longUrl("https://example.com")
                .createdAt(LocalDateTime.now())
                .build();

        linkForSummary = new LinkForSummary(1, "abc12", "https://example.com");

        user = io.urls.users.Users.builder()
                .id(1)
                .email("test@example.com")
                .preferredUsername("testuser")
                .build();
    }

    @Test
    void getLongUrlFromShort_shouldReturnLongUrl() {
        // Arrange
        when(linksComponent.getLongUrlFromShort("abc12")).thenReturn(Optional.of(linksRecord));
        when(linksMapper.longUrlFromRecord(linksRecord)).thenReturn("https://example.com");

        // Act
        Optional<String> result = linksService.getLongUrlFromShort("abc12");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("https://example.com", result.get());
        verify(linksComponent).getLongUrlFromShort("abc12");
        verify(linksMapper).longUrlFromRecord(linksRecord);
    }

    @Test
    void getAllLinks_shouldReturnAllLinks() {
        // Arrange
        when(linksComponent.getAllLinks()).thenReturn(Collections.singletonList(linksRecord));
        when(linksMapper.fromRecord(linksRecord)).thenReturn(links);

        // Act
        List<Links> result = linksService.getAllLinks();

        // Assert
        assertEquals(1, result.size());
        assertEquals(links, result.get(0));
        verify(linksComponent).getAllLinks();
        verify(linksMapper).fromRecord(linksRecord);
    }

    @Test
    void insertShortLink_shouldThrowExceptionWhenUrlIsInvalid() {
        // Act & Assert
        assertThrows(InvalidRequestParamException.class, () ->
            linksService.insertShortLink("invalid-url", "abc12", false)
        );
    }

    @Test
    void insertLink_shouldGenerateShortUrl() {
        try (MockedStatic<io.urls.utils.JwtUtils> jwtUtils = Mockito.mockStatic(io.urls.utils.JwtUtils.class)) {
            // Arrange
            jwtUtils.when(io.urls.utils.JwtUtils::currentEmail).thenReturn("test@example.com");
            when(usersService.getOrCreateUser()).thenReturn(user);
            when(linksComponent.getLongUrlFromShort(anyString())).thenReturn(Optional.empty());
            when(linksComponent.putLink(anyString(), eq("https://example.com"), eq(1))).thenReturn(1);

            // Act
            String result = linksService.insertLink("https://example.com");

            // Assert
            assertNotNull(result);
            verify(linksComponent).putLink(anyString(), eq("https://example.com"), eq(1));
        }
    }

    @Test
    void getCurrentUsersLinksSummary_shouldReturnSummary() {
        try (MockedStatic<io.urls.utils.JwtUtils> jwtUtils = Mockito.mockStatic(io.urls.utils.JwtUtils.class)) {
            // Arrange
            jwtUtils.when(io.urls.utils.JwtUtils::currentEmail).thenReturn("test@example.com");
            when(usersService.getOrCreateUser()).thenReturn(user);
            when(linksComponent.getAllUsersLinks(1)).thenReturn(Collections.singletonList(linksRecord));
            when(linksMapper.fromRecordForSummary(linksRecord)).thenReturn(linkForSummary);

            // Act
            Optional<UserLinksSummary> result = linksService.getCurrentUsersLinksSummary();

            // Assert
            assertTrue(result.isPresent());
            assertEquals(1, result.get().getUserId());
            assertEquals(1, result.get().getLinks().size());
            assertEquals(linkForSummary, result.get().getLinks().get(0));
            verify(usersService).getOrCreateUser();
            verify(linksComponent).getAllUsersLinks(1);
            verify(linksMapper).fromRecordForSummary(linksRecord);
        }
    }

    @Test
    void deleteUserLink_shouldReturnTrueWhenDeleted() {
        try (MockedStatic<io.urls.utils.JwtUtils> jwtUtils = Mockito.mockStatic(io.urls.utils.JwtUtils.class)) {
            // Arrange
            jwtUtils.when(io.urls.utils.JwtUtils::currentEmail).thenReturn("test@example.com");
            when(usersService.readUserByEmail("test@example.com")).thenReturn(user);
            when(linksComponent.deleteUserLink("abc12", 1)).thenReturn(1);

            // Act
            boolean result = linksService.deleteUserLink("abc12");

            // Assert
            assertTrue(result);
            verify(usersService).readUserByEmail("test@example.com");
            verify(linksComponent).deleteUserLink("abc12", 1);
        }
    }

    @Test
    void cleanupLinks_shouldReturnNumberOfDeletedLinks() {
        try (MockedStatic<io.urls.utils.JwtUtils> jwtUtils = Mockito.mockStatic(io.urls.utils.JwtUtils.class)) {
            // Arrange
            jwtUtils.when(io.urls.utils.JwtUtils::currentEmail).thenReturn("test@example.com");
            when(usersService.readUserByEmail("test@example.com")).thenReturn(user);
            when(linksComponent.deleteUserLinksWithZeroClicks(1)).thenReturn(3);

            // Act
            int result = linksService.cleanupLinks();

            // Assert
            assertEquals(3, result);
            verify(usersService).readUserByEmail("test@example.com");
            verify(linksComponent).deleteUserLinksWithZeroClicks(1);
        }
    }
}
