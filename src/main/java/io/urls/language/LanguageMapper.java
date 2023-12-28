package io.urls.language;

import io.urls.model.tables.records.LanguageRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LanguageMapper {

    public Language fromRecord(LanguageRecord record) {
        return Language
                .builder()
                .code(record.getCode())
                .build();
    }

}
