package com.joelsongho.portfolio_api.auth.controller;

import com.joelsongho.portfolio_api.auth.dto.ApiMessageResponse;
import com.joelsongho.portfolio_api.auth.dto.AuthLoginRequest;
import com.joelsongho.portfolio_api.auth.dto.AuthLoginResponse;
import com.joelsongho.portfolio_api.auth.dto.AuthMeResponse;
import com.joelsongho.portfolio_api.auth.dto.ChangePasswordRequest;
import com.joelsongho.portfolio_api.auth.dto.RefreshTokenRequest;
import com.joelsongho.portfolio_api.auth.security.AdminUserDetails;
import com.joelsongho.portfolio_api.auth.service.AuthService;
import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "JWT & cookie authentication, refresh token rotation, and password management")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Authenticate admin and issue JWT + refresh token (sets cookies and auto-loads Bearer in Swagger)")
    public ResponseEntity<AuthLoginResponse> login(
            @Valid @RequestBody AuthLoginRequest request,
            HttpServletResponse httpResponse
    ) {
        return ResponseEntity.ok(authService.login(request, httpResponse));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token (read from HttpOnly cookie or optional body) and issue fresh tokens")
    public ResponseEntity<AuthLoginResponse> refresh(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        return ResponseEntity.ok(authService.refresh(request, httpRequest, httpResponse));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke current refresh and access tokens and clear session cookies")
    public ResponseEntity<ApiMessageResponse> logout(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        return ResponseEntity.ok(authService.logout(request, httpRequest, httpResponse));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Update password for the authenticated admin and revoke existing sessions")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<ApiMessageResponse> changePassword(
            @AuthenticationPrincipal AdminUserDetails currentUser,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        if (currentUser == null) {
            throw new InsufficientAuthenticationException("Authentication is required.");
        }
        return ResponseEntity.ok(authService.changePassword(currentUser, request, httpRequest, httpResponse));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the currently authenticated admin account")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<AuthMeResponse> me(@AuthenticationPrincipal AdminUserDetails currentUser) {
        if (currentUser == null) {
            throw new InsufficientAuthenticationException("Authentication is required.");
        }
        return ResponseEntity.ok(authService.getCurrentUser(currentUser));
    }
}
