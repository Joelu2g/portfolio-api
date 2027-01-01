package com.joelsongho.portfolio_api.media.controller;

import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import com.joelsongho.portfolio_api.media.dto.MediaUploadResponse;
import com.joelsongho.portfolio_api.media.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/media")
@RequiredArgsConstructor
@Tag(name = "Admin Media", description = "Upload images and bilingual CV PDFs to Cloudinary")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class AdminMediaController {

    private final MediaService mediaService;

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an image (JPEG/PNG/WebP/GIF, max 50 MB) to Cloudinary; pass target=hero to update profile heroImageUrl")
    public ResponseEntity<MediaUploadResponse> uploadImage(
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "Optional target (e.g. 'hero' to save the URL directly in profile.heroImageUrl)")
            @RequestParam(value = "target", required = false) String target
    ) {
        return ResponseEntity.ok(mediaService.uploadImage(file, target));
    }

    @PostMapping(value = "/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a CV PDF (application/pdf, max 50 MB) for FR or EN and persist its URL in profile")
    public ResponseEntity<MediaUploadResponse> uploadCv(
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "CV language: 'fr' or 'en'", required = true)
            @RequestParam("lang") String lang
    ) {
        return ResponseEntity.ok(mediaService.uploadCv(file, lang));
    }
}
