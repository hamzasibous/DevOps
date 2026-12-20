package com.devops.tp1.dto;

import com.devops.tp1.model.Location;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body used by POST /api/users and PATCH /api/users/{id}.
 * <p>
 * On creation firstName, lastName and email are mandatory (checked by the service,
 * because the same DTO is used for partial updates). On update, any absent field is
 * left unchanged and {@code email} is rejected. id, registerDate and picture are not
 * part of this record: sending them is a BODY_NOT_VALID error.
 */
public record UserRequestDTO(

        @Pattern(regexp = "^(mr|miss|dr|)$", message = "title must be 'mr', 'miss', 'dr' or ''")
        String title,

        @Size(min = 2, max = 50)
        String firstName,

        @Size(min = 2, max = 50)
        String lastName,

        @Email
        @Size(max = 100)
        String email,

        @Size(min = 2, max = 100)
        String organization,

        String dateOfBirth,

        @Size(max = 100)
        String phone,

        @Valid
        Location location
) {
}
