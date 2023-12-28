package io.urls.greeting;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Greeting")
public class Greeting {

	private final long counter;
	private final String message;

}
