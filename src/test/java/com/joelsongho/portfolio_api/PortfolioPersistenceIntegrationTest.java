package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.analytics.entity.AnalyticsEvent;
import com.joelsongho.portfolio_api.analytics.enums.AnalyticsEventType;
import com.joelsongho.portfolio_api.analytics.repository.AnalyticsEventRepository;
import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.enums.Role;
import com.joelsongho.portfolio_api.auth.repository.UserAdminRepository;
import com.joelsongho.portfolio_api.contact.entity.ContactMessage;
import com.joelsongho.portfolio_api.contact.repository.ContactMessageRepository;
import com.joelsongho.portfolio_api.education.entity.Education;
import com.joelsongho.portfolio_api.education.repository.EducationRepository;
import com.joelsongho.portfolio_api.experience.entity.Experience;
import com.joelsongho.portfolio_api.experience.enums.ExperienceType;
import com.joelsongho.portfolio_api.experience.repository.ExperienceRepository;
import com.joelsongho.portfolio_api.profile.entity.Profile;
import com.joelsongho.portfolio_api.profile.entity.SocialLink;
import com.joelsongho.portfolio_api.profile.repository.ProfileRepository;
import com.joelsongho.portfolio_api.profile.repository.SocialLinkRepository;
import com.joelsongho.portfolio_api.project.entity.Project;
import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import com.joelsongho.portfolio_api.project.enums.ProjectStatus;
import com.joelsongho.portfolio_api.project.repository.ProjectRepository;
import com.joelsongho.portfolio_api.skill.entity.Skill;
import com.joelsongho.portfolio_api.skill.enums.SkillCategory;
import com.joelsongho.portfolio_api.skill.repository.SkillRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@TestPropertySource(properties = "app.seed.enabled=false")
class PortfolioPersistenceIntegrationTest {

    @Autowired
    private UserAdminRepository userAdminRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ExperienceRepository experienceRepository;

    @Autowired
    private EducationRepository educationRepository;

    @Autowired
    private SocialLinkRepository socialLinkRepository;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Autowired
    private AnalyticsEventRepository analyticsEventRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldPersistProjectAndSkillsManyToManyAndFetchFullSkillsOnSearch() {
        Skill springBoot = skillRepository.save(Skill.builder()
                .name("Spring Boot")
                .category(SkillCategory.BACKEND)
                .displayOrder(1)
                .visible(true)
                .build());

        Skill postgres = skillRepository.save(Skill.builder()
                .name("PostgreSQL")
                .category(SkillCategory.DATABASE)
                .displayOrder(2)
                .visible(true)
                .build());

        Project project = Project.builder()
                .slug("  U2gesco  ")
                .titleFr("U2gesco")
                .titleEn("U2gesco")
                .summaryFr("Plateforme de gestion scolaire")
                .summaryEn("School management platform")
                .category(ProjectCategory.PROFESSIONAL)
                .status(ProjectStatus.IN_PRODUCTION)
                .techStack("Java, Spring Boot, Notch Pay, Campay")
                .featured(true)
                .published(true)
                .displayOrder(1)
                .build();

        project.addSkill(springBoot);
        project.addSkill(postgres);

        Project savedProject = projectRepository.save(project);
        entityManager.flush();
        entityManager.clear();

        Project reloaded = projectRepository.findBySlugIgnoreCaseAndPublishedTrue("U2GESCO").orElseThrow();
        assertThat(reloaded.getSlug()).isEqualTo("u2gesco");
        assertThat(reloaded.getSkills()).hasSize(2);
        assertThat(reloaded.getSkills())
                .extracting(Skill::getName)
                .containsExactlyInAnyOrder("Spring Boot", "PostgreSQL");

        // Verify technology search fetches ALL skills of matching project without truncation
        List<Project> bySkillName = projectRepository.searchPublishedByTechnology("spring");
        assertThat(bySkillName).hasSize(1);
        assertThat(bySkillName.get(0).getSkills())
                .extracting(Skill::getName)
                .containsExactlyInAnyOrder("Spring Boot", "PostgreSQL");

        List<Project> byCategoryAndTech = projectRepository.searchPublishedByCategoryAndTechnology(
                ProjectCategory.PROFESSIONAL,
                "campay"
        );
        assertThat(byCategoryAndTech).extracting(Project::getSlug).containsExactly("u2gesco");

        List<Project> bySkillId = projectRepository.findByPublishedTrueAndSkillsIdOrderByDisplayOrderAsc(springBoot.getId());
        assertThat(bySkillId).extracting(Project::getId).containsExactly(savedProject.getId());
        assertThat(bySkillId.get(0).getSkills()).hasSize(2);

        // Verify ManyToMany skill removal
        reloaded.removeSkill(postgres);
        projectRepository.save(reloaded);
        entityManager.flush();
        entityManager.clear();

        Project afterRemoval = projectRepository.findBySlugIgnoreCase("u2gesco").orElseThrow();
        assertThat(afterRemoval.getSkills())
                .extracting(Skill::getName)
                .containsExactly("Spring Boot");
    }

