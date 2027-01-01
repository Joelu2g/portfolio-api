package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.media.service.MediaStorageService;
import com.joelsongho.portfolio_api.skill.entity.Skill;
import com.joelsongho.portfolio_api.skill.enums.SkillCategory;
import com.joelsongho.portfolio_api.skill.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProjectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SkillRepository skillRepository;

    @MockitoBean
    private MediaStorageService mediaStorageService;

    @Test
    void shouldRejectUnauthenticatedCallsToAdminProjects() throws Exception {
        mockMvc.perform(get("/api/admin/projects"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/admin/projects/1/publish"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void shouldEnforceSlugUniquenessWith409Conflict() throws Exception {
        String firstPayload = projectPayload(
                "sample-erp",
                "ERP Métier",
                "Business ERP",
                "PROFESSIONAL",
                "IN_PRODUCTION",
                true,
                true,
                1,
                List.of()
        );

        MvcResult created = mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("sample-erp"))
                .andReturn();
        long firstId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate slug with different casing -> 409 Conflict
        String duplicatePayload = projectPayload(
                "SAMPLE-ERP",
                "Autre Projet",
                "Other Project",
                "PROFESSIONAL",
                "ONLINE",
                false,
                true,
                2,
                List.of()
        );
        mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Create second project with a unique slug, then try updating it to collide with first -> 409
        MvcResult secondCreated = mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload(
                                "second-project",
                                "Projet Deux",
                                "Second Project",
                                "ACADEMIC",
                                "COMPLETED",
                                false,
                                true,
                                2,
                                List.of()
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        long secondId = objectMapper.readTree(secondCreated.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/admin/projects/" + secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Updating first project keeping its own slug succeeds
        mockMvc.perform(put("/api/admin/projects/" + firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("sample-erp"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void shouldNeverExposeDraftProjectsPubliclyAndTogglePublishAndFeatured() throws Exception {
        MvcResult draftResult = mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload(
                                "secret-draft",
                                "Brouillon Interne",
                                "Internal Draft",
                                "CONCEPTS_ANALYSIS",
                                "CONCEPT",
                                false,
                                false,
                                1,
                                List.of()
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.published").value(false))
                .andReturn();
        long draftId = objectMapper.readTree(draftResult.getResponse().getContentAsString()).get("id").asLong();

        // Draft must not appear in public list and must return 404 on /api/public/projects/{slug}
        mockMvc.perform(get("/api/public/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/public/projects/secret-draft"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Admin still sees draft in /api/admin/projects
        mockMvc.perform(get("/api/admin/projects").param("published", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].slug").value("secret-draft"));

        // Publish via PATCH -> immediately accessible publicly
        mockMvc.perform(patch("/api/admin/projects/" + draftId + "/publish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"published\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.published").value(true));

        mockMvc.perform(get("/api/public/projects/secret-draft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("secret-draft"))
                .andExpect(jsonPath("$.published").value(true));

        // Toggle featured via PATCH without body
        mockMvc.perform(patch("/api/admin/projects/" + draftId + "/featured"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.featured").value(true));

        // Unpublish via PATCH toggle without body -> hidden again (404)
        mockMvc.perform(patch("/api/admin/projects/" + draftId + "/publish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.published").value(false));

        mockMvc.perform(get("/api/public/projects/secret-draft"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void shouldFilterPublicProjectsByCategoryFeaturedKeywordAndManageSkillsAndOrder() throws Exception {
        Skill springSkill = skillRepository.saveAndFlush(Skill.builder()
                .name("Spring Boot")
                .category(SkillCategory.BACKEND)
                .displayOrder(1)
                .visible(true)
                .build());
        Skill reactSkill = skillRepository.saveAndFlush(Skill.builder()
                .name("React")
                .category(SkillCategory.FRONTEND)
                .displayOrder(2)
                .visible(true)
                .build());
        Skill pythonSkill = skillRepository.saveAndFlush(Skill.builder()
                .name("Python")
                .category(SkillCategory.INTEGRATIONS_AI)
                .displayOrder(3)
                .visible(true)
                .build());

        // Reject unknown skill IDs with 400
        mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload(
                                "bad-skill-project",
                                "Projet",
                                "Project",
                                "DATA_AI",
                                "IN_PROGRESS",
                                false,
                                true,
                                1,
                                List.of(999999L)
                        )))
                .andExpect(status().isBadRequest());

        // Create two published projects with distinct categories, skills, featured flags, and displayOrder
        MvcResult firstRes = mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload(
                                "alpha-platform",
                                "Plateforme Alpha",
                                "Alpha Platform",
                                "PROFESSIONAL",
                                "IN_PRODUCTION",
                                true,
                                true,
                                2,
                                List.of(springSkill.getId(), reactSkill.getId())
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skills.length()").value(2))
                .andReturn();
        long alphaId = objectMapper.readTree(firstRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult secondRes = mockMvc.perform(post("/api/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload(
                                "ai-assistant",
                                "Assistant IA",
                                "AI Assistant",
                                "DATA_AI",
                                "IN_ANALYSIS",
                                false,
                                true,
                                1,
                                List.of(pythonSkill.getId())
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        long aiId = objectMapper.readTree(secondRes.getResponse().getContentAsString()).get("id").asLong();

        // Ordered by displayOrder ASC: ai-assistant (1) then alpha-platform (2)
        mockMvc.perform(get("/api/public/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].slug").value("ai-assistant"))
                .andExpect(jsonPath("$[1].slug").value("alpha-platform"));

        // Filter by category
        mockMvc.perform(get("/api/public/projects").param("category", "DATA_AI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].slug").value("ai-assistant"));

        // Filter by featured
        mockMvc.perform(get("/api/public/projects").param("featured", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].slug").value("alpha-platform"));

        // Search by linked skill name (q=python)
        mockMvc.perform(get("/api/public/projects").param("q", "python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].slug").value("ai-assistant"));

        // Public detail returns associated skills sorted by displayOrder
        mockMvc.perform(get("/api/public/projects/alpha-platform"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills.length()").value(2))
                .andExpect(jsonPath("$.skills[0].name").value("Spring Boot"))
                .andExpect(jsonPath("$.skills[1].name").value("React"));

        // Update project skills via PUT (replace with Python only)
        mockMvc.perform(put("/api/admin/projects/" + alphaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectPayload(
                                "alpha-platform",
                                "Plateforme Alpha",
                                "Alpha Platform",
                                "PROFESSIONAL",
                                "IN_PRODUCTION",
                                true,
                                true,
                                2,
                                List.of(pythonSkill.getId())
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills.length()").value(1))
                .andExpect(jsonPath("$.skills[0].name").value("Python"));

        // Reorder projects so alpha-platform comes before ai-assistant
        mockMvc.perform(patch("/api/admin/projects/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [
                                    { "id": %d, "displayOrder": 0 },
                                    { "id": %d, "displayOrder": 5 }
                                  ]
                                }
                                """.formatted(alphaId, aiId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("alpha-platform"))
                .andExpect(jsonPath("$[1].slug").value("ai-assistant"));

        // Upload cover image for alpha-platform
        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        MockMultipartFile cover = new MockMultipartFile(
                "file",
                "cover.png",
                MediaType.IMAGE_PNG_VALUE,
                pngHeader
        );
        when(mediaStorageService.uploadImage(any(), eq("cover.png"), eq(MediaType.IMAGE_PNG_VALUE)))
                .thenReturn(new MediaStorageService.StoredMedia(
                        "https://res.cloudinary.com/demo/image/upload/portfolio/images/cover.png",
                        "portfolio/images/cover"
                ));

        mockMvc.perform(multipart("/api/admin/projects/" + alphaId + "/image").file(cover))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl")
                        .value("https://res.cloudinary.com/demo/image/upload/portfolio/images/cover.png"));

        // Delete alpha-platform -> 204 and no longer in public catalog
        mockMvc.perform(delete("/api/admin/projects/" + alphaId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/public/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].slug").value("ai-assistant"));
    }

    private static String projectPayload(
            String slug,
            String titleFr,
            String titleEn,
            String category,
            String status,
            boolean featured,
            boolean published,
            int displayOrder,
            List<Long> skillIds
    ) {
        String ids = skillIds.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
        return """
                {
                  "slug": "%s",
                  "titleFr": "%s",
                  "titleEn": "%s",
                  "summaryFr": "Résumé du projet en français.",
                  "summaryEn": "Project summary in English.",
                  "descriptionFr": "Description détaillée en français.",
                  "descriptionEn": "Detailed description in English.",
                  "category": "%s",
                  "status": "%s",
                  "roleFr": "Analyste & Développeur Full-Stack",
                  "roleEn": "Software Analyst & Full-Stack Developer",
                  "techStack": "Java, Spring Boot, PostgreSQL",
                  "githubUrl": "https://github.com/example/%s",
                  "liveUrl": "https://example.com/%s",
                  "imageUrl": "",
                  "architectureDiagram": "flowchart LR\\n  UI --> API --> DB",
                  "featured": %s,
                  "published": %s,
                  "displayOrder": %d,
                  "skillIds": [%s]
                }
                """.formatted(
                slug, titleFr, titleEn, category, status, slug, slug, featured, published, displayOrder, ids
        );
    }
}
