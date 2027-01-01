package com.joelsongho.portfolio_api.profile.controller;

import com.joelsongho.portfolio_api.profile.dto.PublicProfileResponse;
import com.joelsongho.portfolio_api.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/profile")
@RequiredArgsConstructor
@Tag(name = "Public Profile", description = "Public portfolio profile and visible social links")
public class PublicProfileController {

    private final ProfileService profileService;

    @GetMapping
    @Operation(summary = "Get public profile along with visible social links ordered by displayOrder")
    public ResponseEntity<PublicProfileResponse> getPublicProfile() {
        return ResponseEntity.ok(profileService.getPublicProfile());
    }
}
