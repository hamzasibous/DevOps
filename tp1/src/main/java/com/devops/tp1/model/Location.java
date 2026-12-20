package com.devops.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Embedded value object used only by {@link User}.
 * The timezone follows the {@code +HH:MM} / {@code -HH:MM} syntax (e.g. +7:00, -1:00).
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @NotBlank
    @Size(min = 5, max = 100)
    @Column(name = "loc_street")
    private String street;

    @NotBlank
    @Size(min = 2, max = 30)
    @Column(name = "loc_city")
    private String city;

    @NotBlank
    @Size(min = 2, max = 30)
    @Column(name = "loc_state")
    private String state;

    @NotBlank
    @Size(min = 2, max = 30)
    @Column(name = "loc_country")
    private String country;

    @NotBlank
    @Pattern(regexp = "^[+-]\\d{1,2}:\\d{2}$", message = "timezone must look like +7:00 or -1:00")
    @Column(name = "loc_timezone")
    private String timezone;
}
