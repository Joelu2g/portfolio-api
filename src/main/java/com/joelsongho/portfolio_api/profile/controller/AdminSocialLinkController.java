package com.joelsongho.portfolio_api.profile.controller;

import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import com.joelsongho.portfolio_api.profile.dto.SocialLinkRequest;
import com.joelsongho.portfolio_api.profile.dto.SocialLinkResponse;
import com.joelsongho.portfolio_api.profile.service.SocialLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/social-links")
@RequiredArgsConstructor
@Tag(name = "Admin Social Links", description = "CRUD management of portfolio social links")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class AdminSocialLinkController {

    private final SocialLinkService socialLinkService;

    @GetMapping
    @Operation(summary = "List all social links ordered by displayOrder")
    public ResponseEntity<List<SocialLinkResponse>> listAll() {
        return ResponseEntity.ok(socialLinkService.getAllAdmin());
    }

    @PostMapping
    @Operation(summary = "Create a social link")
    public ResponseEntity<SocialLinkResponse> create(@Valid @RequestBody SocialLinkRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(socialLinkService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing social link")
    public ResponseEntity<SocialLinkResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SocialLinkRequest request
    ) {
        return ResponseEntity.ok(socialLinkService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a social link")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        socialLinkService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
