package com.joelsongho.portfolio_api.common.config;

import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Locale;

/**
 * Adds an optional {@code Accept-Language} header dropdown ({@code en} / {@code fr}) to every
 * OpenAPI operation in Swagger UI so both API responses and request logs can be tested in EN or FR.
 */
@Configuration
public class OpenApiI18nConfig {

    @Bean
    public OperationCustomizer acceptLanguageHeaderCustomizer() {
        List<String> supportedLanguages = I18nConfig.SUPPORTED_LOCALES.stream()
                .map(Locale::getLanguage)
                .toList();
        String defaultLanguage = I18nConfig.DEFAULT_LOCALE.getLanguage();

        return (operation, handlerMethod) -> {
            boolean alreadyPresent = operation.getParameters() != null
                    && operation.getParameters().stream()
                    .anyMatch(p -> HttpHeaders.ACCEPT_LANGUAGE.equalsIgnoreCase(p.getName()));

            if (!alreadyPresent) {
                StringSchema schema = new StringSchema();
                schema.setEnum(supportedLanguages);
                schema.setDefault(defaultLanguage);

                Parameter acceptLanguageParam = new Parameter()
                        .in(ParameterIn.HEADER.toString())
                        .name(HttpHeaders.ACCEPT_LANGUAGE)
                        .description("Response and request log language (defaults to '" + defaultLanguage + "')")
                        .required(false)
                        .schema(schema);

                operation.addParametersItem(acceptLanguageParam);
            }
            return operation;
        };
    }
}
