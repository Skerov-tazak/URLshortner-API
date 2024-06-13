package io.urls.links;

import io.urls.model.tables.records.LinksRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LinksMapper {
    public Links fromRecord(LinksRecord record) {

        return Links
                .builder()
                .userId(record.getUserId())
                .id(record.getId())
                .longUrl(record.getLongUrl())
                .shortUrl(record.getShortUrl())
                .createdAt(record.getCreatedAt())
                .build();
    }

    public String longUrlFromRecord(LinksRecord record) {
        return record.getLongUrl();
    }

    public String shortUrlFromRecord(LinksRecord record) {
        return record.getShortUrl();
    }
}
