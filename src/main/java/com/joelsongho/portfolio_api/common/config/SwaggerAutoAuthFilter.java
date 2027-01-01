package com.joelsongho.portfolio_api.common.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class SwaggerAutoAuthFilter extends OncePerRequestFilter {

    private static final String SCRIPT_TAG = "<script src=\"/swagger-auto-auth.js\"></script>";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        return !"/swagger-ui/index.html".equals(uri);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        ContentCachingResponseWrapper wrapped = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, wrapped);

        byte[] content = wrapped.getContentAsByteArray();
        String contentType = wrapped.getContentType();
        if (content.length > 0 && contentType != null && contentType.contains("text/html")) {
            String html = new String(content, StandardCharsets.UTF_8);
            if (!html.contains("/swagger-auto-auth.js") && html.contains("</body>")) {
                String updated = html.replace("</body>", SCRIPT_TAG + "\n</body>");
                byte[] updatedBytes = updated.getBytes(StandardCharsets.UTF_8);
                response.setContentLength(updatedBytes.length);
                response.getOutputStream().write(updatedBytes);
                return;
            }
        }

        wrapped.copyBodyToResponse();
    }
}
