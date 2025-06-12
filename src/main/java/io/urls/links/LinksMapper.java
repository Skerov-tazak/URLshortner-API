package io.urls.links;

import io.urls.links.user.summary.LinkForSummary;
import io.urls.model.tables.records.LinksRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.Record; // <-- NEW IMPORT
import org.springframework.stereotype.Component;

import java.time.LocalDateTime; //

@Component
@RequiredArgsConstructor
public class LinksMapper {

    public Links fromRecordWithStats(Record record) {
        return Links.builder()
                .id(record.get("id", Integer.class))
                .userId(record.get("user_id", Integer.class))
                .longUrl(record.get("long_url", String.class))
                .shortUrl(record.get("short_url", String.class))
                .createdAt(record.get("created_at", LocalDateTime.class))
                .clicks(record.get("clicks", Long.class)) // Get the aggregated click count
                .lastClickedAt(record.get("lastClickedAt", LocalDateTime.class)) // Get the max click date
                .build();
    }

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

    public LinkForSummary fromRecordForSummary(LinksRecord record) {
        return new LinkForSummary(
                record.getId(),
                record.getShortUrl(),
                record.getLongUrl()
        );
    }

    public String longUrlFromRecord(LinksRecord record) {
        return record.getLongUrl();
    }

    public String shortUrlFromRecord(LinksRecord record) {
        return record.getShortUrl();
    }
}
