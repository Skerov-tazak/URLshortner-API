package io.urls.links;

import io.urls.links.user.summary.LinkForSummary;
import io.urls.model.tables.records.LinksRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LinksMapperTest {

    private LinksMapper linksMapper;
    private LinksRecord record;
    private LocalDateTime createdAt;

    @BeforeEach
    void setUp() {
        linksMapper = new LinksMapper();
        createdAt = LocalDateTime.now();

        record = new LinksRecord();
        record.setId(1);
        record.setUserId(2);
        record.setShortUrl("abc12");
        record.setLongUrl("https://example.com");
        record.setCreatedAt(createdAt);
    }

    @Test
    void fromRecord_shouldMapRecordToLinks() {
        // Act
        Links links = linksMapper.fromRecord(record);

        // Assert
        assertEquals(1, links.getId());
        assertEquals(2, links.getUserId());
        assertEquals("abc12", links.getShortUrl());
        assertEquals("https://example.com", links.getLongUrl());
        assertEquals(createdAt, links.getCreatedAt());
    }

    @Test
    void fromRecordForSummary_shouldMapRecordToLinkForSummary() {
        // Act
        LinkForSummary summary = linksMapper.fromRecordForSummary(record);

        // Assert
        assertEquals(1, summary.getId());
        assertEquals("abc12", summary.getShortUrl());
        assertEquals("https://example.com", summary.getLongUrl());
    }

    @Test
    void longUrlFromRecord_shouldReturnLongUrl() {
        // Act
        String longUrl = linksMapper.longUrlFromRecord(record);

        // Assert
        assertEquals("https://example.com", longUrl);
    }

    @Test
    void shortUrlFromRecord_shouldReturnShortUrl() {
        // Act
        String shortUrl = linksMapper.shortUrlFromRecord(record);

        // Assert
        assertEquals("abc12", shortUrl);
    }
}
