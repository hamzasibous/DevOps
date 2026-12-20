package com.devops.tp1.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Body of POST /api/models. */
public record ModelCreateDTO(

        @NotBlank
        @Size(min = 3, max = 50)
        String name,

        @Size(min = 6, max = 1000)
        String description,

        @NotBlank
        @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$",
                message = "framework must be one of pytorch, tensorflow, sklearn, xgboost, other")
        String framework,

        @NotBlank
        @Size(max = 50)
        String version,

        @Pattern(regexp = "^https?://\\S+$", message = "artifactUrl must be an http(s) URL")
        @Size(min = 6, max = 200)
        String artifactUrl,

        @Min(0)
        Integer downloads,

        List<@NotBlank @Size(max = 50) String> tags,

        @NotBlank
        @Pattern(regexp = "^\\d+$", message = "owner must be a numeric user id")
        String owner
) {
}
