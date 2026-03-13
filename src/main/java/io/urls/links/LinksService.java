package io.urls.links;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
<<<<<<< HEAD
=======
import java.util.stream.Stream;
>>>>>>> e97a7b8 (New database, better clicks)

import io.urls.links.user.summary.UserLinksSummary;
import org.flywaydb.core.internal.util.Pair;
import org.springframework.stereotype.Service;

import io.urls.clicks.Clicks;
import io.urls.clicks.ClicksService;
import io.urls.exception.InvalidRequestParamException;
import io.urls.exception.ResourceAlreadyReservedException;
import io.urls.exception.ResourceNotFoundException;
import io.urls.model.tables.records.LinksRecord;
import io.urls.users.UsersComponent;
import io.urls.users.UsersService;
import io.urls.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinksService {

    private final LinksComponent linksComponent;
    private final LinksMapper linksMapper;
    private final UsersService usersService;
    private final UsersComponent usersComponent;
    private final ClicksService clicksService;
    // Using Base58 - English alphabet without characters: '0', 'O', 'I', 'l'.
    private static final String shortUrlChars =
            "ABCDEFGHJKLMNPQRSTUVWXYZ" +
            "abcdefghijkmnopqrstuvwxyz" +
            "123456789";
    private static final int SHORTENED_LENGTH = 5;

    public Optional<List<Links>> getUsersLinksWithStats(String email) {
        int userId;
        try {
            userId = usersService.readUserByEmail(email).getId();
        } catch (IndexOutOfBoundsException e) {
            return Optional.empty();
        }

        // This method calls our efficient query and mapper
        return Optional.of(linksComponent
                .getAllUsersLinksWithStats(userId)
                .stream()
                .map(linksMapper::fromRecordWithStats)
                .collect(Collectors.toList()));
    }

    public Optional<String> getLongUrlFromShort(String shortUrl) {
        return linksComponent
                .getLongUrlFromShort(shortUrl)
                .map(linksMapper::longUrlFromRecord);
    }

    public List<Links> getAllLinks() {
        return linksComponent
                .getAllLinks()
                .stream()
                .map(linksMapper::fromRecord)
                .collect(Collectors.toList());
    }

    // Get links filtered by user's email, url, and shortened url.
    // You can use '?' and '*' as wildcards for a character and
    // a string accordingly.
    public List<Links> getFilteredUserLinks(String url, String shortened) {
        Pattern urlPattern = getRegexFromWildcard(url == null ? "*" : url);
        Pattern shortenedPattern =
                getRegexFromWildcard(shortened == null ? "*" : shortened);
        // Get a list of all emails that match the email.
        return getMatchingLinks(urlPattern, shortenedPattern);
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

    public String insertShortLink(String longUrl, String shortUrl, boolean overwrite) {
        if (!isValidUrl(longUrl)) {
            throw new InvalidRequestParamException("Provided URL is not valid");
        }
        synchronized (this) {
            Optional<LinksRecord> record = linksComponent.getLongUrlFromShort(shortUrl);
            if (record.isPresent()) {
                String oldUrl = record.get().getLongUrl();
                if (oldUrl.equals(longUrl)) {  // 'longUrl' is equal to previous link under 'shortUrl'
                    throw new ResourceAlreadyReservedException(
                            "Proper url is already assigned to given short link");
                }
                else if (!overwrite) {  // 'longUrl' isn't equal to previous link and overwrite is disabled.
                    throw new ResourceAlreadyReservedException(
                            "Short link is already assigned to another url. If you want to change it, please enable overwrite");
                }
                // 'longUrl' isn't equal to previous link but overwrite is enabled.
                if (linksComponent.deleteLink(record.get().getId()) != 1)
                    throw new ResourceNotFoundException("Previous link could not be deleted");
            }
            int user;
            try {
                user = usersService.getOrCreateUser().getId();
            } catch (IndexOutOfBoundsException e) {
                throw new ResourceNotFoundException("User is not registered");
            }
            if (linksComponent.putLink(shortUrl, longUrl, user) != 1) {
                throw new ResourceAlreadyReservedException("Short link denied when put into db");
            }
            return shortUrl;
        }
    }

    public String insertLink(String longUrl) {
        String result;
        Random r = new Random(longUrl.hashCode() + System.nanoTime());
        do {
            result = generateRandomString(r, SHORTENED_LENGTH);
        } while (getLongUrlFromShort(result).isPresent());
        if (result.isEmpty())
            throw new ResourceAlreadyReservedException("No free shortcuts");
        return insertShortLink(longUrl, result, false);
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

    public Optional<String> getUserShortUrlFromLong(String longUrl) {
        // String email = JwtUtils.currentEmail();
        int userId;
        try {
            // userId = usersService.readUserByEmail(email).getId();
            userId = usersService.getOrCreateUser().getId();
        } catch (IndexOutOfBoundsException e) {
            // This is thrown when there is no user with the provided email address.
            return Optional.empty();
        }

        return linksComponent
                .getUserShortUrlFromLong(longUrl, userId)
                .map(linksMapper::shortUrlFromRecord);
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

    public Optional<List<Links>> getUsersLinks(String email) {
        int userId;
        try {
            userId = usersService.readUserByEmail(email).getId();
        } catch (IndexOutOfBoundsException e) {
            // This is thrown when there is no user with the provided email address.
            return Optional.empty();
        }

        return Optional.of(linksComponent
            .getAllUsersLinks(userId)
            .stream()
            .map(linksMapper::fromRecord)
            .collect(Collectors.toList()));
    }

    public Optional<UserLinksSummary> getCurrentUsersLinksSummary() {
        int userId;
        try {
            userId = usersService.getOrCreateUser().getId();
        } catch (IndexOutOfBoundsException e) {
            throw new ResourceNotFoundException("User is not registered");
        }

        var links = linksComponent
                .getAllUsersLinks(userId)
                .stream()
                .map(linksMapper::fromRecordForSummary)
                .collect(Collectors.toList());
        var summary = new UserLinksSummary(userId, links);
        return Optional.of(summary);
    }

    public boolean changeShortUrl(String shortened, String wanted) {
        int user;
        try {
            user = usersComponent.queryUsersByEmail(
                    JwtUtils.currentEmail()
            ).getId();
        } catch (IndexOutOfBoundsException e) {
            throw new ResourceNotFoundException("User is not registered");
        }

        if (shortened.equals(wanted)) {
            throw new InvalidRequestParamException("Cannot change for the same link");
        }

        LinksRecord shortenedRecord;
        try {
            shortenedRecord = linksComponent.getLinksByUserAndShortUrl(user, shortened);
        } catch (IndexOutOfBoundsException e) {
            throw new ResourceNotFoundException("Shortened link not found within user's links");
        }

        int shortenedId = shortenedRecord.getId();
        String longUrl = shortenedRecord.getLongUrl();

        if (userHasAShortUrl(user, wanted)) {
            throw new ResourceAlreadyReservedException("Chosen URL is already reserved by the user");
        }

        if (linksComponent.deleteLink(shortenedId) != 1) {
            throw new ResourceNotFoundException("Link could not be deleted");
        }

        if (linksComponent.putLink(wanted, longUrl, user) != 1) {
            throw new ResourceAlreadyReservedException("Wanted short url denied when put into db");
        }

        return true;
    }

    public int cleanupLinks() {
        return linksComponent.deleteUserLinksWithZeroClicks(usersService.readUserByEmail(JwtUtils.currentEmail()).getId());
    }

    private boolean userHasAShortUrl(int userId, String shortUrl) {
        try {
            linksComponent.getLinksByUserAndShortUrl(userId, shortUrl).getId();
        } catch (IndexOutOfBoundsException e) {
            return false;
        }

        return true;
    }

    public Optional<Map<String, Pair<Links, List<Clicks>>>> getUsersLinksAndClicks() {
        String email = JwtUtils.currentEmail();
        int userId;
        try {
            userId = usersService.readUserByEmail(email).getId();
        } catch (IndexOutOfBoundsException e) {
            // This is thrown when there is no user with the provided email address.
            return Optional.empty();
        }

        List<Links> userLinks = getUsersLinks(email).get();
        List<String> shortUrls = linksComponent
                .getAllUsersLinks(userId)
                .stream()
                .map(linksMapper::shortUrlFromRecord)
                .collect(Collectors.toList());

        Map<String, Pair<Links, List<Clicks>>> linksAndClicks = new HashMap<>();
        for (int i = 0; i < userLinks.size(); i++) {
<<<<<<< HEAD
            List<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrls.get(i));
            linksAndClicks.put(shortUrls.get(i), Pair.of(userLinks.get(i), clicks));
=======
            Stream<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrls.get(i));
            linksAndClicks.put(shortUrls.get(i), Pair.of(userLinks.get(i), clicks.toList()));
>>>>>>> e97a7b8 (New database, better clicks)
        }

        return Optional.of(linksAndClicks);
    }

    // Get a regex pattern from a string. See getFilteredUserLinks for usage.
    private static Pattern getRegexFromWildcard(String wildcard) {
        // TODO create a safer wildcard to regex converter
        return Pattern.compile(wildcard
                .replace(".", "\\.")
                .replace("*", ".*")
                .replace("?", "."));
    }

    private
    List<Links> getMatchingLinks(Pattern urlPattern, Pattern shortenedPattern) {
        String currentEmail = JwtUtils.currentEmail();
        return getAllLinks()
                .stream()
                .filter(links->usersService.readUserById(links.getUserId())
                            .getEmail()
                        .equals(currentEmail))
                .filter(links->urlPattern.matcher(links.getLongUrl()).matches())
                .filter(links->shortenedPattern.matcher(links.getShortUrl()).matches())
                .toList();
    }


    /**
     * Returns statistics for a given short URL, such as original URL, shortened URL,
     * percent shortened, total clicks, and last click date.
     *
     * @param shortUrl the shortened URL to get stats for
     * @return Optional containing LinkStatsDto if found, otherwise Optional.empty()
     */
    public Optional<LinkStatsDto> getLinkStats(String shortUrl) {

        // Retrieve the link entity from the database using the short URL
        Optional<Links> linkOpt = linksComponent
                                        .getLongUrlFromShort(shortUrl)
                                        .map(linksMapper::fromRecord);

        // If the link does not exist, return empty
        if (linkOpt.isEmpty()) return Optional.empty();

        Links link = linkOpt.get();

        // Get all clicks associated with this short URL
<<<<<<< HEAD
        List<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrl);

        // Count the number of clicks
        int clicksCount = clicks.size();

        // Find the most recent click date, or null if there are no clicks
        LocalDateTime lastClickDate = clicks.stream()
=======
        Stream<Clicks> clicks = clicksService.getClicksByShortUrl(shortUrl);

        // Count the number of clicks
        int clicksCount = (int) clicks.count();

        // Find the most recent click date, or null if there are no clicks
        LocalDateTime lastClickDate = clicks
>>>>>>> e97a7b8 (New database, better clicks)
            .map(Clicks::getClickedAt)
            .max(LocalDateTime::compareTo)
            .orElse(null);

        // Calculate the percentage by which the URL was shortened
        int percentShortened = 0;
        if (link.getLongUrl() != null && link.getShortUrl() != null) {
            int origLen = link.getLongUrl().length();
            int shortLen = link.getShortUrl().length();
            percentShortened = (int) ((1 - (double) shortLen / origLen) * 100);
        }

        // Return the statistics as a DTO
        return Optional.of(new LinkStatsDto(
            link.getLongUrl(),
            link.getShortUrl(),
            percentShortened,
            clicksCount,
            lastClickDate
        ));
    }
}