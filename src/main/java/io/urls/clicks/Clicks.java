package io.urls.clicks;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Clicks")
public class Clicks {

    private final int id;
    private final String shortUrl;
    private final LocalDateTime clickedAt;
}
