package com.joelsongho.portfolio_api.seed;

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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PortfolioDataSeeder {

    private final ProfileRepository profileRepository;
    private final SocialLinkRepository socialLinkRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;
    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;

    @Transactional
    public void seed() {
        seedProfile();
        seedSocialLinks();
        seedExperiences();
        seedEducations();
        Map<String, Skill> skillsByKey = seedSkills();
        seedProjects(skillsByKey);
        log.info("Portfolio data seeding check completed.");
    }

    private void seedProfile() {
        if (profileRepository.count() > 0) {
            return;
        }

        profileRepository.save(Profile.builder()
                .fullName("Armel Joël Songho")
                .titleFr("Développeur Full-Stack & Analyste · Java / Spring Boot & React / TypeScript")
                .titleEn("Full-Stack Developer & Analyst · Java / Spring Boot & React / TypeScript")
                .bioFr("Analyste Développeur chez Uni2Grow Cameroun et étudiant en Master 1 Informatique (parcours Intelligence Artificielle), en évolution vers le rôle d'AI Software Engineer. Je conçois et déploie des applications métier robustes combinant architectures Java / Spring Boot, interfaces React / TypeScript, intégrations de paiement mobile (Notch Pay, Campay), IA appliquée, reporting JasperReports, systèmes hospitaliers Open Hospital et qualité logicielle (tests manuels et E2E automatisés).")
                .bioEn("Software Analyst & Developer at Uni2Grow Cameroon and Master 1 Computer Science student (Artificial Intelligence track), evolving toward an AI Software Engineer role. I design and ship reliable business applications combining Java / Spring Boot architectures, React / TypeScript interfaces, mobile payment integrations (Notch Pay, Campay), applied AI, JasperReports pipelines, Open Hospital healthcare software, and software quality (manual and automated E2E testing).")
                .location("Dschang, Cameroun")
                .availabilityStatus("OPEN_TO_OPPORTUNITIES")
                .emailPublic("songhojoel3@gmail.com")
                .build());
    }

    private void seedSocialLinks() {
        List<SocialLink> links = List.of(
                SocialLink.builder()
                        .platform("GitHub")
                        .url("https://github.com/JoelSongho")
                        .icon("github")
                        .visible(true)
                        .displayOrder(1)
                        .build(),
                SocialLink.builder()
                        .platform("LinkedIn")
                        .url("https://www.linkedin.com/in/armel-joel-songho")
                        .icon("linkedin")
                        .visible(true)
                        .displayOrder(2)
                        .build(),
                SocialLink.builder()
                        .platform("Email")
                        .url("mailto:songhojoel3@gmail.com")
                        .icon("mail")
                        .visible(true)
                        .displayOrder(3)
                        .build()
        );

        for (SocialLink link : links) {
            if (!socialLinkRepository.existsByPlatformIgnoreCase(link.getPlatform())) {
                socialLinkRepository.save(link);
            }
        }
    }

    private void seedExperiences() {
        List<Experience> experiences = List.of(
                Experience.builder()
                        .organization("Uni2Grow Cameroun")
                        .roleFr("Analyste Développeur Full-Stack (CDD)")
                        .roleEn("Full-Stack Software Analyst & Developer (Contract)")
                        .startDate(LocalDate.of(2025, 10, 1))
                        .endDate(null)
                        .current(true)
                        .type(ExperienceType.CONTRACT)
                        .descriptionFr("Conception et développement sur la plateforme de gestion scolaire U2gesco (paiement mobile Orange/MTN via Notch Pay et Campay validé par transaction réelle, chatbot IA multi-profils Groq, modules étudiant/enseignant/admin, pilotage Jira, délégation de la répartition des tâches et suivi d'avancement). Développement du microservice de reporting d'Uni2Grow Family (Spring Boot, JasperReports, JSON, Docker) et mise en place de bonnes pratiques de qualité logicielle.")
                        .descriptionEn("Design and development on the U2gesco school management platform (Orange/MTN mobile payments via Notch Pay and Campay verified with real transactions, multi-role Groq AI chatbot, student/teacher/admin modules, Jira coordination, task allocation delegation and progress tracking). Built the Uni2Grow Family reporting microservice (Spring Boot, JasperReports, JSON, Docker) and enforced software quality practices.")
                        .visible(true)
                        .displayOrder(1)
                        .build(),
                Experience.builder()
                        .organization("Centre Médicalisé KUEKA — Foumban (Mission Uni2Grow)")
                        .roleFr("Mission Terrain — Déploiement Open Hospital v1.15")
                        .roleEn("Field Mission — Open Hospital v1.15 Deployment")
                        .startDate(LocalDate.of(2026, 7, 21))
                        .endDate(LocalDate.of(2026, 7, 22))
                        .current(false)
                        .type(ExperienceType.FIELD_MISSION)
                        .descriptionFr("Déploiement sur site d'Open Hospital v1.15 au Centre Médicalisé KUEKA à Foumban (21–22 juillet 2026) : exécution et vérification de la migration SQL, paramétrage des permissions et modules métier, validation fonctionnelle avec les équipes sur place et rédaction du rapport officiel de mission.")
                        .descriptionEn("On-site deployment of Open Hospital v1.15 at Centre Médicalisé KUEKA in Foumban (July 21–22, 2026): SQL database migration and verification, role permissions and clinical workflow configuration, on-site functional validation with staff, and authoring of the official mission report.")
                        .visible(true)
                        .displayOrder(2)
                        .build(),
                Experience.builder()
                        .organization("Open Hospital (Web & Desktop)")
                        .roleFr("Développeur & Contributeur Open Source")
                        .roleEn("Open Source Developer & Contributor")
                        .startDate(LocalDate.of(2026, 1, 1))
                        .endDate(null)
                        .current(true)
                        .type(ExperienceType.CONTRACT)
                        .descriptionFr("Contributions sur Open Hospital Desktop (module de suivi de patients avec filtres avancés et permissions SQL, corrections JPA, rapports JasperReports) et sur Open Hospital Web (API passerelle, modules pharmacie et comptabilité, portage du reporting JasperReports et tests E2E automatisés avec Cypress / TypeScript).")
                        .descriptionEn("Contributions to Open Hospital Desktop (patient follow-up module with advanced filters and SQL permissions, JPA fixes, JasperReports templates) and Open Hospital Web (gateway API, pharmacy and accounting modules, JasperReports migration, and automated E2E testing with Cypress / TypeScript).")
                        .visible(true)
                        .displayOrder(3)
                        .build(),
                Experience.builder()
                        .organization("Uni2Grow Cameroun")
                        .roleFr("Stagiaire Développeur Full-Stack (Pré-embauche)")
                        .roleEn("Full-Stack Developer Intern (Pre-Hiring)")
                        .startDate(LocalDate.of(2025, 4, 1))
                        .endDate(LocalDate.of(2025, 9, 30))
                        .current(false)
                        .type(ExperienceType.INTERNSHIP)
                        .descriptionFr("Stage pré-embauche consacré à l'analyse fonctionnelle, au développement back-end Java / Spring Boot et front-end React / TypeScript, à la modélisation PostgreSQL et aux tests manuels et automatisés, ayant débouché sur un contrat CDD d'Analyste Développeur.")
                        .descriptionEn("Pre-hiring internship focused on functional analysis, Java / Spring Boot back-end and React / TypeScript front-end development, PostgreSQL data modeling, and manual/automated testing, leading to a full-time contract as Software Analyst & Developer.")
                        .visible(true)
                        .displayOrder(4)
                        .build()
        );

        for (Experience experience : experiences) {
            boolean exists = experienceRepository.existsByOrganizationIgnoreCaseAndRoleFrIgnoreCaseAndStartDate(
                    experience.getOrganization(),
                    experience.getRoleFr(),
                    experience.getStartDate()
            );
            if (!exists) {
                experienceRepository.save(experience);
            }
        }
    }

    private void seedEducations() {
        List<Education> educations = List.of(
                Education.builder()
                        .institution("Université de Dschang")
                        .degreeFr("Master 1 Informatique — Parcours Intelligence Artificielle")
                        .degreeEn("Master 1 in Computer Science — Artificial Intelligence Track")
                        .startDate(LocalDate.of(2025, 10, 1))
                        .endDate(null)
                        .detailsFr("Spécialisation en Intelligence Artificielle, apprentissage automatique (Machine Learning), ingénierie des données et conception de systèmes logiciels intelligents.")
                        .detailsEn("Specialization in Artificial Intelligence, Machine Learning, data engineering, and intelligent software systems design.")
                        .visible(true)
                        .displayOrder(1)
                        .build(),
                Education.builder()
                        .institution("Université de Dschang")
                        .degreeFr("Licence en Informatique")
                        .degreeEn("Bachelor's Degree in Computer Science")
                        .startDate(LocalDate.of(2022, 10, 1))
                        .endDate(LocalDate.of(2025, 7, 31))
                        .detailsFr("Formation fondamentale en génie logiciel, algorithmique, bases de données relationnelles, réseaux, architectures web et programmation orientée objet.")
                        .detailsEn("Core curriculum in software engineering, algorithms, relational databases, networking, web architectures, and object-oriented programming.")
                        .visible(true)
                        .displayOrder(2)
                        .build(),
                Education.builder()
                        .institution("IBM")
                        .degreeFr("Certification IBM — Data Science & Intelligence Artificielle")
                        .degreeEn("IBM Certification — Data Science & Artificial Intelligence")
                        .startDate(LocalDate.of(2025, 1, 1))
                        .endDate(LocalDate.of(2025, 6, 30))
                        .detailsFr("Analyse exploratoire de données avec Python et Pandas, modélisation prédictive avec Scikit-learn, évaluation de modèles et mise en pratique sur des jeux de données réels.")
                        .detailsEn("Exploratory data analysis with Python and Pandas, predictive modeling with Scikit-learn, model evaluation, and applied real-world datasets.")
                        .visible(true)
                        .displayOrder(3)
                        .build(),
                Education.builder()
                        .institution("Microsoft / Business Intelligence")
                        .degreeFr("Certification Power BI & Analyse de Données")
                        .degreeEn("Power BI & Data Analytics Certification")
                        .startDate(LocalDate.of(2025, 3, 1))
                        .endDate(LocalDate.of(2025, 8, 31))
                        .detailsFr("Modélisation décisionnelle, création de tableaux de bord interactifs, requêtes analytiques et restitution d'indicateurs métier.")
                        .detailsEn("Analytical data modeling, interactive dashboard creation, BI querying, and business KPI reporting.")
                        .visible(true)
                        .displayOrder(4)
                        .build()
        );

        for (Education education : educations) {
            boolean exists = educationRepository.existsByInstitutionIgnoreCaseAndDegreeFrIgnoreCaseAndStartDate(
                    education.getInstitution(),
                    education.getDegreeFr(),
                    education.getStartDate()
            );
            if (!exists) {
                educationRepository.save(education);
            }
        }
    }

    private Map<String, Skill> seedSkills() {
        List<SkillSeed> seeds = List.of(
                // BACKEND
                new SkillSeed("Java", SkillCategory.BACKEND, 1),
                new SkillSeed("Spring Boot", SkillCategory.BACKEND, 2),
                new SkillSeed("Spring Security (JWT)", SkillCategory.BACKEND, 3),
                new SkillSeed("Spring Data JPA / Hibernate", SkillCategory.BACKEND, 4),
                new SkillSeed("REST API", SkillCategory.BACKEND, 5),
                new SkillSeed("Microservices", SkillCategory.BACKEND, 6),
                new SkillSeed("JasperReports", SkillCategory.BACKEND, 7),
                new SkillSeed("Python", SkillCategory.BACKEND, 8),

                // FRONTEND
                new SkillSeed("React", SkillCategory.FRONTEND, 1),
                new SkillSeed("TypeScript", SkillCategory.FRONTEND, 2),
                new SkillSeed("JavaScript", SkillCategory.FRONTEND, 3),
                new SkillSeed("Tailwind CSS", SkillCategory.FRONTEND, 4),
                new SkillSeed("Vite", SkillCategory.FRONTEND, 5),
                new SkillSeed("i18next", SkillCategory.FRONTEND, 6),

                // DATABASE
                new SkillSeed("PostgreSQL", SkillCategory.DATABASE, 1),
                new SkillSeed("MySQL", SkillCategory.DATABASE, 2),
                new SkillSeed("Flyway", SkillCategory.DATABASE, 3),
                new SkillSeed("SQL", SkillCategory.DATABASE, 4),

                // INTEGRATIONS_AI
                new SkillSeed("Notch Pay", SkillCategory.INTEGRATIONS_AI, 1),
                new SkillSeed("Campay", SkillCategory.INTEGRATIONS_AI, 2),
                new SkillSeed("Groq API", SkillCategory.INTEGRATIONS_AI, 3),
                new SkillSeed("Scikit-learn", SkillCategory.INTEGRATIONS_AI, 4),
                new SkillSeed("XGBoost", SkillCategory.INTEGRATIONS_AI, 5),
                new SkillSeed("LightGBM", SkillCategory.INTEGRATIONS_AI, 6),
                new SkillSeed("Pandas", SkillCategory.INTEGRATIONS_AI, 7),
                new SkillSeed("Power BI", SkillCategory.INTEGRATIONS_AI, 8),

                // TESTING_QUALITY
                new SkillSeed("Cypress", SkillCategory.TESTING_QUALITY, 1),
                new SkillSeed("JUnit 5", SkillCategory.TESTING_QUALITY, 2),
                new SkillSeed("Tests E2E", SkillCategory.TESTING_QUALITY, 3),
                new SkillSeed("Tests Manuels & Recette", SkillCategory.TESTING_QUALITY, 4),

                // TOOLS
                new SkillSeed("Git / GitHub", SkillCategory.TOOLS, 1),
                new SkillSeed("Docker", SkillCategory.TOOLS, 2),
                new SkillSeed("Jira", SkillCategory.TOOLS, 3),
                new SkillSeed("Gradle / Maven", SkillCategory.TOOLS, 4),
                new SkillSeed("Spring Cloud Eureka", SkillCategory.TOOLS, 5),
                new SkillSeed("API Gateway", SkillCategory.TOOLS, 6)
        );

        Map<String, Skill> resolved = new LinkedHashMap<>();
        for (SkillSeed seed : seeds) {
            Skill skill = skillRepository.findByNameIgnoreCaseAndCategory(seed.name(), seed.category())
                    .orElseGet(() -> skillRepository.save(Skill.builder()
                            .name(seed.name())
                            .category(seed.category())
                            .displayOrder(seed.displayOrder())
                            .visible(true)
                            .build()));
            resolved.put(normalizeKey(seed.name()), skill);
        }
        return resolved;
    }

    private void seedProjects(Map<String, Skill> skillsByKey) {
        List<ProjectSeed> projects = List.of(
                new ProjectSeed(
                        "u2gesco",
                        "U2gesco",
                        "U2gesco",
                        "Plateforme de gestion scolaire en production (Uni2Grow) avec paiement mobile Orange/MTN, chatbot IA multi-profils et pilotage d'équipe.",
                        "Production school management platform (Uni2Grow) with Orange/MTN mobile payments, multi-profile AI chatbot, and team task coordination.",
                        "Plateforme complète de gestion scolaire développée chez Uni2Grow Cameroun. Intégration des paiements mobiles Orange Money et MTN Mobile Money via Notch Pay et Campay (validés par transaction réelle), mise en place d'un chatbot IA multi-profils propulsé par Groq, développement des modules étudiant, enseignant et administration, pilotage Jira avec délégation de la répartition des tâches et suivi rigoureux d'avancement. Description fonctionnelle et architecturale respectant la confidentialité employeur.",
                        "Comprehensive school management platform built at Uni2Grow Cameroon. Integrated Orange Money and MTN Mobile Money payments via Notch Pay and Campay (validated through real transactions), implemented a multi-profile AI chatbot powered by Groq, built student, teacher, and admin modules, and led Jira tracking with delegated task allocation and progress monitoring. Functional and architectural overview preserving employer confidentiality.",
                        ProjectCategory.PROFESSIONAL,
                        ProjectStatus.IN_PRODUCTION,
                        "Analyste Développeur Full-Stack & Répartition des tâches",
                        "Full-Stack Analyst Developer & Task Allocation Lead",
                        "Java, Spring Boot, React, TypeScript, PostgreSQL, Notch Pay, Campay, Groq API, JasperReports, Jira",
                        null,
                        null,
                        true,
                        true,
                        1,
                        List.of("Java", "Spring Boot", "React", "TypeScript", "PostgreSQL", "Notch Pay", "Campay", "Groq API", "JasperReports", "Jira")
                ),
                new ProjectSeed(
                        "open-hospital-web",
                        "Open Hospital Web",
                        "Open Hospital Web",
                        "Version web open source d'Open Hospital avec API passerelle, modules pharmacie/comptabilité, reporting JasperReports et tests E2E Cypress.",
                        "Open-source web version of Open Hospital with gateway API, pharmacy/accounting modules, JasperReports reporting, and Cypress E2E tests.",
                        "Contribution active à la modernisation web d'Open Hospital autour de son API passerelle. Travail sur les modules pharmacie et comptabilité, portage du reporting JasperReports vers l'architecture web et écriture de tests E2E automatisés avec Cypress et TypeScript afin de sécuriser les parcours critiques.",
                        "Active contribution to the web modernization of Open Hospital around its gateway API. Worked on pharmacy and accounting modules, ported JasperReports templates to the web architecture, and authored automated E2E test suites in Cypress and TypeScript to safeguard critical workflows.",
                        ProjectCategory.OPEN_SOURCE_HEALTH,
                        ProjectStatus.OPEN_SOURCE,
                        "Développeur Full-Stack & QA E2E (Open Source)",
                        "Full-Stack & E2E QA Developer (Open Source)",
                        "Java, Spring Boot, React, TypeScript, REST API, JasperReports, Cypress, Tests E2E",
                        "https://github.com/JoelSongho",
                        null,
                        true,
                        true,
                        2,
                        List.of("Java", "Spring Boot", "React", "TypeScript", "REST API", "JasperReports", "Cypress", "Tests E2E")
                ),
                new ProjectSeed(
                        "uni2grow-family",
                        "Uni2Grow Family (anc. Uni2Grow Hub)",
                        "Uni2Grow Family (formerly Uni2Grow Hub)",
                        "Plateforme communautaire et alumni mise en ligne en octobre 2026, dotée d'un microservice de reporting JasperReports conteneurisé.",
                        "Community and alumni platform launched in October 2026, featuring a containerized JasperReports reporting microservice.",
                        "Plateforme communautaire et alumni d'Uni2Grow (anciennement Uni2Grow Hub), mise en ligne en octobre 2026. Conception et développement du module de reporting sous forme de microservice Spring Boot consommant des données JSON avec JasperReports et Docker, structuré sur le modèle éprouvé d'u2gesco-report. Présentation fonctionnelle respectant la confidentialité employeur.",
                        "Uni2Grow community and alumni platform (formerly Uni2Grow Hub), launched live in October 2026. Designed and developed the reporting module as a Spring Boot microservice consuming JSON payloads with JasperReports and Docker, modeled after u2gesco-report. Functional presentation preserving employer confidentiality.",
                        ProjectCategory.PROFESSIONAL,
                        ProjectStatus.ONLINE,
                        "Développeur Back-End Reporting & Microservice",
                        "Back-End Reporting & Microservice Developer",
                        "Java, Spring Boot, Microservices, JasperReports, REST API, Docker",
                        null,
                        null,
                        true,
                        true,
                        3,
                        List.of("Java", "Spring Boot", "Microservices", "JasperReports", "REST API", "Docker")
                ),
                new ProjectSeed(
                        "open-hospital-desktop",
                        "Open Hospital Desktop & Mission Foumban",
                        "Open Hospital Desktop & Foumban Field Mission",
                        "Évolutions Desktop (suivi de patients, JPA, JasperReports) et déploiement terrain v1.15 au Centre Médicalisé KUEKA (21–22 juillet 2026).",
                        "Desktop enhancements (patient follow-up, JPA, JasperReports) and v1.15 on-site deployment at Centre Médicalisé KUEKA (July 21–22, 2026).",
                        "Développement et maintenance sur Open Hospital Desktop : conception du module de suivi de patients (filtres avancés et permissions SQL, décrit de manière neutre sans aucune exposition de données patients), corrections JPA/Hibernate et génération de rapports JasperReports. Déploiement terrain de la version v1.15 au Centre Médicalisé KUEKA à Foumban les 21 et 22 juillet 2026, incluant la migration SQL et la rédaction du rapport officiel de mission.",
                        "Development and maintenance on Open Hospital Desktop: implemented the patient follow-up module (advanced filters and SQL permissions, described neutrally without exposing any real patient data), JPA/Hibernate fixes, and JasperReports generation. Executed the v1.15 field deployment at Centre Médicalisé KUEKA in Foumban on July 21–22, 2026, including SQL migration and official mission reporting.",
                        ProjectCategory.OPEN_SOURCE_HEALTH,
                        ProjectStatus.COMPLETED,
                        "Développeur Java / SQL & Responsable Déploiement Terrain",
                        "Java / SQL Developer & Field Deployment Lead",
                        "Java, Spring Data JPA / Hibernate, MySQL, SQL, JasperReports, Tests Manuels & Recette",
                        "https://github.com/JoelSongho",
                        null,
                        false,
                        true,
                        4,
                        List.of("Java", "Spring Data JPA / Hibernate", "MySQL", "SQL", "JasperReports", "Tests Manuels & Recette")
                ),
                new ProjectSeed(
                        "dschang-connect",
                        "Dschang Connect",
                        "Dschang Connect",
                        "Plateforme urbaine et citoyenne en 5 blocs (Informer, Orienter, Agir, Gérer, Campus) en phase d'analyse fonctionnelle et d'architecture.",
                        "Civic and urban platform organized in 5 pillars (Inform, Guide, Act, Manage, Campus) currently in functional analysis and architecture phase.",
                        "Conception d'une plateforme urbaine et citoyenne dédiée à la ville de Dschang, structurée en 5 blocs complémentaires : Informer, Orienter, Agir, Gérer et Campus. Actuellement en phase d'analyse fonctionnelle approfondie, de recueil des besoins et de modélisation d'architecture technique.",
                        "Design of a civic and urban platform dedicated to the city of Dschang, structured around 5 complementary pillars: Inform, Guide, Act, Manage, and Campus. Currently in functional analysis, requirements gathering, and technical architecture modeling.",
                        ProjectCategory.CONCEPTS_ANALYSIS,
                        ProjectStatus.IN_ANALYSIS,
                        "Analyste Fonctionnel & Architecte Logiciel",
                        "Functional Analyst & Software Architect",
                        "Spring Boot, React, TypeScript, PostgreSQL, REST API",
                        null,
                        null,
                        false,
                        true,
                        5,
                        List.of("Spring Boot", "React", "TypeScript", "PostgreSQL", "REST API")
                ),
                new ProjectSeed(
                        "churn-prediction",
                        "Churn Prediction",
                        "Churn Prediction",
                        "Pipeline Machine Learning de prédiction de désabonnement (~243k train / ~104k test) avec Scikit-learn, XGBoost, LightGBM et ROC AUC.",
                        "Machine Learning churn prediction pipeline (~243k train / ~104k test) using Scikit-learn, XGBoost, LightGBM, and ROC AUC evaluation.",
                        "Projet Data Science / Machine Learning visant à prédire le désabonnement client sur un volume d'environ 243 000 abonnements en entraînement et 104 000 en test. Préparation des données et feature engineering avec Python et Pandas, comparaison de modèles Scikit-learn, XGBoost et LightGBM et optimisation évaluée par la métrique ROC AUC.",
                        "Data Science / Machine Learning project predicting customer churn across ~243k training and ~104k test subscription records. Built data preparation and feature engineering pipelines with Python and Pandas, benchmarked Scikit-learn, XGBoost, and LightGBM models, and optimized performance using ROC AUC.",
                        ProjectCategory.DATA_AI,
                        ProjectStatus.COMPLETED,
                        "Data Scientist & ML Engineer",
                        "Data Scientist & ML Engineer",
                        "Python, Pandas, Scikit-learn, XGBoost, LightGBM",
                        "https://github.com/JoelSongho",
                        null,
                        false,
                        true,
                        6,
                        List.of("Python", "Pandas", "Scikit-learn", "XGBoost", "LightGBM")
                ),
                new ProjectSeed(
                        "ekotrust",
                        "EkoTrust",
                        "EkoTrust",
                        "Prototype trilingue de « passeports économiques » vérifiables pour les entrepreneurs de l'économie informelle.",
                        "Trilingual prototype of verifiable 'economic passports' for informal-sector entrepreneurs.",
                        "Concept produit et prototype trilingue élaboré pour un pitch interne : génération de « passeports économiques » vérifiables permettant aux entrepreneurs de l'économie informelle de documenter leur activité et de renforcer leur crédibilité auprès des partenaires financiers.",
                        "Product concept and trilingual prototype created for an internal pitch: verifiable 'economic passports' enabling informal-sector entrepreneurs to document their activity and build trust with financial partners.",
                        ProjectCategory.CONCEPTS_ANALYSIS,
                        ProjectStatus.CONCEPT,
                        "Concepteur Produit & Prototypage",
                        "Product Designer & Prototyping",
                        "React, TypeScript, i18next, REST API",
                        null,
                        null,
                        false,
                        true,
                        7,
                        List.of("React", "TypeScript", "i18next", "REST API")
                ),
                new ProjectSeed(
                        "dschang-signal",
                        "Dschang Signal",
                        "Dschang Signal",
                        "Application web de signalement citoyen sécurisée par JWT avec Spring Boot et React.",
                        "Citizen incident-reporting web application secured with JWT using Spring Boot and React.",
                        "Application full-stack de signalement citoyen permettant de remonter et suivre les incidents urbains. Back-end REST développé en Java / Spring Boot avec authentification et autorisation JWT (Spring Security), couplé à une interface réactive React et une base PostgreSQL.",
                        "Full-stack citizen reporting web application for submitting and tracking local urban incidents. Built with a Java / Spring Boot REST API secured via Spring Security JWT, paired with a responsive React front-end and PostgreSQL persistence.",
                        ProjectCategory.ACADEMIC,
                        ProjectStatus.COMPLETED,
                        "Développeur Full-Stack",
                        "Full-Stack Developer",
                        "Java, Spring Boot, Spring Security (JWT), React, PostgreSQL",
                        "https://github.com/JoelSongho",
                        null,
                        false,
                        true,
                        8,
                        List.of("Java", "Spring Boot", "Spring Security (JWT)", "React", "PostgreSQL")
                ),
                new ProjectSeed(
                        "paystock",
                        "PayStock",
                        "PayStock",
                        "Gestion de stock pour quincaillerie en architecture microservices (Spring Boot, Eureka, API Gateway, JWT).",
                        "Hardware-store inventory management built on a microservices architecture (Spring Boot, Eureka, API Gateway, JWT).",
                        "Système distribué de gestion de stock pour quincaillerie conçu autour d'une architecture microservices : découverte de services via Spring Cloud Eureka, routage centralisé par API Gateway, sécurisation par jetons JWT et persistance relationnelle PostgreSQL.",
                        "Distributed inventory management system for hardware stores engineered with a microservices architecture: service discovery via Spring Cloud Eureka, centralized routing through API Gateway, JWT authentication, and PostgreSQL persistence.",
                        ProjectCategory.ACADEMIC,
                        ProjectStatus.COMPLETED,
                        "Architecte & Développeur Back-End Microservices",
                        "Microservices Architect & Back-End Developer",
                        "Java, Spring Boot, Microservices, Spring Cloud Eureka, API Gateway, Spring Security (JWT), PostgreSQL",
                        "https://github.com/JoelSongho",
                        null,
                        false,
                        true,
                        9,
                        List.of("Java", "Spring Boot", "Microservices", "Spring Cloud Eureka", "API Gateway", "Spring Security (JWT)", "PostgreSQL")
                )
        );

        for (ProjectSeed seed : projects) {
            if (projectRepository.existsBySlugIgnoreCase(seed.slug())) {
                continue;
            }

            Project project = Project.builder()
                    .slug(seed.slug())
                    .titleFr(seed.titleFr())
                    .titleEn(seed.titleEn())
                    .summaryFr(seed.summaryFr())
                    .summaryEn(seed.summaryEn())
                    .descriptionFr(seed.descriptionFr())
                    .descriptionEn(seed.descriptionEn())
                    .category(seed.category())
                    .status(seed.status())
                    .roleFr(seed.roleFr())
                    .roleEn(seed.roleEn())
                    .techStack(seed.techStack())
                    .githubUrl(seed.githubUrl())
                    .liveUrl(seed.liveUrl())
                    .featured(seed.featured())
                    .published(seed.published())
                    .displayOrder(seed.displayOrder())
                    .build();

            for (String skillName : seed.skillNames()) {
                Skill skill = skillsByKey.get(normalizeKey(skillName));
                if (skill != null) {
                    project.addSkill(skill);
                }
            }

            projectRepository.save(project);
        }
    }

    private static String normalizeKey(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private record SkillSeed(String name, SkillCategory category, int displayOrder) {
    }

    private record ProjectSeed(
            String slug,
            String titleFr,
            String titleEn,
            String summaryFr,
            String summaryEn,
            String descriptionFr,
            String descriptionEn,
            ProjectCategory category,
            ProjectStatus status,
            String roleFr,
            String roleEn,
            String techStack,
            String githubUrl,
            String liveUrl,
            boolean featured,
            boolean published,
            int displayOrder,
            List<String> skillNames
    ) {
    }
}
