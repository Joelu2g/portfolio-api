package com.joelsongho.portfolio_api.auth.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    private String corsOrigins = "http://localhost:5173";
    private boolean swaggerPublic = false;
    private Jwt jwt = new Jwt();
    private Cookie cookie = new Cookie();
    private BootstrapAdmin bootstrapAdmin = new BootstrapAdmin();

    public List<String> getAllowedOriginsList() {
        if (corsOrigins == null || corsOrigins.isBlank()) {
            return List.of();
        }
        return Arrays.stream(corsOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
    }

    @Getter
    @Setter
    public static class Jwt {
        private String secret = "";
        private long expirationMs = 86_400_000L;
        private long refreshExpirationMs = 604_800_000L;
    }

    @Getter
    @Setter
    public static class Cookie {
        private String accessTokenName = "portfolio_access_token";
        private String refreshTokenName = "portfolio_refresh_token";
        private boolean secure = false;
        private String sameSite = "Lax";
        private String domain = "";
    }

    @Getter
    @Setter
    public static class BootstrapAdmin {
        private String email = "";
        private String password = "";
    }
}
