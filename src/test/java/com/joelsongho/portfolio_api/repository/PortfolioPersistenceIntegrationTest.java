package com.joelsongho.portfolio_api.repository;

import com.joelsongho.portfolio_api.entity.AnalyticsEvent;
import com.joelsongho.portfolio_api.entity.ContactMessage;
import com.joelsongho.portfolio_api.entity.Education;
import com.joelsongho.portfolio_api.entity.Experience;
import com.joelsongho.portfolio_api.entity.Profile;
import com.joelsongho.portfolio_api.entity.Project;
import com.joelsongho.portfolio_api.entity.Skill;
import com.joelsongho.portfolio_api.entity.SocialLink;
import com.joelsongho.portfolio_api.entity.UserAdmin;
import com.joelsongho.portfolio_api.enums.AnalyticsEventType;
import com.joelsongho.portfolio_api.enums.ExperienceType;
import com.joelsongho.portfolio_api.enums.ProjectCategory;
import com.joelsongho.portfolio_api.enums.ProjectStatus;
import com.joelsongho.portfolio_api.enums.Role;
import com.joelsongho.portfolio_api.enums.SkillCategory;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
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
    void shouldPersistProjectAndSkillsManyToManyAndQueryByTechnology() {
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
                .slug("u2gesco")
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

        Project reloaded = projectRepository.findBySlugAndPublishedTrue("u2gesco").orElseThrow();
        assertThat(reloaded.getSkills()).hasSize(2);
        assertThat(reloaded.getSkills())
                .extracting(Skill::getName)
                .containsExactlyInAnyOrder("Spring Boot", "PostgreSQL");

        List<Project> bySkillName = projectRepository.searchPublishedByTechnology("spring");
        assertThat(bySkillName).extracting(Project::getSlug).containsExactly("u2gesco");

        List<Project> bySkillId = projectRepository.findByPublishedTrueAndSkillsIdOrderByDisplayOrderAsc(springBoot.getId());
        assertThat(bySkillId).extracting(Project::getId).containsExactly(savedProject.getId());
    }

    @Test
    void shouldPersistCoreEntitiesAndAnalyticsEvents() {
        UserAdmin admin = userAdminRepository.save(UserAdmin.builder()
                .email("songhojoel3@gmail.com")
                .passwordHash("$2a$10$hashedpasswordplaceholder")
                .role(Role.ADMIN)
                .build());
        assertThat(userAdminRepository.findByEmail(admin.getEmail())).isPresent();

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

        contactMessageRepository.save(ContactMessage.builder()
                .senderName("Recruteur")
                .senderEmail("recruiter@example.com")
                .subject("Opportunité")
                .message("Bonjour Armel, votre profil nous intéresse.")
                .build());
        assertThat(contactMessageRepository.countByReadFalseAndArchivedFalse()).isEqualTo(1L);

        analyticsEventRepository.save(AnalyticsEvent.builder()
                .eventType(AnalyticsEventType.CV_DOWNLOAD_FR)
                .pagePath("/cv/fr")
                .build());
        assertThat(analyticsEventRepository.countByEventType(AnalyticsEventType.CV_DOWNLOAD_FR)).isEqualTo(1L);
    }
}
