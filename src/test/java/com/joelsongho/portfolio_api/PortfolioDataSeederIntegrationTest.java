package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.education.entity.Education;
import com.joelsongho.portfolio_api.education.repository.EducationRepository;
import com.joelsongho.portfolio_api.experience.entity.Experience;
import com.joelsongho.portfolio_api.experience.repository.ExperienceRepository;
import com.joelsongho.portfolio_api.profile.entity.Profile;
import com.joelsongho.portfolio_api.profile.entity.SocialLink;
import com.joelsongho.portfolio_api.profile.repository.ProfileRepository;
import com.joelsongho.portfolio_api.profile.repository.SocialLinkRepository;
import com.joelsongho.portfolio_api.project.entity.Project;
import com.joelsongho.portfolio_api.project.enums.ProjectStatus;
import com.joelsongho.portfolio_api.project.repository.ProjectRepository;
import com.joelsongho.portfolio_api.seed.PortfolioDataSeeder;
import com.joelsongho.portfolio_api.skill.enums.SkillCategory;
import com.joelsongho.portfolio_api.skill.repository.SkillRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@TestPropertySource(properties = "app.seed.enabled=false")
class PortfolioDataSeederIntegrationTest {

    @Autowired
    private PortfolioDataSeeder portfolioDataSeeder;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private SocialLinkRepository socialLinkRepository;

    @Autowired
    private ExperienceRepository experienceRepository;

    @Autowired
    private EducationRepository educationRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSeedAllValidatedPortfolioDataIdempotentlyWithoutDuplicates() {
        portfolioDataSeeder.seed();
        entityManager.flush();
        entityManager.clear();

        long profileCount = profileRepository.count();
        long socialCount = socialLinkRepository.count();
        long experienceCount = experienceRepository.count();
        long educationCount = educationRepository.count();
        long skillCount = skillRepository.count();
        long projectCount = projectRepository.count();

        // Simulate application restart: re-running the seeder must not duplicate any record
        portfolioDataSeeder.seed();
        entityManager.flush();
        entityManager.clear();

        assertThat(profileRepository.count()).isEqualTo(1L).isEqualTo(profileCount);
        assertThat(socialLinkRepository.count()).isEqualTo(3L).isEqualTo(socialCount);
        assertThat(experienceRepository.count()).isEqualTo(4L).isEqualTo(experienceCount);
        assertThat(educationRepository.count()).isEqualTo(4L).isEqualTo(educationCount);
        assertThat(skillRepository.count()).isEqualTo(skillCount).isGreaterThanOrEqualTo(30L);
        assertThat(projectRepository.count()).isEqualTo(9L).isEqualTo(projectCount);

        Profile profile = profileRepository.findFirstByOrderByIdAsc().orElseThrow();
        assertThat(profile.getFullName()).isEqualTo("Armel Joël Songho");
        assertThat(profile.getEmailPublic()).isEqualTo("songhojoel3@gmail.com");
        assertThat(profile.getTitleFr()).isNotBlank();
        assertThat(profile.getTitleEn()).isNotBlank();
        assertThat(profile.getBioFr()).isNotBlank();
        assertThat(profile.getBioEn()).isNotBlank();

        List<SocialLink> socialLinks = socialLinkRepository.findByVisibleTrueOrderByDisplayOrderAsc();
        assertThat(socialLinks)
                .extracting(SocialLink::getUrl)
                .contains("https://github.com/JoelSongho", "https://www.linkedin.com/in/armel-joel-songho");

        List<Experience> experiences = experienceRepository.findByVisibleTrueOrderByDisplayOrderAscStartDateDesc();
        assertThat(experiences)
                .extracting(Experience::getOrganization)
                .anyMatch(org -> org.contains("Uni2Grow"))
                .anyMatch(org -> org.contains("KUEKA"))
                .anyMatch(org -> org.contains("Open Hospital"));

        List<Education> educations = educationRepository.findByVisibleTrueOrderByDisplayOrderAscStartDateDesc();
        assertThat(educations)
                .extracting(Education::getDegreeFr)
                .anyMatch(deg -> deg.contains("Master 1") && deg.contains("Intelligence Artificielle"))
                .anyMatch(deg -> deg.contains("Licence en Informatique"))
                .anyMatch(deg -> deg.contains("IBM"))
                .anyMatch(deg -> deg.contains("Power BI"));

        for (SkillCategory category : SkillCategory.values()) {
            assertThat(skillRepository.findByVisibleTrueAndCategoryOrderByDisplayOrderAsc(category))
                    .isNotEmpty();
        }

        List<Project> projects = projectRepository.findByPublishedTrueOrderByDisplayOrderAscCreatedAtDesc();
        assertThat(projects)
                .extracting(Project::getSlug)
                .containsExactlyInAnyOrder(
                        "u2gesco",
                        "open-hospital-web",
                        "uni2grow-family",
                        "open-hospital-desktop",
                        "dschang-connect",
                        "churn-prediction",
                        "ekotrust",
                        "dschang-signal",
                        "paystock"
                );

        Project u2gesco = projectRepository.findBySlugIgnoreCase("u2gesco").orElseThrow();
        assertThat(u2gesco.isFeatured()).isTrue();
        assertThat(u2gesco.getStatus()).isEqualTo(ProjectStatus.IN_PRODUCTION);
        assertThat(u2gesco.getDescriptionFr()).contains("répartition des tâches").contains("suivi");
        assertThat(u2gesco.getSkills()).isNotEmpty();

        Project dschangConnect = projectRepository.findBySlugIgnoreCase("dschang-connect").orElseThrow();
        assertThat(dschangConnect.getStatus()).isEqualTo(ProjectStatus.IN_ANALYSIS);
    }
}
