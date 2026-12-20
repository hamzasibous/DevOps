package com.devops.tp1.dto;

import com.devops.tp1.model.Location;

/** Complete representation of a user, returned by GET /api/users/{id}. */
public record UserResponseDTO(
        String id,
        String title,
        String firstName,
        String lastName,
        String email,
        String organization,
        String dateOfBirth,
        String registerDate,
        String phone,
        String picture,
        Location location
) {
}
