package io.urls.links;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinksService {

    private final LinksComponent linksComponent;
    private final LinksMapper linksMapper;

    public List<Links> getLongUrlFromShort(String shortUrl) {
        return linksComponent
                .getLongUrlFromShort(shortUrl)
                .stream()
                .map(linksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public List<Links> getAllLinks() {
        return linksComponent
                .getAllLinks()
                .stream()
                .map(linksMapper::fromRecord)
                .collect(Collectors.toList());
    }

}