package io.urls.users;

import io.urls.model.tables.records.UsersRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsersMapper {

    public Users fromRecord(UsersRecord record) {
        return Users
                .builder()
                .id(record.getId())
                .email(record.getEmail())
                .familyName(record.getFamilyName())
                .givenName(record.getGivenName())
                .name(record.getName())
                .preferredUsername(record.getPreferredUsername())
                .createdAt(record.getCreatedAt())
                .build();
    }

}
