package com.joelsongho.portfolio_api.common.i18n;

import com.joelsongho.portfolio_api.common.config.I18nConfig;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class MessageService {

    private final MessageSource messageSource;
    private final Locale defaultLogLocale;

    public MessageService(
            MessageSource messageSource,
            @Value("${app.i18n.log-locale:en}") String configuredLogLocale
    ) {
        this.messageSource = messageSource;
        this.defaultLogLocale = normalizeLocale(configuredLogLocale);
    }

    public String getMessage(String code, Object... args) {
        return getMessage(code, resolveCurrentLocale(), args);
    }

    public String getMessage(String code, Locale locale, Object... args) {
        Locale effectiveLocale = normalizeLocale(locale);
        try {
            return messageSource.getMessage(code, args, effectiveLocale);
        } catch (NoSuchMessageException ex) {
            return code;
        }
    }

    /**
     * Resolves log messages using the active HTTP request's {@code Accept-Language} locale
     * (selectable in Swagger UI), falling back to {@code app.i18n.log-locale} (default {@code en})
     * outside of an HTTP request.
     */
    public String getLogMessage(String code, Object... args) {
        Locale activeLocale = LocaleContextHolder.getLocaleContext() != null
                ? normalizeLocale(LocaleContextHolder.getLocale())
                : defaultLogLocale;
        return getMessage(code, activeLocale, args);
    }

    public Locale getDefaultLogLocale() {
        return defaultLogLocale;
    }

    public void logInfo(Logger logger, String code, Object... args) {
        if (logger.isInfoEnabled()) {
            logger.info(getLogMessage(code, args));
        }
    }

    public void logWarn(Logger logger, String code, Object... args) {
        if (logger.isWarnEnabled()) {
            logger.warn(getLogMessage(code, args));
        }
    }

    public void logDebug(Logger logger, String code, Object... args) {
        if (logger.isDebugEnabled()) {
            logger.debug(getLogMessage(code, args));
        }
    }

    public void logError(Logger logger, String code, Throwable throwable, Object... args) {
        if (logger.isErrorEnabled()) {
            logger.error(getLogMessage(code, args), throwable);
        }
    }

    public Locale resolveCurrentLocale() {
        if (LocaleContextHolder.getLocaleContext() == null) {
            return I18nConfig.DEFAULT_LOCALE;
        }
        return normalizeLocale(LocaleContextHolder.getLocale());
    }

    private static Locale normalizeLocale(Locale locale) {
        if (locale == null) {
            return I18nConfig.DEFAULT_LOCALE;
        }
        String language = locale.getLanguage();
        for (Locale supported : I18nConfig.SUPPORTED_LOCALES) {
            if (supported.getLanguage().equalsIgnoreCase(language)) {
                return supported;
            }
        }
        return I18nConfig.DEFAULT_LOCALE;
    }

    private static Locale normalizeLocale(String languageTag) {
        if (languageTag == null || languageTag.isBlank()) {
            return I18nConfig.DEFAULT_LOCALE;
        }
        String normalized = languageTag.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("fr")) {
            return Locale.FRENCH;
        }
        return Locale.ENGLISH;
    }
}
