package io.urls.languages;

import io.urls.model.tables.Languages;
import io.urls.model.tables.records.LanguagesRecord;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LanguagesComponent {

    private final DSLContext create;

    public List<LanguagesRecord> listAll() {
        return create
                .selectFrom(Languages.LANGUAGES)
                .fetch()
                .sortAsc(Languages.LANGUAGES.CODE)
                .stream()
                .collect(Collectors.toList());
    }

}
