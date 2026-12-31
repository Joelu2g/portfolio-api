package com.joelsongho.portfolio_api.auth.controller;

import com.joelsongho.portfolio_api.auth.dto.AuthLoginRequest;
import com.joelsongho.portfolio_api.auth.dto.AuthLoginResponse;
import com.joelsongho.portfolio_api.auth.dto.AuthMeResponse;
import com.joelsongho.portfolio_api.auth.security.AdminUserDetails;
import com.joelsongho.portfolio_api.auth.service.AuthService;
import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Authentication", description = "Connexion administrateur JWT et profil connecté")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Authentifier un administrateur et obtenir un jeton JWT")
    public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Récupérer les informations de l'administrateur authentifié")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<AuthMeResponse> me(@AuthenticationPrincipal AdminUserDetails currentUser) {
        if (currentUser == null) {
            throw new InsufficientAuthenticationException("Authentication is required.");
        }
        return ResponseEntity.ok(authService.getCurrentUser(currentUser));
    }
}
