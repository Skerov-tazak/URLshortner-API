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

    // For the case when we need to check whether user exists
    public List<UsersRecord> queryUsersByEmail_list(String email) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.EMAIL.eq(email))
                .fetch()
                .stream()
                .collect(Collectors.toList());
    }

    // Singular return type since email is unique
    public UsersRecord queryUsersByEmail(String email) {
        return queryUsersByEmail_list(email).get(0);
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

    public int insertUser(String email, String familyName, String givenName,
                          String name, String preferredUsername) {
        return dsl
                .insertInto(Users.USERS)
                .set(Users.USERS.EMAIL, email)
                .set(Users.USERS.FAMILY_NAME, familyName)
                .set(Users.USERS.GIVEN_NAME, givenName)
                .set(Users.USERS.NAME, name)
                .set(Users.USERS.PREFERRED_USERNAME, preferredUsername)
                .execute();
    }

}
