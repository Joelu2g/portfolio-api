package com.joelsongho.portfolio_api.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final int MIN_SECRET_BYTES = 32;
    private static final String BASE64_PREFIX = "base64:";

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(SecurityProperties securityProperties) {
        String rawSecret = securityProperties.getJwt().getSecret();
        if (rawSecret == null || rawSecret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret must be configured via JWT_SECRET (app.security.jwt.secret)."
            );
        }

        byte[] keyBytes = rawSecret.startsWith(BASE64_PREFIX)
                ? Decoders.BASE64.decode(rawSecret.substring(BASE64_PREFIX.length()))
                : rawSecret.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT secret must be at least 32 bytes (256 bits) for HS256 signing."
            );
        }

        long configuredExpiration = securityProperties.getJwt().getExpirationMs();
        if (configuredExpiration <= 0) {
            throw new IllegalStateException("JWT expiration must be a positive duration in milliseconds.");
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = configuredExpiration;
    }

    public String generateToken(AdminUserDetails userDetails) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(expirationMs);

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userDetails.getUsername())
                .claim("uid", userDetails.getId())
                .claim("role", userDetails.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public ParsedToken parseToken(String token) {
        Claims claims = parseClaims(token);
        Date expiration = claims.getExpiration();
        LocalDateTime expiresAt = expiration != null
                ? LocalDateTime.ofInstant(expiration.toInstant(), ZoneOffset.UTC)
                : LocalDateTime.now(ZoneOffset.UTC);
        return new ParsedToken(claims.getId(), claims.getSubject(), expiresAt);
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractJti(String token) {
        return parseClaims(token).getId();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = parseClaims(token);
            String subject = claims.getSubject();
            Date expiration = claims.getExpiration();
            return subject != null
                    && subject.equalsIgnoreCase(userDetails.getUsername())
                    && expiration != null
                    && expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpirationSeconds() {
        return Math.max(1L, expirationMs / 1000L);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public record ParsedToken(String jti, String email, LocalDateTime expiresAt) {
    }
}
