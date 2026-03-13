package io.urls.clicks;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

<<<<<<< HEAD
=======
/*
* 2M2S DOC©
* Clicks is a data transfer object (DTO) representing a single click event.
* Used for API responses to avoid exposing jOOQ-generated ClicksRecord directly.
*
* @field id: Unique identifier for the click record (primary key).
* @field shortUrl: The shortened URL that was clicked.
* @field clickedAt: Timestamp of when the click occurred.
*
* Built with Lombok @Data and @Builder for convenience.
* */


>>>>>>> e97a7b8 (New database, better clicks)
@Data
@Builder
@Schema(description = "Clicks")
public class Clicks {
<<<<<<< HEAD

=======
>>>>>>> e97a7b8 (New database, better clicks)
    private final int id;
    private final String shortUrl;
    private final LocalDateTime clickedAt;
}
