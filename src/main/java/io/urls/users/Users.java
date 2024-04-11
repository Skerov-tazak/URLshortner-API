package io.urls.users;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Users")
public class Users {
    private final int id;
    private final String email;
    private final String familyName;
    private final String givenName;
    private final String name;
    private final String preferredUsername;
    private final LocalDateTime createdAt;
}
