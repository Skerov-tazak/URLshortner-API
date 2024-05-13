package io.urls.clicks;

import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClicksMapper {

    public Clicks fromRecord(ClicksRecord record) {
        return Clicks
                .builder()
                .id(record.getId())
                .shortUrl(record.getShortUrl())
                .clickedAt(record.getClickedAt())
                .build();
    }
}
