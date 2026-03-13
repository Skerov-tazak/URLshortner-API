package io.urls.users;

import io.urls.model.tables.Users;
import io.urls.model.tables.records.UsersRecord;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsersComponent {

    private final DSLContext dsl;

    public Stream<UsersRecord> streamAll() {
        return dsl
                .selectFrom(Users.USERS)
                .orderBy(Users.USERS.EMAIL)
                .fetchStream();
    }

    public Stream<UsersRecord> streamUsers(String email, String preferredUsername) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.EMAIL.eq(email))
                .and(Users.USERS.PREFERRED_USERNAME.eq(preferredUsername))
                .fetchStream();
    }

    // For the case when we need to check whether user exists
    public boolean existsByEmail(String email) {
        return dsl.fetchExists(
                dsl.selectOne()
                   .from(Users.USERS)
                   .where(Users.USERS.EMAIL.eq(email))
        );
    }

    public boolean existsByPreferredUsername(String preferredUsername) {
        return dsl.fetchExists(
                dsl.selectOne()
                   .from(Users.USERS)
                   .where(Users.USERS.PREFERRED_USERNAME.eq(preferredUsername))
        );
    }

    // Singular return type since email is unique
    public UsersRecord queryUsersByEmail(String email) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.EMAIL.eq(email))
                .fetchOne();
    }

    public Stream<UsersRecord> streamUsersByPreferredUsername(String preferredUsername) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.PREFERRED_USERNAME.eq(preferredUsername))
                .fetchStream();
    }

    public UsersRecord readUserById(int id) {
        return dsl
                .selectFrom(Users.USERS)
                .where(Users.USERS.ID.eq(id))
                .fetchOne();
    }

    public int getNextUserId() {
        return dsl.nextval(DSL.sequence(DSL.name("public", "users_id_seq"))).intValue();
    }

    public UsersRecord insertAndReturnUser(int id, String email, String familyName, String givenName,
                          String name, String preferredUsername) {
        return dsl
                .insertInto(Users.USERS)
                .set(Users.USERS.ID, id)
                .set(Users.USERS.EMAIL, email)
                .set(Users.USERS.FAMILY_NAME, familyName)
                .set(Users.USERS.GIVEN_NAME, givenName)
                .set(Users.USERS.NAME, name)
                .set(Users.USERS.PREFERRED_USERNAME, preferredUsername)
                .returning()
                .fetchOne();
    }

    public int updateUsername(int userId, String newUsername) {
        return dsl
                .update(Users.USERS)
                .set(Users.USERS.PREFERRED_USERNAME, newUsername)
                .where(Users.USERS.ID.eq(userId))
                .execute();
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
