package io.urls.links.user.summary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "LinkForSummary")
public class LinkForSummary {
    private final int id;
    private final String shortUrl;
    private final String longUrl;

    public LinkForSummary(int id, String shortUrl, String longUrl) {
        this.id = id;
        this.shortUrl = shortUrl;
        this.longUrl = longUrl;
    }
}
