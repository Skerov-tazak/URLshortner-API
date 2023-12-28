package io.urls.language;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LanguageService {

    private final LanguageComponent languageComponent;
    private final LanguageMapper languageMapper;

    public List<Language> listAllLanguages() {
        return languageComponent
                .listAll()
                .stream()
                .map(languageMapper::fromRecord)
                .collect(Collectors.toList());
    }

}
