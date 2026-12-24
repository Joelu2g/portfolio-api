package com.joelsongho.portfolio_api.repository;

import com.joelsongho.portfolio_api.entity.Experience;
import com.joelsongho.portfolio_api.enums.ExperienceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findAllByOrderByDisplayOrderAscStartDateDesc();

    List<Experience> findByVisibleTrueOrderByDisplayOrderAscStartDateDesc();

    List<Experience> findByVisibleTrueAndTypeOrderByDisplayOrderAscStartDateDesc(ExperienceType type);
}
