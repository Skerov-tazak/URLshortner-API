package io.urls.links;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) representing statistics for a shortened link.
 * <p>
 * This class encapsulates information about the original URL, its shortened version,
 * the percentage by which the URL was shortened, the total number of clicks,
 * and the date and time of the last click.
 * </p>
 */
@Data
@AllArgsConstructor
public class LinkStatsDto {
    private String originalUrl;
    private String shortUrl;
    private int percentShortened;
    private int clicksCount;
    private LocalDateTime lastClickDate;
}