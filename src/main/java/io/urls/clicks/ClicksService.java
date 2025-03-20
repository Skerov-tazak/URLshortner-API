package io.urls.clicks;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import io.urls.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClicksService {

    private final ClicksComponent clicksComponent;
    private final ClicksMapper clicksMapper;

    public List<Clicks> getAllClicks() {
        return clicksComponent
                .getAllClicks()
                .stream()
                .map(clicksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public long getTotalClicksCount() {
        return clicksComponent.getTotalClicksCount();
    }
    
    public Map<Integer, Integer> getLastDayActivity(String shortUrl) {
        List<ClicksRecord> allClicks = clicksComponent.getAllClicks();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twentyFourHoursAgo = now.minusHours(24);

        Map<Integer, Integer> clicksCount = new HashMap<>();

        for (int i = 0; i < 24; i++) {
            clicksCount.put(i, 0); 
        }

        for (ClicksRecord record : allClicks) {
            LocalDateTime clickTime = record.getClickedAt();
            String clickShortUrl = record.getShortUrl();

            if (shortUrl == null || Objects.equals(clickShortUrl, shortUrl)) {
                if (clickTime.isAfter(twentyFourHoursAgo) && clickTime.isBefore(now)) {
                    int hour = clickTime.getHour();
                    clicksCount.put(hour, clicksCount.getOrDefault(hour, 0) + 1);
                }
            }
        }

        return clicksCount;
    }

    public List<Clicks> getClicksByShortUrl(String shortUrl) {
        return clicksComponent
                .getClicksByShortUrl(shortUrl)
                .stream()
                .map(clicksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public void insertClick(String shortUrl) {
        if (clicksComponent.insertClick(
                shortUrl
        ) != 1) {
            throw new ResourceNotFoundException("Couldn't insert click");
        }
    }
}
