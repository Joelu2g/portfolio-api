package com.joelsongho.portfolio_api.skill.dto;

import com.joelsongho.portfolio_api.skill.entity.Skill;
import com.joelsongho.portfolio_api.skill.enums.SkillCategory;

public record SkillResponse(
        Long id,
        String name,
        SkillCategory category,
        int displayOrder,
        boolean visible
) {
    public static SkillResponse from(Skill skill) {
        return new SkillResponse(
                skill.getId(),
                skill.getName(),
                skill.getCategory(),
                skill.getDisplayOrder(),
                skill.isVisible()
        );
    }
}
