package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.enums.Role;
import com.joelsongho.portfolio_api.auth.repository.UserAdminRepository;
import com.joelsongho.portfolio_api.auth.security.AdminBootstrapRunner;
import com.joelsongho.portfolio_api.auth.security.SecurityProperties;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminBootstrapRunnerTest {

    @Autowired
    private UserAdminRepository userAdminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MessageService messageService;

    @Test
    void shouldCreateInitialAdminWithBcryptHashOnlyWhenNoAdminExists() {
        userAdminRepository.deleteAll();
        userAdminRepository.flush();

        SecurityProperties properties = new SecurityProperties();
        properties.getBootstrapAdmin().setEmail("  Initial.Admin@Example.com ");
        properties.getBootstrapAdmin().setPassword("SuperSecretPass123!");

        AdminBootstrapRunner runner = new AdminBootstrapRunner(
                properties,
                userAdminRepository,
                passwordEncoder,
                messageService
        );

        runner.run(new DefaultApplicationArguments());

        assertThat(userAdminRepository.count()).isEqualTo(1L);
        UserAdmin created = userAdminRepository.findByEmailIgnoreCase("initial.admin@example.com").orElseThrow();
        assertThat(created.getEmail()).isEqualTo("initial.admin@example.com");
        assertThat(created.getRole()).isEqualTo(Role.ADMIN);
        assertThat(created.getPasswordHash()).isNotEqualTo("SuperSecretPass123!");
        assertThat(created.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("SuperSecretPass123!", created.getPasswordHash())).isTrue();

        // Re-running with different credentials must not duplicate or overwrite existing admin
        properties.getBootstrapAdmin().setEmail("second@example.com");
        properties.getBootstrapAdmin().setPassword("AnotherSecret456!");
        runner.run(new DefaultApplicationArguments());

        assertThat(userAdminRepository.count()).isEqualTo(1L);
        assertThat(userAdminRepository.findByEmailIgnoreCase("second@example.com")).isEmpty();
    }

    @Test
    void shouldSkipBootstrapWhenEnvCredentialsAreBlank() {
        userAdminRepository.deleteAll();
        userAdminRepository.flush();

        SecurityProperties properties = new SecurityProperties();
        properties.getBootstrapAdmin().setEmail("admin@example.com");
        properties.getBootstrapAdmin().setPassword("   ");

        AdminBootstrapRunner runner = new AdminBootstrapRunner(
                properties,
                userAdminRepository,
                passwordEncoder,
                messageService
        );

        runner.run(new DefaultApplicationArguments());

        assertThat(userAdminRepository.count()).isZero();
    }
}
