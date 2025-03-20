package io.urls.redirect;

import io.urls.clicks.ClicksService;
import io.urls.links.LinksService;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
public class RedirectService {
    
    private final ClicksService clicksService;
    private final LinksService linksService;
    
    public String redirect(String shortUrl) {
        Optional<String> longUrl = linksService
                .getLongUrlFromShort(shortUrl);

        if (longUrl.isPresent()) {
            clicksService.insertClick(shortUrl);
        }

        return longUrl.orElse("");
    }

}
