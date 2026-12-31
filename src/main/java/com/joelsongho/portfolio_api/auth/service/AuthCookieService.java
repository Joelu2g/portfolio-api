package com.joelsongho.portfolio_api.auth.service;

import com.joelsongho.portfolio_api.auth.security.SecurityProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthCookieService {

    private static final String ACCESS_COOKIE_PATH = "/";
    private static final String REFRESH_COOKIE_PATH = "/api/auth";
    private static final String BEARER_PREFIX = "Bearer ";

    private final SecurityProperties securityProperties;

    public void addSessionCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        ResponseCookie accessCookie = buildCookie(
                securityProperties.getCookie().getAccessTokenName(),
                accessToken,
                ACCESS_COOKIE_PATH,
                Duration.ofMillis(Math.max(60_000L, securityProperties.getJwt().getExpirationMs()))
        );
        ResponseCookie refreshCookie = buildCookie(
                securityProperties.getCookie().getRefreshTokenName(),
                refreshToken,
                REFRESH_COOKIE_PATH,
                Duration.ofMillis(Math.max(60_000L, securityProperties.getJwt().getRefreshExpirationMs()))
        );

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    public void clearSessionCookies(HttpServletResponse response) {
        ResponseCookie clearAccess = buildCookie(
                securityProperties.getCookie().getAccessTokenName(),
                "",
                ACCESS_COOKIE_PATH,
                Duration.ZERO
        );
        ResponseCookie clearRefresh = buildCookie(
                securityProperties.getCookie().getRefreshTokenName(),
                "",
                REFRESH_COOKIE_PATH,
                Duration.ZERO
        );

        response.addHeader(HttpHeaders.SET_COOKIE, clearAccess.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, clearRefresh.toString());
    }

    public Optional<String> extractAccessToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String token = authHeader.substring(BEARER_PREFIX.length()).trim();
            if (!token.isEmpty()) {
                return Optional.of(token);
            }
        }
        return extractCookieValue(request, securityProperties.getCookie().getAccessTokenName());
    }

    public Optional<String> extractRefreshToken(HttpServletRequest request) {
        return extractCookieValue(request, securityProperties.getCookie().getRefreshTokenName());
    }

    private Optional<String> extractCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                return Optional.of(cookie.getValue().trim());
            }
        }
        return Optional.empty();
    }

    private ResponseCookie buildCookie(String name, String value, String path, Duration maxAge) {
        SecurityProperties.Cookie cookieProps = securityProperties.getCookie();
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookieProps.isSecure())
                .sameSite(cookieProps.getSameSite())
                .path(path)
                .maxAge(maxAge);

        if (cookieProps.getDomain() != null && !cookieProps.getDomain().isBlank()) {
            builder.domain(cookieProps.getDomain().trim());
        }
        return builder.build();
    }
}
