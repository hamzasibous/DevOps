package com.devops.tp1.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Body of PATCH /api/models/{id}. Only the supplied fields are changed.
 * "owner" and "publishDate" are deliberately absent: sending them is a BODY_NOT_VALID error.
 */
public record ModelUpdateDTO(

        @Size(min = 3, max = 50)
        String name,

        @Size(min = 6, max = 1000)
        String description,

        @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$",
                message = "framework must be one of pytorch, tensorflow, sklearn, xgboost, other")
        String framework,

        @Size(max = 50)
        String version,

        @Pattern(regexp = "^https?://\\S+$", message = "artifactUrl must be an http(s) URL")
        @Size(min = 6, max = 200)
        String artifactUrl,

        @Min(0)
        Integer downloads,

        List<@NotBlank @Size(max = 50) String> tags
) {
}
