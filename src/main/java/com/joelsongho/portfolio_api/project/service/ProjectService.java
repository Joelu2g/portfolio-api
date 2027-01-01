package com.joelsongho.portfolio_api.project.service;

import com.joelsongho.portfolio_api.common.exception.ConflictException;
import com.joelsongho.portfolio_api.common.exception.ResourceNotFoundException;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import com.joelsongho.portfolio_api.project.dto.ProjectReorderRequest;
import com.joelsongho.portfolio_api.project.dto.ProjectRequest;
import com.joelsongho.portfolio_api.project.dto.ProjectResponse;
import com.joelsongho.portfolio_api.project.entity.Project;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import com.joelsongho.portfolio_api.project.repository.ProjectRepository;
import com.joelsongho.portfolio_api.skill.entity.Skill;
import com.joelsongho.portfolio_api.skill.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;
    private final MessageService messageService;

    @Transactional(readOnly = true)
    public List<ProjectResponse> listPublic(ProjectCategory category, Boolean featured, String query) {
        String normalizedQuery = normalizeQuery(query);
        return projectRepository.findByPublishedTrueOrderByDisplayOrderAscCreatedAtDesc()
                .stream()
                .filter(project -> category == null || project.getCategory() == category)
                .filter(project -> featured == null || project.isFeatured() == featured)
                .filter(project -> matchesQuery(project, normalizedQuery))
                .map(ProjectResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getPublicBySlug(String slug) {
        String normalizedSlug = slug == null ? "" : slug.trim();
        Project project = projectRepository.findBySlugIgnoreCaseAndPublishedTrue(normalizedSlug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));
        return ProjectResponse.from(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listAdmin(Boolean published, ProjectCategory category, String query) {
        String normalizedQuery = normalizeQuery(query);
        return projectRepository.findAllByOrderByDisplayOrderAscCreatedAtDesc()
                .stream()
                .filter(project -> published == null || project.isPublished() == published)
                .filter(project -> category == null || project.getCategory() == category)
                .filter(project -> matchesQuery(project, normalizedQuery))
                .map(ProjectResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getAdminById(Long id) {
        Project project = projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));
        return ProjectResponse.from(project);
    }

    @Transactional(readOnly = true)
    public void assertExists(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException(messageService.getMessage("error.project.not_found"));
        }
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        String normalizedSlug = normalizeSlug(request.slug());
        if (projectRepository.existsBySlugIgnoreCase(normalizedSlug)) {
            throw new ConflictException(messageService.getMessage("error.project.slug_exists"));
        }

        List<Skill> skills = resolveSkills(request.skillIds());

        Project project = Project.builder()
                .slug(normalizedSlug)
                .titleFr(request.titleFr().trim())
                .titleEn(request.titleEn().trim())
                .summaryFr(request.summaryFr().trim())
                .summaryEn(request.summaryEn().trim())
                .descriptionFr(trimToNull(request.descriptionFr()))
                .descriptionEn(trimToNull(request.descriptionEn()))
                .category(request.category())
                .status(request.status())
                .roleFr(trimToNull(request.roleFr()))
                .roleEn(trimToNull(request.roleEn()))
                .techStack(trimToNull(request.techStack()))
                .githubUrl(trimToNull(request.githubUrl()))
                .liveUrl(trimToNull(request.liveUrl()))
                .imageUrl(trimToNull(request.imageUrl()))
                .architectureDiagram(trimToNull(request.architectureDiagram()))
                .featured(request.featured())
                .published(request.published())
                .displayOrder(request.displayOrder())
                .build();

        for (Skill skill : skills) {
            project.addSkill(skill);
        }

        Project saved = projectRepository.saveAndFlush(project);
        messageService.logInfo(log, "log.project.created", saved.getId(), saved.getSlug());
        return ProjectResponse.from(saved);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project existing = projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));

        String normalizedSlug = normalizeSlug(request.slug());
        if (projectRepository.existsBySlugIgnoreCaseAndIdNot(normalizedSlug, id)) {
            throw new ConflictException(messageService.getMessage("error.project.slug_exists"));
        }

        List<Skill> skills = resolveSkills(request.skillIds());

        existing.setSlug(normalizedSlug);
        existing.setTitleFr(request.titleFr().trim());
        existing.setTitleEn(request.titleEn().trim());
        existing.setSummaryFr(request.summaryFr().trim());
        existing.setSummaryEn(request.summaryEn().trim());
        existing.setDescriptionFr(trimToNull(request.descriptionFr()));
        existing.setDescriptionEn(trimToNull(request.descriptionEn()));
        existing.setCategory(request.category());
        existing.setStatus(request.status());
        existing.setRoleFr(trimToNull(request.roleFr()));
        existing.setRoleEn(trimToNull(request.roleEn()));
        existing.setTechStack(trimToNull(request.techStack()));
        existing.setGithubUrl(trimToNull(request.githubUrl()));
        existing.setLiveUrl(trimToNull(request.liveUrl()));
        existing.setImageUrl(trimToNull(request.imageUrl()));
        existing.setArchitectureDiagram(trimToNull(request.architectureDiagram()));
        existing.setFeatured(request.featured());
        existing.setPublished(request.published());
        existing.setDisplayOrder(request.displayOrder());

        existing.clearSkills();
        for (Skill skill : skills) {
            existing.addSkill(skill);
        }

        Project saved = projectRepository.saveAndFlush(existing);
        messageService.logInfo(log, "log.project.updated", saved.getId(), saved.getSlug());
        return ProjectResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Project existing = projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));

        existing.clearSkills();
        projectRepository.delete(existing);
        projectRepository.flush();
        messageService.logInfo(log, "log.project.deleted", id);
    }

    @Transactional
    public ProjectResponse updatePublished(Long id, Boolean published) {
        Project existing = projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));

        boolean nextValue = published != null ? published : !existing.isPublished();
        existing.setPublished(nextValue);

        Project saved = projectRepository.saveAndFlush(existing);
        messageService.logInfo(log, "log.project.publish_updated", saved.getId(), saved.isPublished());
        return ProjectResponse.from(saved);
    }

    @Transactional
    public ProjectResponse updateFeatured(Long id, Boolean featured) {
        Project existing = projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));

        boolean nextValue = featured != null ? featured : !existing.isFeatured();
        existing.setFeatured(nextValue);

        Project saved = projectRepository.saveAndFlush(existing);
        messageService.logInfo(log, "log.project.featured_updated", saved.getId(), saved.isFeatured());
        return ProjectResponse.from(saved);
    }

    @Transactional
    public List<ProjectResponse> reorder(ProjectReorderRequest request) {
        Map<Long, Integer> orderById = new LinkedHashMap<>();
        for (ProjectReorderRequest.OrderItem item : request.items()) {
            orderById.put(item.id(), item.displayOrder());
        }

        List<Project> projects = projectRepository.findAllById(orderById.keySet());
        if (projects.size() != orderById.size()) {
            throw new ResourceNotFoundException(messageService.getMessage("error.project.not_found"));
        }

        for (Project project : projects) {
            project.setDisplayOrder(orderById.get(project.getId()));
        }
        projectRepository.saveAllAndFlush(projects);
        messageService.logInfo(log, "log.project.reordered", projects.size());

        return projectRepository.findAllByOrderByDisplayOrderAscCreatedAtDesc()
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }

    @Transactional
    public ProjectResponse updateCoverImageUrl(Long id, String imageUrl) {
        Project existing = projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.project.not_found")));

        existing.setImageUrl(trimToNull(imageUrl));
        Project saved = projectRepository.saveAndFlush(existing);
        messageService.logInfo(log, "log.project.cover_updated", saved.getId());
        return ProjectResponse.from(saved);
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        Set<Long> uniqueIds = skillIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (uniqueIds.isEmpty()) {
            return List.of();
        }

        Map<Long, Skill> foundById = skillRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));

        if (foundById.size() != uniqueIds.size()) {
            throw new IllegalArgumentException(messageService.getMessage("error.project.skills_not_found"));
        }

        return uniqueIds.stream()
                .map(foundById::get)
                .toList();
    }

    private static boolean matchesQuery(Project project, String normalizedQuery) {
        if (normalizedQuery == null) {
            return true;
        }
        if (containsIgnoreCase(project.getSlug(), normalizedQuery)
                || containsIgnoreCase(project.getTitleFr(), normalizedQuery)
                || containsIgnoreCase(project.getTitleEn(), normalizedQuery)
                || containsIgnoreCase(project.getSummaryFr(), normalizedQuery)
                || containsIgnoreCase(project.getSummaryEn(), normalizedQuery)
                || containsIgnoreCase(project.getDescriptionFr(), normalizedQuery)
                || containsIgnoreCase(project.getDescriptionEn(), normalizedQuery)
                || containsIgnoreCase(project.getRoleFr(), normalizedQuery)
                || containsIgnoreCase(project.getRoleEn(), normalizedQuery)
                || containsIgnoreCase(project.getTechStack(), normalizedQuery)) {
            return true;
        }
        if (project.getSkills() != null) {
            for (Skill skill : project.getSkills()) {
                if (containsIgnoreCase(skill.getName(), normalizedQuery)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private static String normalizeQuery(String query) {
        if (query == null) {
            return null;
        }
        String trimmed = query.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeSlug(String slug) {
        return slug.trim().toLowerCase(Locale.ROOT);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
