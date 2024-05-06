package io.urls.links;

import io.urls.exception.InvalidRequestParamException;
import io.urls.exception.ResourceAlreadyReservedException;
import io.urls.exception.ResourceNotFoundException;
import io.urls.users.UsersComponent;
import io.urls.utils.JwtUtils;
import io.urls.users.UsersService;
import io.urls.utils.JwtUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;
import java.util.Random;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinksService {

    private final LinksComponent linksComponent;
    private final LinksMapper linksMapper;
    private final UsersComponent usersComponent;
    private static final String shortUrlChars =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
            "abcdefghijklmnopqrstuvwxyz" +
            "0123456789";
    private static final int SHORTENED_LENGTH = 5;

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

    private static String generateRandomString(Random random, int len) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < len; i++) {
            int r = random.nextInt(shortUrlChars.length());
            builder.append(shortUrlChars.charAt(r));
        }

        return builder.toString();
    }

    private static boolean isValidUrl(String url) {
        try {
            URL tmp = new URL(url);
            tmp.toURI();
            // method accepts only http and https urls
            if (!(tmp.getProtocol().equalsIgnoreCase("http") ||
                    tmp.getProtocol().equalsIgnoreCase("https"))) {
                return false;
            }
        } catch (MalformedURLException | URISyntaxException e) {
            return false;
        }
        return true;
    }

    public String insertLink(String longUrl) {
        if (!isValidUrl(longUrl)) {
            throw new InvalidRequestParamException("Provided URL is not valid");
        }
        String result;
        Random r = new Random(longUrl.hashCode() + System.nanoTime());
        do {
            result = generateRandomString(r, SHORTENED_LENGTH);
        } while (!getLongUrlFromShort(result).isEmpty());
        if (result.isEmpty())
            throw new ResourceAlreadyReservedException("No free shortcuts");
        int user;
        try {
            user = usersComponent.queryUsersByEmail(
                    JwtUtils.currentEmail()
            ).getId();
        } catch (IndexOutOfBoundsException e) {
            throw new ResourceNotFoundException("User is not registered");
        }
        if (linksComponent.putLink(result, longUrl, user) != 1) {
            throw new ResourceAlreadyReservedException("Short link denied when put into db");
        }
        return result;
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