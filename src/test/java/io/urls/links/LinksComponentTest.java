package io.urls.links;

import io.urls.model.enums.LinkType;
import io.urls.model.tables.records.LinksRecord;
import org.jooq.DSLContext;
import org.jooq.Result;
import org.jooq.SelectConditionStep;
import org.jooq.SelectWhereStep;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LinksComponentTest {

    @Mock
    private DSLContext create;

    @Mock
    private SelectWhereStep<LinksRecord> selectWhereStep;

    @Mock
    private SelectConditionStep<LinksRecord> selectConditionStep;

    @Mock
    private Result<LinksRecord> result;

    @InjectMocks
    private LinksComponent linksComponent;

    private LinksRecord linksRecord;
    private String shortUrl = "abc12";
    private String longUrl = "https://example.com";
    private int userId = 1;

    @BeforeEach
    void setUp() {
        linksRecord = new LinksRecord();
        linksRecord.setId(1);
        linksRecord.setUserId(userId);
        linksRecord.setShortUrl(shortUrl);
        linksRecord.setLongUrl(longUrl);
        linksRecord.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void getLongUrlFromShort_shouldReturnOptionalRecord() {
        // Arrange
        when(create.selectFrom(io.urls.model.tables.Links.LINKS)).thenReturn(selectWhereStep);
        when(selectWhereStep.where(io.urls.model.tables.Links.LINKS.SHORT_URL.eq(shortUrl))).thenReturn(selectConditionStep);
        when(selectConditionStep.fetchOptional()).thenReturn(Optional.of(linksRecord));

        // Act
        Optional<LinksRecord> result = linksComponent.getLongUrlFromShort(shortUrl);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(linksRecord, result.get());
        verify(create).selectFrom(io.urls.model.tables.Links.LINKS);
        verify(selectWhereStep).where(io.urls.model.tables.Links.LINKS.SHORT_URL.eq(shortUrl));
    }

    @Test
    void streamAllLinks_shouldReturnStreamOfAllLinks() {
        // Arrange
        when(create.selectFrom(io.urls.model.tables.Links.LINKS)).thenReturn(selectWhereStep);
        when(selectWhereStep.fetch()).thenReturn(result);
        when(result.sortAsc(io.urls.model.tables.Links.LINKS.ID)).thenReturn(result);
        when(result.stream()).thenReturn(List.of(linksRecord).stream());

        // Act
        Stream<LinksRecord> stream = linksComponent.streamAllLinks();
        List<LinksRecord> records = stream.toList();

        // Assert
        assertEquals(1, records.size());
        assertEquals(linksRecord, records.get(0));
        verify(create).selectFrom(io.urls.model.tables.Links.LINKS);
    }

    @Test
    void getLinksByUserAndShortUrl_shouldReturnRecord() {
        // Arrange
        when(create.selectFrom(io.urls.model.tables.Links.LINKS)).thenReturn(selectWhereStep);
        when(selectWhereStep.where(io.urls.model.tables.Links.LINKS.USER_ID.eq(userId))).thenReturn(selectConditionStep);
        when(selectConditionStep.and(io.urls.model.tables.Links.LINKS.SHORT_URL.eq(shortUrl))).thenReturn(selectConditionStep);
        when(selectConditionStep.fetch()).thenReturn(result);
        when(result.sortAsc(io.urls.model.tables.Links.LINKS.ID)).thenReturn(result);
        when(result.stream()).thenReturn(List.of(linksRecord).stream());

        // Act
        LinksRecord record = linksComponent.getLinksByUserAndShortUrl(userId, shortUrl);

        // Assert
        assertEquals(linksRecord, record);
        verify(create).selectFrom(io.urls.model.tables.Links.LINKS);
        verify(selectWhereStep).where(io.urls.model.tables.Links.LINKS.USER_ID.eq(userId));
    }

    @Test
    void deleteLink_shouldDeleteAndReturnRowCount() {
        // Arrange
        int linkId = 1;
        org.jooq.DeleteUsingStep<LinksRecord> deleteUsingStep = mock(org.jooq.DeleteUsingStep.class);
        org.jooq.DeleteConditionStep<LinksRecord> deleteConditionStep = mock(org.jooq.DeleteConditionStep.class);

        when(create.deleteFrom(io.urls.model.tables.Links.LINKS)).thenReturn(deleteUsingStep);
        when(deleteUsingStep.where(io.urls.model.tables.Links.LINKS.ID.eq(linkId))).thenReturn(deleteConditionStep);
        when(deleteConditionStep.execute()).thenReturn(1);

        // Act
        int rowsAffected = linksComponent.deleteLink(linkId);

        // Assert
        assertEquals(1, rowsAffected);
        verify(create).deleteFrom(io.urls.model.tables.Links.LINKS);
        verify(deleteUsingStep).where(io.urls.model.tables.Links.LINKS.ID.eq(linkId));
    }

    @Test
    void putLink_shouldInsertAndReturnRowCount() {
        // Arrange
        org.jooq.InsertSetStep<LinksRecord> insertSetStep = mock(org.jooq.InsertSetStep.class);
        org.jooq.InsertSetMoreStep<LinksRecord> insertSetMoreStep = mock(org.jooq.InsertSetMoreStep.class);

        when(create.insertInto(io.urls.model.tables.Links.LINKS)).thenReturn(insertSetStep);
        when(insertSetStep.set(eq(io.urls.model.tables.Links.LINKS.SHORT_URL), eq(shortUrl))).thenReturn(insertSetMoreStep);
        when(insertSetMoreStep.set(eq(io.urls.model.tables.Links.LINKS.LONG_URL), eq(longUrl))).thenReturn(insertSetMoreStep);
        when(insertSetMoreStep.set(eq(io.urls.model.tables.Links.LINKS.USER_ID), eq(userId))).thenReturn(insertSetMoreStep);
        when(insertSetMoreStep.set(eq(io.urls.model.tables.Links.LINKS.STATUS), eq(LinkType.random))).thenReturn(insertSetMoreStep);
        when(insertSetMoreStep.execute()).thenReturn(1);

        // Act
        int rowsAffected = linksComponent.putLink(shortUrl, longUrl, userId, LinkType.random);

        // Assert
        assertEquals(1, rowsAffected);
        verify(create).insertInto(io.urls.model.tables.Links.LINKS);
    }

    @Test
    void getUserLongUrlFromShort_shouldReturnOptionalRecord() {
        // Arrange
        when(create.selectFrom(io.urls.model.tables.Links.LINKS)).thenReturn(selectWhereStep);
        when(selectWhereStep.where(io.urls.model.tables.Links.LINKS.SHORT_URL.eq(shortUrl))).thenReturn(selectConditionStep);
        when(selectConditionStep.and(io.urls.model.tables.Links.LINKS.USER_ID.eq(userId))).thenReturn(selectConditionStep);
        when(selectConditionStep.fetchOptional()).thenReturn(Optional.of(linksRecord));

        // Act
        Optional<LinksRecord> result = linksComponent.getUserLongUrlFromShort(shortUrl, userId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(linksRecord, result.get());
        verify(create).selectFrom(io.urls.model.tables.Links.LINKS);
    }

    @Test
    void streamAllUsersLinks_shouldReturnStreamOfUserLinks() {
        // Arrange
        when(create.selectFrom(io.urls.model.tables.Links.LINKS)).thenReturn(selectWhereStep);
        when(selectWhereStep.where(io.urls.model.tables.Links.LINKS.USER_ID.eq(userId))).thenReturn(selectConditionStep);
        when(selectConditionStep.fetch()).thenReturn(result);
        when(result.stream()).thenReturn(List.of(linksRecord).stream());

        // Act
        Stream<LinksRecord> stream = linksComponent.streamAllUsersLinks(userId);
        List<LinksRecord> records = stream.toList();

        // Assert
        assertEquals(1, records.size());
        assertEquals(linksRecord, records.get(0));
        verify(create).selectFrom(io.urls.model.tables.Links.LINKS);
    }

    @Test
    void deleteUserLink_shouldDeleteAndReturnRowCount() {
        // Arrange
        org.jooq.DeleteUsingStep<LinksRecord> deleteUsingStep = mock(org.jooq.DeleteUsingStep.class);
        org.jooq.DeleteConditionStep<LinksRecord> deleteConditionStep1 = mock(org.jooq.DeleteConditionStep.class);
        org.jooq.DeleteConditionStep<LinksRecord> deleteConditionStep2 = mock(org.jooq.DeleteConditionStep.class);

        when(create.deleteFrom(io.urls.model.tables.Links.LINKS)).thenReturn(deleteUsingStep);
        when(deleteUsingStep.where(io.urls.model.tables.Links.LINKS.SHORT_URL.eq(shortUrl))).thenReturn(deleteConditionStep1);
        when(deleteConditionStep1.and(io.urls.model.tables.Links.LINKS.USER_ID.eq(userId))).thenReturn(deleteConditionStep2);
        when(deleteConditionStep2.execute()).thenReturn(1);

        // Act
        int rowsAffected = linksComponent.deleteUserLink(shortUrl, userId);

        // Assert
        assertEquals(1, rowsAffected);
        verify(create).deleteFrom(io.urls.model.tables.Links.LINKS);
    }

    @Test
    void deleteUserLinksWithZeroClicks_shouldReturnStreamOfDeletedRecords() {
        // Arrange
        org.jooq.DeleteUsingStep<LinksRecord> deleteUsingStep = mock(org.jooq.DeleteUsingStep.class);
        org.jooq.DeleteConditionStep<LinksRecord> deleteConditionStep = mock(org.jooq.DeleteConditionStep.class);
        org.jooq.DeleteResultStep<LinksRecord> deleteResultStep = mock(org.jooq.DeleteResultStep.class);

        // Mock for the inner SELECT used in whereNotExists
        SelectWhereStep<io.urls.model.tables.records.ClicksRecord> selectWhereStepClicks = mock(SelectWhereStep.class);
        SelectConditionStep<io.urls.model.tables.records.ClicksRecord> selectConditionStepClicks = mock(SelectConditionStep.class);

        when(create.selectFrom(io.urls.model.tables.Clicks.CLICKS)).thenReturn(selectWhereStepClicks);
        when(selectWhereStepClicks.where(any(org.jooq.Condition.class))).thenReturn(selectConditionStepClicks);

        when(create.deleteFrom(io.urls.model.tables.Links.LINKS)).thenReturn(deleteUsingStep);
        when(deleteUsingStep.whereNotExists(any(org.jooq.Select.class))).thenReturn(deleteConditionStep);
        when(deleteConditionStep.and(io.urls.model.tables.Links.LINKS.USER_ID.eq(userId))).thenReturn(deleteConditionStep);
        when(deleteConditionStep.returning()).thenReturn(deleteResultStep);
        when(deleteResultStep.fetch()).thenReturn(result);
        when(result.stream()).thenReturn(Stream.of(linksRecord));

        // Act
        Stream<LinksRecord> deletedStream = linksComponent.deleteUserLinksWithZeroClicks(userId);
        List<LinksRecord> deletedList = deletedStream.toList();

        // Assert
        assertEquals(1, deletedList.size());
        assertEquals(linksRecord, deletedList.get(0));
        verify(create).deleteFrom(io.urls.model.tables.Links.LINKS);
        verify(deleteConditionStep).returning();
    }
}
