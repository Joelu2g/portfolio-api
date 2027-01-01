package com.joelsongho.portfolio_api.project.repository;

import com.joelsongho.portfolio_api.project.entity.Project;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = "skills")
    Optional<Project> findWithSkillsById(Long id);

    @EntityGraph(attributePaths = "skills")
    Optional<Project> findBySlugIgnoreCase(String slug);

    @EntityGraph(attributePaths = "skills")
    Optional<Project> findBySlugIgnoreCaseAndPublishedTrue(String slug);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);

    @EntityGraph(attributePaths = "skills")
    List<Project> findAllByOrderByDisplayOrderAscCreatedAtDesc();

    @EntityGraph(attributePaths = "skills")
    List<Project> findByPublishedTrueOrderByDisplayOrderAscCreatedAtDesc();

    @EntityGraph(attributePaths = "skills")
    List<Project> findByPublishedTrueAndFeaturedTrueOrderByDisplayOrderAsc();

    @EntityGraph(attributePaths = "skills")
    List<Project> findByPublishedTrueAndCategoryOrderByDisplayOrderAsc(ProjectCategory category);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN FETCH p.skills
            WHERE p.published = true
              AND EXISTS (
                  SELECT 1 FROM Project p2
                  JOIN p2.skills s
                  WHERE p2.id = p.id
                    AND s.id = :skillId
              )
            ORDER BY p.displayOrder ASC
            """)
    List<Project> findByPublishedTrueAndSkillsIdOrderByDisplayOrderAsc(@Param("skillId") Long skillId);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN FETCH p.skills
            WHERE p.published = true
              AND (EXISTS (
                      SELECT 1 FROM Project p2
                      JOIN p2.skills s
                      WHERE p2.id = p.id
                        AND LOWER(s.name) LIKE LOWER(CONCAT('%', :technology, '%'))
                  )
                  OR LOWER(p.techStack) LIKE LOWER(CONCAT('%', :technology, '%')))
            ORDER BY p.displayOrder ASC
            """)
    List<Project> searchPublishedByTechnology(@Param("technology") String technology);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN FETCH p.skills
            WHERE p.published = true
              AND p.category = :category
              AND (EXISTS (
                      SELECT 1 FROM Project p2
                      JOIN p2.skills s
                      WHERE p2.id = p.id
                        AND LOWER(s.name) LIKE LOWER(CONCAT('%', :technology, '%'))
                  )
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
