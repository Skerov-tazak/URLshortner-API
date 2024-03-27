package io.urls.languages;

import io.urls.model.tables.records.LanguagesRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LanguagesMapper {

    public Languages fromRecord(LanguagesRecord record) {
        return Languages
                .builder()
                .code(record.getCode())
                .build();
    }

}
