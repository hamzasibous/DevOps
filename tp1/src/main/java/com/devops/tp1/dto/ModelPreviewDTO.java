package com.devops.tp1.dto;

import java.util.List;

/** Reduced model representation used in list responses. */
public record ModelPreviewDTO(
        String id,
        String name,
        String description,
        String framework,
        String version,
        int downloads,
        List<String> tags,
        String publishDate,
        UserPreviewDTO owner
) {
}
