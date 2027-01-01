package com.joelsongho.portfolio_api.project.dto;

import com.joelsongho.portfolio_api.project.enums.ProjectCategory;
import com.joelsongho.portfolio_api.project.enums.ProjectStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProjectRequest(
        @NotBlank(message = "{validation.project.slug.required}")
        @Size(max = 150, message = "{validation.project.slug.max}")
        @Pattern(
                regexp = "^[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*$",
                message = "{validation.project.slug.invalid}"
        )
        String slug,

        @NotBlank(message = "{validation.project.title_fr.required}")
        @Size(max = 200, message = "{validation.project.title.max}")
        String titleFr,

        @NotBlank(message = "{validation.project.title_en.required}")
        @Size(max = 200, message = "{validation.project.title.max}")
        String titleEn,

        @NotBlank(message = "{validation.project.summary_fr.required}")
        String summaryFr,

        @NotBlank(message = "{validation.project.summary_en.required}")
        String summaryEn,

        String descriptionFr,

        String descriptionEn,

        @NotNull(message = "{validation.project.category.required}")
        ProjectCategory category,

        @NotNull(message = "{validation.project.status.required}")
        ProjectStatus status,

        @Size(max = 255, message = "{validation.project.role.max}")
        String roleFr,

        @Size(max = 255, message = "{validation.project.role.max}")
        String roleEn,

        String techStack,

        @Size(max = 500, message = "{validation.url.max}")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "{validation.url.invalid}")
        String githubUrl,

        @Size(max = 500, message = "{validation.url.max}")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "{validation.url.invalid}")
        String liveUrl,

        @Size(max = 500, message = "{validation.url.max}")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "{validation.url.invalid}")
        String imageUrl,

        String architectureDiagram,

        boolean featured,

        boolean published,

        @Min(value = 0, message = "{validation.display_order.min}")
        int displayOrder,

        List<Long> skillIds
) {
}
