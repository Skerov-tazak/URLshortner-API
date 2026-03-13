package io.urls.languages;

import io.urls.model.tables.Languages;
import io.urls.model.tables.records.LanguagesRecord;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LanguagesComponent {

    private final DSLContext create;

    public Stream<LanguagesRecord> streamAll() {
        return create
                .selectFrom(Languages.LANGUAGES)
                .fetch()
                .sortAsc(Languages.LANGUAGES.CODE)
                .stream();
    }

}
