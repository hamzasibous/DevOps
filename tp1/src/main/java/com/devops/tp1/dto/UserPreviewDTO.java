package com.devops.tp1.dto;

/** Reduced user representation embedded in models and evaluations. */
public record UserPreviewDTO(
        String id,
        String title,
        String firstName,
        String lastName,
        String picture
) {
}
