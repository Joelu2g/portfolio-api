package com.joelsongho.portfolio_api.profile.controller;

import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import com.joelsongho.portfolio_api.profile.dto.ProfileResponse;
import com.joelsongho.portfolio_api.profile.dto.ProfileUpdateRequest;
import com.joelsongho.portfolio_api.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/profile")
@RequiredArgsConstructor
@Tag(name = "Admin Profile", description = "Manage bilingual portfolio profile")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class AdminProfileController {

    private final ProfileService profileService;

    @GetMapping
    @Operation(summary = "Get current admin profile")
    public ResponseEntity<ProfileResponse> getProfile() {
        return ResponseEntity.ok(profileService.getAdminProfile());
    }

    @PutMapping
    @Operation(summary = "Create or update portfolio profile (bilingual fields, availability, public email, hero image)")
    public ResponseEntity<ProfileResponse> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(profileService.upsertProfile(request));
    }
}
