package com.joelsongho.portfolio_api.auth.service;

import com.joelsongho.portfolio_api.auth.dto.ApiMessageResponse;
import com.joelsongho.portfolio_api.auth.dto.AuthLoginRequest;
import com.joelsongho.portfolio_api.auth.dto.AuthLoginResponse;
import com.joelsongho.portfolio_api.auth.dto.AuthMeResponse;
import com.joelsongho.portfolio_api.auth.dto.ChangePasswordRequest;
import com.joelsongho.portfolio_api.auth.dto.RefreshTokenRequest;
import com.joelsongho.portfolio_api.auth.entity.RefreshToken;
import com.joelsongho.portfolio_api.auth.entity.RevokedAuthToken;
import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.repository.RefreshTokenRepository;
import com.joelsongho.portfolio_api.auth.repository.RevokedAuthTokenRepository;
import com.joelsongho.portfolio_api.auth.repository.UserAdminRepository;
import com.joelsongho.portfolio_api.auth.security.AdminUserDetails;
import com.joelsongho.portfolio_api.auth.security.JwtService;
import com.joelsongho.portfolio_api.auth.security.SecurityProperties;
import com.joelsongho.portfolio_api.auth.security.TokenHashUtil;
import com.joelsongho.portfolio_api.common.exception.InvalidTokenException;
import com.joelsongho.portfolio_api.common.exception.ResourceNotFoundException;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthCookieService authCookieService;
    private final UserAdminRepository userAdminRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedAuthTokenRepository revokedAuthTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityProperties securityProperties;
    private final MessageService messageService;

    @Transactional
    public AuthLoginResponse login(AuthLoginRequest request, HttpServletResponse httpResponse) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
            );
        } catch (AuthenticationException ex) {
            messageService.logWarn(log, "log.auth.login.failed", normalizedEmail);
            throw ex;
        }

        AdminUserDetails principal = (AdminUserDetails) authentication.getPrincipal();
        UserAdmin admin = userAdminRepository.findByEmailIgnoreCase(principal.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("auth.account.not_found")));

        IssuedSession issued = issueSession(admin, principal, UUID.randomUUID(), httpResponse);
        messageService.logInfo(log, "log.auth.login.success", admin.getEmail());
        return issued.response();
    }

    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthLoginResponse refresh(
            RefreshTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String rawRefreshToken = resolveRefreshToken(request, httpRequest)
                .orElseThrow(() -> {
                    authCookieService.clearSessionCookies(httpResponse);
                    messageService.logWarn(log, "log.auth.refresh.rejected", "missing");
                    return new InvalidTokenException(messageService.getMessage("error.auth.refresh_token_missing"));
                });

        String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHashWithUser(tokenHash)
                .orElseThrow(() -> {
                    authCookieService.clearSessionCookies(httpResponse);
                    messageService.logWarn(log, "log.auth.refresh.rejected", "invalid");
                    return new InvalidTokenException(messageService.getMessage("error.auth.refresh_token_invalid"));
                });

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (existing.isRevoked()) {
            messageService.logWarn(
                    log,
                    "log.auth.refresh.reused",
                    existing.getUserAdmin().getId(),
                    existing.getFamilyId()
            );
            refreshTokenRepository.revokeAllByFamilyId(existing.getFamilyId(), now);
            authCookieService.clearSessionCookies(httpResponse);
            throw new InvalidTokenException(messageService.getMessage("error.auth.refresh_token_reused"));
        }

        if (existing.isExpired()) {
            existing.setRevoked(true);
            existing.setRevokedAt(now);
            refreshTokenRepository.save(existing);
            authCookieService.clearSessionCookies(httpResponse);
            messageService.logWarn(log, "log.auth.refresh.rejected", "expired");
            throw new InvalidTokenException(messageService.getMessage("error.auth.refresh_token_expired"));
        }

        UserAdmin admin = existing.getUserAdmin();
        IssuedSession rotated = issueSession(admin, new AdminUserDetails(admin), existing.getFamilyId(), httpResponse);

        existing.setRevoked(true);
        existing.setRevokedAt(now);
        existing.setReplacedByTokenId(rotated.savedToken().getId());
        refreshTokenRepository.save(existing);

        messageService.logInfo(log, "log.auth.refresh.success", admin.getEmail());
        return rotated.response();
    }

    @Transactional
    public ApiMessageResponse logout(
            RefreshTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        resolveRefreshToken(request, httpRequest).ifPresent(rawRefreshToken -> {
            String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);
            refreshTokenRepository.findByTokenHashWithUser(tokenHash).ifPresent(token -> {
                if (!token.isRevoked()) {
                    token.setRevoked(true);
                    token.setRevokedAt(now);
                    refreshTokenRepository.save(token);
                }
            });
        });

        revokeCurrentAccessTokenIfPresent(httpRequest, now, "LOGOUT");
        authCookieService.clearSessionCookies(httpResponse);
        SecurityContextHolder.clearContext();

        messageService.logInfo(log, "log.auth.logout.success");
        return new ApiMessageResponse(messageService.getMessage("auth.logout.success"));
    }

    @Transactional
    public ApiMessageResponse changePassword(
            AdminUserDetails currentUser,
            ChangePasswordRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        UserAdmin admin = userAdminRepository.findByEmailIgnoreCase(currentUser.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("auth.account.not_found")));

        if (!passwordEncoder.matches(request.currentPassword(), admin.getPasswordHash())) {
            messageService.logWarn(log, "log.auth.change_password.rejected", admin.getEmail(), "current_password_incorrect");
            throw new IllegalArgumentException(messageService.getMessage("error.auth.current_password_incorrect"));
        }

        if (passwordEncoder.matches(request.newPassword(), admin.getPasswordHash())) {
            messageService.logWarn(log, "log.auth.change_password.rejected", admin.getEmail(), "same_as_current");
            throw new IllegalArgumentException(messageService.getMessage("error.auth.new_password_same_as_current"));
        }

        admin.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userAdminRepository.save(admin);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        refreshTokenRepository.revokeAllActiveByUserAdminId(admin.getId(), now);
        revokeCurrentAccessTokenIfPresent(httpRequest, now, "PASSWORD_CHANGE");

        authCookieService.clearSessionCookies(httpResponse);
        SecurityContextHolder.clearContext();

        messageService.logInfo(log, "log.auth.change_password.success", admin.getEmail());
        return new ApiMessageResponse(messageService.getMessage("auth.change_password.success"));
    }

    @Transactional(readOnly = true)
    public AuthMeResponse getCurrentUser(AdminUserDetails principal) {
        UserAdmin admin = userAdminRepository.findByEmailIgnoreCase(principal.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("auth.account.not_found")));

        return new AuthMeResponse(
                admin.getId(),
                admin.getEmail(),
                admin.getRole(),
                admin.getCreatedAt(),
                admin.getUpdatedAt()
        );
    }

    private Optional<String> resolveRefreshToken(RefreshTokenRequest request, HttpServletRequest httpRequest) {
        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            return Optional.of(request.refreshToken().trim());
        }
        return authCookieService.extractRefreshToken(httpRequest);
    }

    private IssuedSession issueSession(
            UserAdmin admin,
            AdminUserDetails principal,
            UUID familyId,
            HttpServletResponse httpResponse
    ) {
        String accessToken = jwtService.generateToken(principal);
        long refreshExpirationMs = Math.max(60_000L, securityProperties.getJwt().getRefreshExpirationMs());
        String rawRefreshToken = TokenHashUtil.generateOpaqueToken();
        LocalDateTime refreshExpiresAt = LocalDateTime.now(ZoneOffset.UTC)
                .plus(Duration.ofMillis(refreshExpirationMs));

        RefreshToken savedToken = refreshTokenRepository.save(RefreshToken.builder()
                .userAdmin(admin)
                .tokenHash(TokenHashUtil.sha256Hex(rawRefreshToken))
                .familyId(familyId)
                .expiresAt(refreshExpiresAt)
                .revoked(false)
                .build());

        authCookieService.addSessionCookies(httpResponse, accessToken, rawRefreshToken);

        AuthLoginResponse response = new AuthLoginResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                Math.max(1L, refreshExpirationMs / 1000L),
                admin.getEmail(),
                admin.getRole()
        );
        return new IssuedSession(savedToken, response);
    }

    private void revokeCurrentAccessTokenIfPresent(HttpServletRequest request, LocalDateTime now, String reason) {
        Optional<String> accessTokenOpt = authCookieService.extractAccessToken(request);
        if (accessTokenOpt.isEmpty()) {
            return;
        }
        try {
            JwtService.ParsedToken parsed = jwtService.parseToken(accessTokenOpt.get());
            if (parsed.jti() == null || revokedAuthTokenRepository.existsByJti(parsed.jti())) {
                return;
            }
            userAdminRepository.findByEmailIgnoreCase(parsed.email()).ifPresent(admin ->
                    revokedAuthTokenRepository.save(RevokedAuthToken.builder()
                            .jti(parsed.jti())
                            .userAdmin(admin)
                            .expiresAt(parsed.expiresAt())
                            .revokedAt(now)
                            .reason(reason)
                            .build())
            );
        } catch (JwtException | IllegalArgumentException ex) {
            messageService.logDebug(log, "log.auth.jwt.rejected", request.getRequestURI(), ex.getMessage());
        }
    }

    private record IssuedSession(RefreshToken savedToken, AuthLoginResponse response) {
    }
}
