package com.joelsongho.portfolio_api.skill.repository;

import com.joelsongho.portfolio_api.skill.entity.Skill;
import com.joelsongho.portfolio_api.skill.enums.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findAllByOrderByCategoryAscDisplayOrderAsc();

    List<Skill> findByVisibleTrueOrderByCategoryAscDisplayOrderAsc();

    List<Skill> findByVisibleTrueAndCategoryOrderByDisplayOrderAsc(SkillCategory category);

    Optional<Skill> findByNameIgnoreCaseAndCategory(String name, SkillCategory category);

    boolean existsByNameIgnoreCaseAndCategory(String name, SkillCategory category);
}
