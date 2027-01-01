package com.joelsongho.portfolio_api.skill.controller;

import com.joelsongho.portfolio_api.common.config.OpenApiConfig;
import com.joelsongho.portfolio_api.skill.dto.SkillResponse;
import com.joelsongho.portfolio_api.skill.repository.SkillRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/skills")
@RequiredArgsConstructor
@Tag(name = "Admin Skills", description = "Admin listing of skills for project association")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class AdminSkillController {

    private final SkillRepository skillRepository;

    @GetMapping
    @Operation(summary = "List all skills ordered by category and displayOrder")
    public ResponseEntity<List<SkillResponse>> listAll() {
        List<SkillResponse> skills = skillRepository.findAllByOrderByCategoryAscDisplayOrderAsc()
                .stream()
                .map(SkillResponse::from)
                .toList();
        return ResponseEntity.ok(skills);
    }
}
