package com.joelsongho.portfolio_api.project.dto;

import com.joelsongho.portfolio_api.project.entity.Project;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import com.joelsongho.portfolio_api.project.enums.ProjectStatus;
import com.joelsongho.portfolio_api.skill.dto.SkillResponse;
import com.joelsongho.portfolio_api.skill.entity.Skill;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record ProjectResponse(
        Long id,
        String slug,
        String titleFr,
        String titleEn,
        String summaryFr,
        String summaryEn,
        String descriptionFr,
        String descriptionEn,
        ProjectCategory category,
        ProjectStatus status,
        String roleFr,
        String roleEn,
        String techStack,
        String githubUrl,
        String liveUrl,
        String imageUrl,
        String architectureDiagram,
        boolean featured,
        boolean published,
        int displayOrder,
        List<SkillResponse> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    private static final Comparator<Skill> SKILL_COMPARATOR = Comparator
            .comparingInt(Skill::getDisplayOrder)
            .thenComparing(Skill::getName, String.CASE_INSENSITIVE_ORDER);

    public static ProjectResponse from(Project project) {
        List<SkillResponse> sortedSkills = project.getSkills() == null
                ? List.of()
                : project.getSkills().stream()
                .sorted(SKILL_COMPARATOR)
                .map(SkillResponse::from)
                .toList();

        return new ProjectResponse(
                project.getId(),
                project.getSlug(),
                project.getTitleFr(),
                project.getTitleEn(),
                project.getSummaryFr(),
                project.getSummaryEn(),
                project.getDescriptionFr(),
                project.getDescriptionEn(),
                project.getCategory(),
                project.getStatus(),
                project.getRoleFr(),
                project.getRoleEn(),
                project.getTechStack(),
                project.getGithubUrl(),
                project.getLiveUrl(),
                project.getImageUrl(),
                project.getArchitectureDiagram(),
                project.isFeatured(),
                project.isPublished(),
                project.getDisplayOrder(),
                sortedSkills,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
