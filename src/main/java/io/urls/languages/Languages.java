package io.urls.languages;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Languages")
public class Languages {

    private final String code;

}
