package io.urls.users;

import io.urls.model.tables.Users;
import io.urls.model.tables.records.UsersRecord;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsersComponent {

    private final DSLContext dsl;

    public List<UsersRecord> listAll() {
        return dsl
                .selectFrom(Users.USERS)
                .fetch()
                .sortAsc(Users.USERS.EMAIL)
                .stream()
                .collect(Collectors.toList());
    }

    public List<UsersRecord> queryUsers(String email, String preferredUsername) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.EMAIL.eq(email))
                .and(Users.USERS.PREFERRED_USERNAME.eq(preferredUsername))
                .fetch()
                .stream()
                .collect(Collectors.toList());
    }

    // Singular return type since email is unique
    public UsersRecord queryUsersByEmail(String email) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.EMAIL.eq(email))
                .fetch()
                .stream()
                .collect(Collectors.toList())
                .get(0);
    }

    public List<UsersRecord> queryUsersByPreferredUsername(String preferredUsername) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.PREFERRED_USERNAME.eq(preferredUsername))
                .fetch()
                .stream()
                .collect(Collectors.toList());
    }

    public UsersRecord readUserById(int id) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.ID.eq(id))
                .fetch()
                .stream()
                .collect(Collectors.toList())
                .get(0);
    }

}
