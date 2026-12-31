package com.joelsongho.portfolio_api.auth.service;

import com.joelsongho.portfolio_api.auth.dto.AuthLoginRequest;
import com.joelsongho.portfolio_api.auth.dto.AuthLoginResponse;
import com.joelsongho.portfolio_api.auth.dto.AuthMeResponse;
import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.repository.UserAdminRepository;
import com.joelsongho.portfolio_api.auth.security.AdminUserDetails;
import com.joelsongho.portfolio_api.auth.security.JwtService;
import com.joelsongho.portfolio_api.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserAdminRepository userAdminRepository;

    public AuthLoginResponse login(AuthLoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        AdminUserDetails principal = (AdminUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);

        return new AuthLoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                principal.getEmail(),
                principal.getRole()
        );
    }

    @Transactional(readOnly = true)
    public AuthMeResponse getCurrentUser(AdminUserDetails principal) {
        UserAdmin admin = userAdminRepository.findByEmailIgnoreCase(principal.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated admin account not found."));

        return new AuthMeResponse(
                admin.getId(),
                admin.getEmail(),
                admin.getRole(),
                admin.getCreatedAt(),
                admin.getUpdatedAt()
        );
    }
}
