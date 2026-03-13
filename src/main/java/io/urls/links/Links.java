package io.urls.links;

import io.swagger.v3.oas.annotations.media.Schema;
import io.urls.model.enums.LinkType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Links")
public class Links {
	private final int userId;
	private final int id;
	private final String shortUrl;
	private final String longUrl;
	private final LinkType status;
	private final LocalDateTime createdAt;

	private final long clicks;
	private final LocalDateTime lastClickedAt;
}
