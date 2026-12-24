package com.joelsongho.portfolio_api.project.repository;

import com.joelsongho.portfolio_api.project.entity.Project;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findBySlug(String slug);

    Optional<Project> findBySlugAndPublishedTrue(String slug);

    boolean existsBySlug(String slug);

    List<Project> findAllByOrderByDisplayOrderAscCreatedAtDesc();

    List<Project> findByPublishedTrueOrderByDisplayOrderAscCreatedAtDesc();

    List<Project> findByPublishedTrueAndFeaturedTrueOrderByDisplayOrderAsc();

    List<Project> findByPublishedTrueAndCategoryOrderByDisplayOrderAsc(ProjectCategory category);

    List<Project> findByPublishedTrueAndSkillsIdOrderByDisplayOrderAsc(Long skillId);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.skills s
            WHERE p.published = true
              AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :technology, '%'))
                   OR LOWER(p.techStack) LIKE LOWER(CONCAT('%', :technology, '%')))
            ORDER BY p.displayOrder ASC
            """)
    List<Project> searchPublishedByTechnology(@Param("technology") String technology);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.skills s
            WHERE p.published = true
              AND p.category = :category
              AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :technology, '%'))
                   OR LOWER(p.techStack) LIKE LOWER(CONCAT('%', :technology, '%')))
            ORDER BY p.displayOrder ASC
            """)
    List<Project> searchPublishedByCategoryAndTechnology(
            @Param("category") ProjectCategory category,
            @Param("technology") String technology
    );

    long countByPublishedTrue();

    long countByPublishedTrueAndFeaturedTrue();
}
