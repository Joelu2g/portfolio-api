package com.joelsongho.portfolio_api.common.i18n;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.util.Locale;

@RequiredArgsConstructor
public class LocaleContextFilter extends OncePerRequestFilter {

    private final LocaleResolver localeResolver;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        LocaleContext previousLocaleContext = LocaleContextHolder.getLocaleContext();
        Locale resolvedLocale = localeResolver.resolveLocale(request);
        LocaleContextHolder.setLocale(resolvedLocale);
        try {
            filterChain.doFilter(request, response);
        } finally {
            LocaleContextHolder.setLocaleContext(previousLocaleContext);
        }
    }
}
