package com.joelsongho.portfolio_api.repository;

import com.joelsongho.portfolio_api.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EducationRepository extends JpaRepository<Education, Long> {

    List<Education> findAllByOrderByDisplayOrderAscStartDateDesc();

    List<Education> findByVisibleTrueOrderByDisplayOrderAscStartDateDesc();
}
