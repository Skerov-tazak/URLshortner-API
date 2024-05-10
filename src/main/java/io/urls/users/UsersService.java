package io.urls.users;

import io.urls.exception.ResourceAlreadyReservedException;
import io.urls.exception.ResourceNotFoundException;
import io.urls.utils.JwtUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsersService {

    private final UsersComponent usersComponent;
    private final UsersMapper usersMapper;

    public List<Users> listAllUsers() {
        return usersComponent
                .listAll()
                .stream()
                .map(usersMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public List<Users> readUsers(String email, String preferredUsername) {
        return usersComponent
                .queryUsers(email, preferredUsername)
                .stream()
                .map(usersMapper::fromRecord)
                .collect(Collectors.toList());
    }

    // Read users by preferred username
    public List<Users> readUsersByPreferredUsername(String preferredUsername) {
        return usersComponent
                .queryUsersByPreferredUsername(preferredUsername)
                .stream()
                .map(usersMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public Users readUserByEmail(String email) {
        return usersMapper.fromRecord(usersComponent.queryUsersByEmail(email));
    }

    public Users readUserById(int id) {
        return usersMapper.fromRecord(usersComponent.readUserById(id));
    }

    // Inserts a user to db taking data from authorisation token, returns new record
    public Users insertUser() {
        if (usersComponent.queryUsersByEmail_list(JwtUtils.currentEmail()).isEmpty()) {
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
        else {
            throw new ResourceAlreadyReservedException("User already registered");
        }
        return readUserByEmail(JwtUtils.currentEmail());
    }

}
