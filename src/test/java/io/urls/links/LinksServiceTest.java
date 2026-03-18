package io.urls.links;

import io.urls.clicks.ClicksService;
import io.urls.exception.InvalidRequestParamException;
import io.urls.links.user.summary.LinkForSummary;
import io.urls.links.user.summary.UserLinksSummary;
import io.urls.model.enums.LinkType;
import io.urls.model.tables.records.LinksRecord;
import io.urls.users.Users;
import io.urls.users.UsersComponent;
import io.urls.users.UsersService;
import io.urls.utils.JwtUtils;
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
import java.util.stream.Stream;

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

    @Mock
    private LinksRandomGenerator randoGenerator;

    @InjectMocks
    private LinksService linksService;

    private LinksRecord linksRecord;
    private Links link;
    private LinkForSummary linkForSummary;
    private Users user;

    @BeforeEach
    void setUp() {
        linksRecord = new LinksRecord();
        linksRecord.setId(1);
        linksRecord.setUserId(1);
        linksRecord.setShortUrl("abc12");
        linksRecord.setLongUrl("https://example.com");
        linksRecord.setCreatedAt(LocalDateTime.now());

        link = Links.builder()
                .id(1)
                .userId(1)
                .shortUrl("abc12")
                .longUrl("https://example.com")
                .createdAt(LocalDateTime.now())
                .build();

        linkForSummary = new LinkForSummary(1, "abc12", "https://example.com");

        user = Users.builder()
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
    void streamAllLinks_shouldReturnStreamOfAllLinks() {
        // Arrange
        when(linksComponent.streamAllLinks()).thenReturn(Stream.of(linksRecord));
        when(linksMapper.fromRecord(linksRecord)).thenReturn(link);

        // Act
        Stream<Links> resultStream = linksService.streamAllLinks();
        List<Links> result = resultStream.toList();

        // Assert
        assertEquals(1, result.size());
        assertEquals(link, result.get(0));
        verify(linksComponent).streamAllLinks();
        verify(linksMapper).fromRecord(linksRecord);
    }

    @Test
    void insertShortLink_shouldThrowExceptionWhenUrlIsInvalid() {
        // Act & Assert
        assertThrows(InvalidRequestParamException.class, () ->
            linksService.insertShortLink("invalid-url", "abc12", false, LinkType.custom)
        );
    }

    @Test
    void shortenLongLinkAndInsert_shouldGenerateShortUrl() {
        // Arrange
        when(usersService.getOrCreateUser()).thenReturn(user);
        when(randoGenerator.generateRandomShortURL()).thenReturn("rand1");
        when(linksComponent.getLongUrlFromShort(anyString())).thenReturn(Optional.empty());
        when(linksComponent.putLink(anyString(), eq("https://example.com"), eq(1), eq(LinkType.random))).thenReturn(1);

        // Act
        String result = linksService.shortenLongLinkAndInsert("https://example.com");

        // Assert
        assertNotNull(result);
        verify(linksComponent).putLink(anyString(), eq("https://example.com"), eq(1), eq(LinkType.random));
    }

    @Test
    void getCurrentUsersLinksSummary_shouldReturnSummary() {
        // Arrange
        when(usersService.getOrCreateUser()).thenReturn(user);
        when(linksComponent.streamAllUsersLinks(1)).thenReturn(Stream.of(linksRecord));
        when(linksMapper.fromRecordForSummary(linksRecord)).thenReturn(linkForSummary);

        // Act
        Optional<UserLinksSummary> result = linksService.getCurrentUsersLinksSummary();

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getUserId());
        assertEquals(1, result.get().getLinks().size());
        assertEquals(linkForSummary, result.get().getLinks().get(0));
        verify(usersService).getOrCreateUser();
        verify(linksComponent).streamAllUsersLinks(1);
        verify(linksMapper).fromRecordForSummary(linksRecord);
    }

    @Test
    void deleteUserLink_shouldReturnTrueWhenDeleted() {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("test@example.com");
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
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("test@example.com");
            when(usersService.readUserByEmail("test@example.com")).thenReturn(user);
            
            LinksRecord r1 = new LinksRecord();
            r1.setShortUrl("short1");
            LinksRecord r2 = new LinksRecord();
            r2.setShortUrl("short2");
            
            when(linksComponent.deleteUserLinksWithZeroClicks(1)).thenReturn(Stream.of(r1, r2));

            // Act
            int result = linksService.cleanupLinks();

            // Assert
            assertEquals(2, result);
            verify(usersService).readUserByEmail("test@example.com");
            verify(linksComponent).deleteUserLinksWithZeroClicks(1);
        }
    }

    @Test
    void changeShortUrl_shouldPrependUsername() {
        // Arrange
        Users potatoUser = Users.builder()
                .id(2)
                .email("potato@example.com")
                .preferredUsername("potato")
                .build();

        when(usersService.getOrCreateUser()).thenReturn(potatoUser);

        LinksRecord existingRecord = new LinksRecord();
        existingRecord.setId(10);
        existingRecord.setUserId(2);
        existingRecord.setShortUrl("old-link");
        existingRecord.setLongUrl("https://example.com");

        // Mock finding the original link
        when(linksComponent.getLinksByUserAndShortUrl(2, "old-link")).thenReturn(existingRecord);

        // Mock checking if the NEW link exists (it shouldn't)
        when(linksComponent.getLinksByUserAndShortUrl(2, "potato/fries")).thenThrow(new IndexOutOfBoundsException());

        // Mock deletion of old and creation of new
        when(linksComponent.deleteLink(10)).thenReturn(1);
        when(linksComponent.putLink("potato/fries", "https://example.com", 2, LinkType.custom)).thenReturn(1);

        // Act
        boolean result = linksService.changeShortUrl("old-link", "fries");

        // Assert
        assertTrue(result);
        verify(linksComponent).putLink("potato/fries", "https://example.com", 2, LinkType.custom);
    }
}
