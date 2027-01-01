package com.joelsongho.portfolio_api.common.i18n;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

public class AcceptLanguageLocaleResolver extends AcceptHeaderLocaleResolver {

    private final Locale fallbackLocale;
    private final List<Locale> supported;

    public AcceptLanguageLocaleResolver(Locale defaultLocale, List<Locale> supportedLocales) {
        this.fallbackLocale = defaultLocale;
        this.supported = List.copyOf(supportedLocales);
        setDefaultLocale(defaultLocale);
        setSupportedLocales(this.supported);
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        if (header == null || header.isBlank()) {
            return fallbackLocale;
        }

        try {
            List<Locale.LanguageRange> ranges = Locale.LanguageRange.parse(header).stream()
                    .filter(range -> range.getWeight() > 0.0)
                    .toList();
            if (ranges.isEmpty()) {
                return fallbackLocale;
            }
            Locale matched = Locale.lookup(ranges, supported);
            return matched != null ? matched : fallbackLocale;
        } catch (IllegalArgumentException ex) {
            return fallbackLocale;
        }
    }
}
