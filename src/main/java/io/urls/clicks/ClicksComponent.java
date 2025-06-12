package io.urls.clicks;

import io.urls.model.tables.Clicks;
import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ClicksComponent {

    private final DSLContext dslContext;

    public List<ClicksRecord> getAllClicks() {
        return dslContext
            .selectFrom(Clicks.CLICKS)
            .fetch()
            .sortAsc(Clicks.CLICKS.ID)
            .stream()
            .collect(Collectors.toList());
    }

    public long getTotalClicksCount() {
        return dslContext
            .selectCount()
            .from(Clicks.CLICKS)
            .fetchOne(0, long.class);
    }

    public List<ClicksRecord> getClicksByShortUrl(String shortUrl) {
        return dslContext
            .selectFrom(Clicks.CLICKS)
            .where(Clicks.CLICKS.SHORT_URL.eq(shortUrl))
            .fetch()
            .sortAsc(Clicks.CLICKS.ID)
            .stream()
            .collect(Collectors.toList());
    }

    public int insertClick(String shortUrl) {
       return dslContext.insertInto(Clicks.CLICKS)
                .set(Clicks.CLICKS.SHORT_URL, shortUrl)
                .set(Clicks.CLICKS.CLICKED_AT, LocalDateTime.now())
                .execute();
    }
}
