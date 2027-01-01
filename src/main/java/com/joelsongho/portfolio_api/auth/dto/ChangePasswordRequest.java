package com.joelsongho.portfolio_api.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "{validation.password.current.required}")
        String currentPassword,

        @NotBlank(message = "{validation.password.new.required}")
        @Size(min = 8, max = 128, message = "{validation.password.new.size}")
        String newPassword
) {
}
