package io.urls.users;

import io.urls.exception.ResourceNotFoundException;
import io.urls.utils.JwtUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsersService {

    private final UsersComponent usersComponent;
    private final UsersMapper usersMapper;

    public Stream<Users> listAllUsers() {
        return usersComponent
                .listAll()
                .map(usersMapper::fromRecord);
    }

    public Stream<Users> readUsers(String email, String preferredUsername) {
        return usersComponent
                .queryUsers(email, preferredUsername)
                .map(usersMapper::fromRecord);
    }

    // Read users by preferred username
    public Stream<Users> readUsersByPreferredUsername(String preferredUsername) {
        return usersComponent
                .queryUsersByPreferredUsername(preferredUsername)
                .map(usersMapper::fromRecord);
    }

    public Users readUserByEmail(String email) {
        return usersMapper.fromRecord(usersComponent.queryUsersByEmail(email));
    }

    public Users readUserById(int id) {
        return usersMapper.fromRecord(usersComponent.readUserById(id));
    }

    // Inserts a user to db taking data from authorisation token, returns new or existing record
    public Users getOrCreateUser() {
        if (usersComponent.queryUsersByEmail_list(JwtUtils.currentEmail()).findAny().isEmpty()) {
            if (usersComponent.insertUser(
                    JwtUtils.currentEmail(),
                    JwtUtils.currentSurname(),
                    JwtUtils.currentGivenName(),
                    JwtUtils.currentName(),
                    JwtUtils.currentPreferredUsername()
            ) != 1) {
                throw new ResourceNotFoundException("Couldn't insert user");
            }
        }
        return readUserByEmail(JwtUtils.currentEmail());
    }

}
