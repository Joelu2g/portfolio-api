package com.joelsongho.portfolio_api.auth.dto;

import com.joelsongho.portfolio_api.auth.enums.Role;

public record AuthLoginResponse(
        String token,
        String refreshToken,
        String tokenType,
        long expiresIn,
        long refreshExpiresIn,
        String email,
        Role role
) {
}
