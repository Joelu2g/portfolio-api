package com.joelsongho.portfolio_api.skill.controller;

import com.joelsongho.portfolio_api.skill.dto.SkillResponse;
import com.joelsongho.portfolio_api.skill.repository.SkillRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/skills")
@RequiredArgsConstructor
@Tag(name = "Public Skills", description = "Public visible portfolio skills")
public class PublicSkillController {

    private final SkillRepository skillRepository;

    @GetMapping
    @Operation(summary = "List visible skills ordered by category and displayOrder")
    public ResponseEntity<List<SkillResponse>> listVisible() {
        List<SkillResponse> skills = skillRepository.findByVisibleTrueOrderByCategoryAscDisplayOrderAsc()
                .stream()
                .map(SkillResponse::from)
                .toList();
        return ResponseEntity.ok(skills);
    }
}
