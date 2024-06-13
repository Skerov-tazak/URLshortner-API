package io.urls.clicks;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Clicks")
public class Clicks {

    private final int id;
    private final String shortUrl;
    private final LocalDateTime clickedAt;
}
