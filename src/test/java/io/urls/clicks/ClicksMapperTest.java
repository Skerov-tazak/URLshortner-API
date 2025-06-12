package io.urls.clicks;

import io.urls.model.tables.records.ClicksRecord;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ClicksMapperTest {

    @Test
    void fromRecord_shouldMapRecordToClicks() {
        // Arrange
        ClicksMapper clicksMapper = new ClicksMapper();
        ClicksRecord record = new ClicksRecord();
        int id = 1;
        String shortUrl = "abc12";
        LocalDateTime clickedAt = LocalDateTime.now();

        record.setId(id);
        record.setShortUrl(shortUrl);
        record.setClickedAt(clickedAt);

        // Act
        Clicks clicks = clicksMapper.fromRecord(record);

        // Assert
        assertEquals(id, clicks.getId());
        assertEquals(shortUrl, clicks.getShortUrl());
        assertEquals(clickedAt, clicks.getClickedAt());
    }
}
