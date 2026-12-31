package com.joelsongho.portfolio_api.auth.dto;

import com.joelsongho.portfolio_api.auth.enums.Role;

import java.time.LocalDateTime;

public record AuthMeResponse(
        Long id,
        String email,
        Role role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