    @Test
    void shouldPersistCoreEntitiesNormalizeAdminEmailAndTrackProjectAnalytics() {
        UserAdmin admin = userAdminRepository.save(UserAdmin.builder()
                .email("  SonghoJoel3@Gmail.com ")
                .passwordHash("$2a$10$hashedpasswordplaceholder")
                .role(Role.ADMIN)
                .build());
        entityManager.flush();

        assertThat(admin.getEmail()).isEqualTo("songhojoel3@gmail.com");
        assertThat(admin.toString()).doesNotContain("hashedpasswordplaceholder");
        assertThat(userAdminRepository.findByEmailIgnoreCase("SONGHOJOEL3@GMAIL.COM")).isPresent();

        Profile profile = profileRepository.save(Profile.builder()
                .fullName("Armel Joël Songho")
                .titleFr("Développeur Full-Stack & Analyste")
                .titleEn("Full-Stack Developer & Analyst")
                .location("Dschang, Cameroun")
                .emailPublic("songhojoel3@gmail.com")
                .build());
        assertThat(profileRepository.findFirstByOrderByIdAsc()).isPresent();
        assertThat(profile.getUpdatedAt()).isNotNull();

        Experience experience = experienceRepository.save(Experience.builder()
                .organization("Uni2Grow Cameroun")
                .roleFr("Analyste Développeur")
                .roleEn("Software Analyst & Developer")
                .startDate(LocalDate.of(2025, 1, 1))
                .current(true)
                .type(ExperienceType.CONTRACT)
                .visible(true)
                .displayOrder(1)
                .build());
        assertThat(experienceRepository.findByVisibleTrueOrderByDisplayOrderAscStartDateDesc())
                .extracting(Experience::getId)
                .contains(experience.getId());

        Education education = educationRepository.save(Education.builder()
                .institution("Université de Dschang")
                .degreeFr("Master 1 Informatique (Parcours IA)")
                .degreeEn("Master 1 Computer Science (AI Track)")
                .startDate(LocalDate.of(2025, 10, 1))
                .visible(true)
                .displayOrder(1)
                .build());
        assertThat(educationRepository.findByVisibleTrueOrderByDisplayOrderAscStartDateDesc())
                .extracting(Education::getId)
                .contains(education.getId());

        SocialLink github = socialLinkRepository.save(SocialLink.builder()
                .platform("GitHub")
                .url("https://github.com/joelsongho")
                .icon("github")
                .visible(true)
                .displayOrder(1)
                .build());
        assertThat(socialLinkRepository.findByVisibleTrueOrderByDisplayOrderAsc())
                .extracting(SocialLink::getId)
                .contains(github.getId());

        ContactMessage message = contactMessageRepository.save(ContactMessage.builder()
                .senderName("Recruteur")
                .senderEmail("recruiter@example.com")
                .subject("Opportunité")
                .message("Bonjour Armel, votre profil nous intéresse.")
                .build());
        assertThat(contactMessageRepository.countByReadFalseAndArchivedFalse()).isEqualTo(1L);

        message.setRead(true);
        message.setArchived(true);
        contactMessageRepository.save(message);
        entityManager.flush();
        assertThat(contactMessageRepository.countByReadFalseAndArchivedFalse()).isZero();
        assertThat(contactMessageRepository.findByArchivedTrueOrderByCreatedAtDesc()).hasSize(1);

        Project project = projectRepository.save(Project.builder()
                .slug("open-hospital-web")
                .titleFr("Open Hospital Web")
                .titleEn("Open Hospital Web")
                .summaryFr("Version web d'Open Hospital")
                .summaryEn("Web version of Open Hospital")
                .category(ProjectCategory.OPEN_SOURCE_HEALTH)
                .status(ProjectStatus.OPEN_SOURCE)
                .published(true)
                .build());

        analyticsEventRepository.save(AnalyticsEvent.builder()
                .eventType(AnalyticsEventType.PROJECT_VIEW)
                .pagePath("/projects/open-hospital-web")
                .project(project)
                .build());
        analyticsEventRepository.save(AnalyticsEvent.builder()
                .eventType(AnalyticsEventType.CV_DOWNLOAD_FR)
                .pagePath("/cv/fr")
                .build());

        assertThat(analyticsEventRepository.countByEventTypeAndProjectId(
                AnalyticsEventType.PROJECT_VIEW, project.getId())).isEqualTo(1L);
        assertThat(analyticsEventRepository.countByEventType(AnalyticsEventType.CV_DOWNLOAD_FR)).isEqualTo(1L);
    }
}
