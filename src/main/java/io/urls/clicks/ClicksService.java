package io.urls.clicks;

import io.urls.model.tables.records.ClicksRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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

    public List<Clicks> getClicksByShortUrl(String shortUrl) {
        return clicksComponent
                .getClicksByShortUrl(shortUrl)
                .stream()
                .map(clicksMapper::fromRecord)
                .collect(Collectors.toList());
    }
}
