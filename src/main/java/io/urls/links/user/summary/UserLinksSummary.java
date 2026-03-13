package io.urls.links.user.summary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

// TODO: Consider Pagination
@Data
@Builder
@Schema(description = "UserLinksSummary")
public class UserLinksSummary {
	private final int userId;
	private final List<LinkForSummary> links;

	public UserLinksSummary(int userId, List<LinkForSummary> links) {
		this.userId = userId;
		this.links = links;
	}
}
