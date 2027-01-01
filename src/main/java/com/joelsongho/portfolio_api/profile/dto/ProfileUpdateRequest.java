package com.joelsongho.portfolio_api.profile.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "{validation.profile.full_name.required}")
        @Size(max = 150, message = "{validation.profile.full_name.max}")
        String fullName,

        @NotBlank(message = "{validation.profile.title_fr.required}")
        @Size(max = 255, message = "{validation.profile.title.max}")
        String titleFr,

        @NotBlank(message = "{validation.profile.title_en.required}")
        @Size(max = 255, message = "{validation.profile.title.max}")
        String titleEn,

        String bioFr,

        String bioEn,

        @Size(max = 150, message = "{validation.profile.location.max}")
        String location,

        @Size(max = 100, message = "{validation.profile.availability.max}")
        String availabilityStatus,

        @Size(max = 500, message = "{validation.url.max}")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "{validation.url.invalid}")
        String heroImageUrl,

        @Size(max = 500, message = "{validation.url.max}")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "{validation.url.invalid}")
        String cvUrlFr,

        @Size(max = 500, message = "{validation.url.max}")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "{validation.url.invalid}")
        String cvUrlEn,

        @NotBlank(message = "{validation.email.required}")
        @Email(message = "{validation.email.invalid}")
        @Size(max = 150, message = "{validation.email.max}")
        String emailPublic
) {
}
