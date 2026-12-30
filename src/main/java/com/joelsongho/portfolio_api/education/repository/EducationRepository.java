package com.joelsongho.portfolio_api.education.repository;

import com.joelsongho.portfolio_api.education.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EducationRepository extends JpaRepository<Education, Long> {

    List<Education> findAllByOrderByDisplayOrderAscStartDateDesc();

    List<Education> findByVisibleTrueOrderByDisplayOrderAscStartDateDesc();

    boolean existsByInstitutionIgnoreCaseAndDegreeFrIgnoreCaseAndStartDate(
            String institution,
            String degreeFr,
            LocalDate startDate
    );
}
