package io.urls.links;

import io.urls.users.UsersService;
import io.urls.utils.JwtUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinksService {

    private final LinksComponent linksComponent;
    private final LinksMapper linksMapper;

    private final UsersService usersService;

    public List<Links> getLongUrlFromShort(String shortUrl) {
        return linksComponent
                .getLongUrlFromShort(shortUrl)
                .stream()
                .map(linksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public List<Links> getAllLinks() {
        return linksComponent
                .getAllLinks()
                .stream()
                .map(linksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    public boolean deleteUserLink(String url) {
        String email = JwtUtils.currentEmail();
        int userId;
        try {
            userId = usersService.readUserByEmail(email).getId();
        } catch (IndexOutOfBoundsException e) {
            // This is thrown when there is no user with the provided email address.
            return false;
        }

        return linksComponent.deleteUserLink(url, userId) > 0;
    }
    
    public Optional<String> getUserLongUrlFromShort(String shortUrl) {
        String email = JwtUtils.currentEmail();
        int userId;
        try {
            userId = usersService.readUserByEmail(email).getId();
        } catch (IndexOutOfBoundsException e) {
            // This is thrown when there is no user with the provided email address.
            return Optional.empty();
        }

        return linksComponent
                .getUserLongUrlFromShort(shortUrl, userId)
                .map(linksMapper::longUrlFromRecord);
    }
}