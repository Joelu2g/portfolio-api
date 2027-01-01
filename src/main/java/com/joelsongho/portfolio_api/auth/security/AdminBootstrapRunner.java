package com.joelsongho.portfolio_api.auth.security;

import com.joelsongho.portfolio_api.auth.entity.UserAdmin;
import com.joelsongho.portfolio_api.auth.enums.Role;
import com.joelsongho.portfolio_api.auth.repository.UserAdminRepository;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrapRunner implements ApplicationRunner {

    private final SecurityProperties securityProperties;
    private final UserAdminRepository userAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageService messageService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String email = securityProperties.getBootstrapAdmin().getEmail();
        String password = securityProperties.getBootstrapAdmin().getPassword();

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }

        if (userAdminRepository.count() > 0) {
            return;
        }

        UserAdmin saved = userAdminRepository.save(UserAdmin.builder()
                .email(email.trim())
                .passwordHash(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .build());

        messageService.logInfo(log, "log.auth.bootstrap.created", saved.getEmail());
    }
}
