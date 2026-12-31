package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.enums.Role;
import com.joelsongho.portfolio_api.auth.security.AdminUserDetails;
import com.joelsongho.portfolio_api.auth.security.JwtService;
import com.joelsongho.portfolio_api.auth.security.SecurityProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String VALID_SECRET = "unit-test-jwt-secret-key-with-at-least-32-bytes";

    private static SecurityProperties propertiesWith(String secret, long expirationMs) {
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret(secret);
        properties.getJwt().setExpirationMs(expirationMs);
        return properties;
    }

    private static AdminUserDetails sampleAdmin(String email) {
        return new AdminUserDetails(UserAdmin.builder()
                .id(42L)
                .email(email)
                .passwordHash("$2a$10$hash")
                .role(Role.ADMIN)
                .build());
    }

    @Test
    void shouldGenerateAndValidateTokenForMatchingUser() {
        JwtService jwtService = new JwtService(propertiesWith(VALID_SECRET, 60_000L));
        AdminUserDetails admin = sampleAdmin("admin@portfolio.test");

        String token = jwtService.generateToken(admin);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractEmail(token)).isEqualTo("admin@portfolio.test");
        assertThat(jwtService.isTokenValid(token, admin)).isTrue();
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(60L);
    }

    @Test
    void shouldRejectTokenForDifferentUserOrTamperedSignature() {
        JwtService jwtService = new JwtService(propertiesWith(VALID_SECRET, 60_000L));
        AdminUserDetails admin = sampleAdmin("admin@portfolio.test");
        AdminUserDetails other = sampleAdmin("other@portfolio.test");

        String token = jwtService.generateToken(admin);

        assertThat(jwtService.isTokenValid(token, other)).isFalse();
        assertThat(jwtService.isTokenValid(token + "tampered", admin)).isFalse();
        assertThat(jwtService.isTokenValid("not-a-jwt", admin)).isFalse();
    }

    @Test
    void shouldFailFastWhenJwtSecretIsMissingOrTooShort() {
        assertThatThrownBy(() -> new JwtService(propertiesWith("", 60_000L)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");

        assertThatThrownBy(() -> new JwtService(propertiesWith("short-secret", 60_000L)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }
}
