package io.urls.languages;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LanguagesService {

    private final LanguagesComponent languagesComponent;
    private final LanguagesMapper languagesMapper;

    public List<Languages> listAllLanguages() {
        return languagesComponent
                .listAll()
                .stream()
                .map(languagesMapper::fromRecord)
                .collect(Collectors.toList());
    }

}
