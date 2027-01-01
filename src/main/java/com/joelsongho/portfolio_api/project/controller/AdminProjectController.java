package com.joelsongho.portfolio_api.project.controller;

import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import com.joelsongho.portfolio_api.media.dto.MediaUploadResponse;
import com.joelsongho.portfolio_api.media.service.MediaService;
import com.joelsongho.portfolio_api.project.dto.ProjectFeaturedRequest;
import com.joelsongho.portfolio_api.project.dto.ProjectPublishRequest;
import com.joelsongho.portfolio_api.project.dto.ProjectReorderRequest;
import com.joelsongho.portfolio_api.project.dto.ProjectRequest;
import com.joelsongho.portfolio_api.project.dto.ProjectResponse;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import com.joelsongho.portfolio_api.project.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
@Tag(name = "Admin Projects", description = "CRUD management of portfolio projects, visibility, featured state, ordering, skills, and cover images")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class AdminProjectController {

    private final ProjectService projectService;
    private final MediaService mediaService;

    @GetMapping
    @Operation(summary = "List all projects (published and drafts) ordered by displayOrder")
    public ResponseEntity<List<ProjectResponse>> listAll(
            @RequestParam(value = "published", required = false) Boolean published,
            @RequestParam(value = "category", required = false) ProjectCategory category,
            @RequestParam(value = "q", required = false) String q
    ) {
        return ResponseEntity.ok(projectService.listAdmin(published, category, q));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a project by ID including its skills")
    public ResponseEntity<ProjectResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getAdminById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new project with bilingual content and skill associations")
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing project and its skill associations")
    public ResponseEntity<ProjectResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest request
    ) {
        return ResponseEntity.ok(projectService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    @Operation(summary = "Set or toggle a project's published state")
    public ResponseEntity<ProjectResponse> updatePublish(
            @PathVariable Long id,
            @RequestBody(required = false) ProjectPublishRequest request
    ) {
        Boolean published = request != null ? request.published() : null;
        return ResponseEntity.ok(projectService.updatePublished(id, published));
    }

    @PatchMapping("/{id}/featured")
    @Operation(summary = "Set or toggle a project's featured state")
    public ResponseEntity<ProjectResponse> updateFeatured(
            @PathVariable Long id,
            @RequestBody(required = false) ProjectFeaturedRequest request
    ) {
        Boolean featured = request != null ? request.featured() : null;
        return ResponseEntity.ok(projectService.updateFeatured(id, featured));
    }

    @PatchMapping("/reorder")
    @Operation(summary = "Batch update displayOrder values for projects")
    public ResponseEntity<List<ProjectResponse>> reorder(@Valid @RequestBody ProjectReorderRequest request) {
        return ResponseEntity.ok(projectService.reorder(request));
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a cover image to Cloudinary and persist its URL on the project")
    public ResponseEntity<ProjectResponse> uploadCoverImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        projectService.assertExists(id);
        MediaUploadResponse uploaded = mediaService.uploadImage(file, null);
        return ResponseEntity.ok(projectService.updateCoverImageUrl(id, uploaded.url()));
    }
}
