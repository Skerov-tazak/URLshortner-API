package io.urls.links;

import io.urls.model.tables.Links;
import io.urls.model.tables.Clicks;
import io.urls.model.tables.records.LinksRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LinksComponent {
    private final DSLContext create;

    public Optional<LinksRecord> getLongUrlFromShort(String shortUrl) {
        return create
                .selectFrom(Links.LINKS)
                .where(Links.LINKS.SHORT_URL.eq(shortUrl))
                .fetchOptional();
    }

    public List<LinksRecord> getAllLinks() {
        return create
                .selectFrom(Links.LINKS)
                .fetch()
                .sortAsc(Links.LINKS.ID)
                .stream()
                .collect(Collectors.toList());
    }

    // Singular return type since one user can't have multiple short urls that are equal to one another
    public LinksRecord getLinksByUserAndShortUrl(int userId, String shortUrl) {
        return create
                .selectFrom(Links.LINKS)
                .where(Links.LINKS.USER_ID.eq(userId))
                .and(Links.LINKS.SHORT_URL.eq(shortUrl))
                .fetch()
                .sortAsc(Links.LINKS.ID)
                .stream()
                .toList()
                .get(0);
    }

    public int deleteLink(int linkId) {
        return create
                .deleteFrom(Links.LINKS)
                .where(Links.LINKS.ID.eq(linkId))
                .execute();
    }

    public int putLink(String shortUrl, String longUrl, int userId) {
        return create
                .insertInto(Links.LINKS)
                .set(Links.LINKS.SHORT_URL, shortUrl)
                .set(Links.LINKS.LONG_URL, longUrl)
                .set(Links.LINKS.USER_ID, userId)
                .execute();
    }

    public Optional<LinksRecord> getUserLongUrlFromShort(String shortUrl, int userId) {
        return create
                .selectFrom(Links.LINKS)
                .where(Links.LINKS.SHORT_URL.eq(shortUrl))
                .and(Links.LINKS.USER_ID.eq(userId))
                .fetchOptional();
    }

    public Optional<LinksRecord> getUserShortUrlFromLong(String longUrl, int userId) {
        return create
                .selectFrom(Links.LINKS)
                .where(Links.LINKS.LONG_URL.eq(longUrl))
                .and(Links.LINKS.USER_ID.eq(userId))
                .limit(1)
                .fetchOptional();
    }

    public List<LinksRecord> getAllUsersLinks(int userId) {
        return create
                .selectFrom(Links.LINKS)
                .where(Links.LINKS.USER_ID.eq(userId))
                .stream()
                .collect(Collectors.toList());
    }

    public int deleteUserLink(String shortUrl, int userId) {
        return create
                .deleteFrom(Links.LINKS)
                .where(Links.LINKS.SHORT_URL.eq(shortUrl))
                .and(Links.LINKS.USER_ID.eq(userId))
                .execute();
    }

    public int deleteUserLinksWithZeroClicks(int userId) {
        return create
                .deleteFrom(Links.LINKS)
                .whereNotExists(
                    create.selectFrom(Clicks.CLICKS)
                        .where(Clicks.CLICKS.SHORT_URL.eq(Links.LINKS.SHORT_URL)
                    )
                )
                .and(Links.LINKS.USER_ID.eq(userId))
                .execute();
    }
}
