package com.joelsongho.portfolio_api.project.controller;

import com.joelsongho.portfolio_api.project.dto.ProjectResponse;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import com.joelsongho.portfolio_api.project.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/projects")
@RequiredArgsConstructor
@Tag(name = "Public Projects", description = "Public published projects catalog with filters and search")
public class PublicProjectController {

    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "List published projects ordered by displayOrder with optional category, featured, and keyword (q) filters")
    public ResponseEntity<List<ProjectResponse>> listPublished(
            @Parameter(description = "Optional project category filter")
            @RequestParam(value = "category", required = false) ProjectCategory category,
            @Parameter(description = "Optional featured flag filter")
            @RequestParam(value = "featured", required = false) Boolean featured,
            @Parameter(description = "Optional keyword search across titles, summaries, descriptions, tech stack, and skills")
            @RequestParam(value = "q", required = false) String q
    ) {
        return ResponseEntity.ok(projectService.listPublic(category, featured, q));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get a published project by slug including associated skills (404 if missing or unpublished)")
    public ResponseEntity<ProjectResponse> getPublishedBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(projectService.getPublicBySlug(slug));
    }
}
