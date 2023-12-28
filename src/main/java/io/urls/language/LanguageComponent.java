package io.urls.language;

import io.urls.model.tables.Language;
import io.urls.model.tables.records.LanguageRecord;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LanguageComponent {

    private final DSLContext create;

    public List<LanguageRecord> listAll() {
        return create
                .selectFrom(Language.LANGUAGE)
                .fetch()
                .sortAsc(Language.LANGUAGE.CODE)
                .stream()
                .collect(Collectors.toList());
    }

}
