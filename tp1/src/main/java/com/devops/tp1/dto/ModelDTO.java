package com.devops.tp1.dto;

import java.util.List;

/** Complete model representation returned by GET /api/models/{id}. */
public record ModelDTO(
        String id,
        String name,
        String description,
        String framework,
        String version,
        String artifactUrl,
        int downloads,
        List<String> tags,
        String publishDate,
        UserPreviewDTO owner
) {
}
