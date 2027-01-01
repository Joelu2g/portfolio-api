package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.common.config.I18nConfig;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class MessageServiceTest {

    private final MessageSource messageSource = new I18nConfig().messageSource();

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void shouldResolveDefaultEnglishAndFrenchMessagesAndRequestAwareLogs() {
        MessageService enLogs = new MessageService(messageSource, "en");
        MessageService frLogs = new MessageService(messageSource, "fr");

        assertThat(enLogs.getMessage("error.auth.invalid_credentials", Locale.ENGLISH))
                .isEqualTo("Invalid email or password.");
        assertThat(enLogs.getMessage("error.auth.invalid_credentials", Locale.GERMAN))
                .isEqualTo("Invalid email or password.");
        assertThat(enLogs.getMessage("error.auth.invalid_credentials", Locale.FRENCH))
                .isEqualTo("Adresse email ou mot de passe incorrect.");

        // Outside HTTP request: uses configured default log locale
        assertThat(enLogs.getLogMessage("log.auth.refresh.success", "admin@example.com"))
                .isEqualTo("Session refreshed for admin email=admin@example.com.");
        assertThat(frLogs.getLogMessage("log.auth.refresh.success", "admin@example.com"))
                .isEqualTo("Session rafraîchie pour l'administrateur email=admin@example.com.");

        // Inside HTTP request (e.g. Swagger Accept-Language=fr): logs switch to request locale
        LocaleContextHolder.setLocale(Locale.FRENCH);
        assertThat(enLogs.getLogMessage("log.auth.refresh.success", "admin@example.com"))
                .isEqualTo("Session rafraîchie pour l'administrateur email=admin@example.com.");
    }

    @Test
    void shouldKeepIdenticalKeysAcrossDefaultEnglishAndFrenchBundles() throws IOException {
        Properties defaultProps = loadProperties("i18n/messages.properties");
        Properties enProps = loadProperties("i18n/messages_en.properties");
        Properties frProps = loadProperties("i18n/messages_fr.properties");

        assertThat(defaultProps.stringPropertyNames()).isNotEmpty();
        assertThat(enProps.stringPropertyNames()).containsExactlyInAnyOrderElementsOf(defaultProps.stringPropertyNames());
        assertThat(frProps.stringPropertyNames()).containsExactlyInAnyOrderElementsOf(defaultProps.stringPropertyNames());
    }

    private static Properties loadProperties(String resourcePath) throws IOException {
        Properties props = new Properties();
        try (InputStreamReader reader = new InputStreamReader(
                new ClassPathResource(resourcePath).getInputStream(),
                StandardCharsets.UTF_8
        )) {
            props.load(reader);
        }
        return props;
    }
}
