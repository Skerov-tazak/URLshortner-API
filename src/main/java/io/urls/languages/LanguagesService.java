package io.urls.languages;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class LanguagesService {

    private final LanguagesComponent languagesComponent;
    private final LanguagesMapper languagesMapper;

    public Stream<Languages> streamAllLanguages() {
        return languagesComponent
                .streamAll()
                .map(languagesMapper::fromRecord);
    }

}
