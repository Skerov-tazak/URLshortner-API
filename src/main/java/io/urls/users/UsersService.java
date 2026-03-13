package io.urls.users;

import io.urls.exception.ResourceAlreadyReservedException;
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

    public Stream<Users> streamAllUsers() {
        return usersComponent
                .streamAll()
                .map(usersMapper::fromRecord);
    }

    public Stream<Users> streamUsers(String email, String preferredUsername) {
        return usersComponent
                .streamUsers(email, preferredUsername)
                .map(usersMapper::fromRecord);
    }

    // Read users by preferred username
    public Stream<Users> streamUsersByPreferredUsername(String preferredUsername) {
        return usersComponent
                .streamUsersByPreferredUsername(preferredUsername)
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
        String currentEmail = JwtUtils.currentEmail();
        if (!usersComponent.existsByEmail(currentEmail)) {
            // 1. Pre-fetch the ID to ensure an atomic, unique construction
            int nextId = usersComponent.getNextUserId();
            
            // 2. Construct unique username immediately
            String uniqueUsername = JwtUtils.currentPreferredUsername() + "_" + nextId;

            // 3. Single atomic insert
            return usersMapper.fromRecord(usersComponent.insertAndReturnUser(
                    nextId,
                    currentEmail,
                    JwtUtils.currentSurname(),
                    JwtUtils.currentGivenName(),
                    JwtUtils.currentName(),
                    uniqueUsername
            ));
        }
        return readUserByEmail(currentEmail);
    }

    public Users updateUsername(String newUsername) {
        Users currentUser = getOrCreateUser();
        
        // If it's already the same, do nothing
        if (currentUser.getPreferredUsername().equals(newUsername)) {
            return currentUser;
        }

        // Check if new name is taken
        if (usersComponent.existsByPreferredUsername(newUsername)) {
            throw new ResourceAlreadyReservedException("Username is already taken");
        }

        if (usersComponent.updateUsername(currentUser.getId(), newUsername) != 1) {
            throw new ResourceNotFoundException("Couldn't update username");
        }

        return readUserByEmail(currentUser.getEmail());
    }

}
