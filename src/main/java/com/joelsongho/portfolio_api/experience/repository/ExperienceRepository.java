package com.joelsongho.portfolio_api.experience.repository;

import com.joelsongho.portfolio_api.experience.entity.Experience;
import com.joelsongho.portfolio_api.experience.enums.ExperienceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findAllByOrderByDisplayOrderAscStartDateDesc();

    List<Experience> findByVisibleTrueOrderByDisplayOrderAscStartDateDesc();

    List<Experience> findByVisibleTrueAndTypeOrderByDisplayOrderAscStartDateDesc(ExperienceType type);

    boolean existsByOrganizationIgnoreCaseAndRoleFrIgnoreCaseAndStartDate(
            String organization,
            String roleFr,
            LocalDate startDate
    );
}
