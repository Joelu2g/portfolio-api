package com.joelsongho.portfolio_api.profile.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SocialLinkRequest(
        @NotBlank(message = "{validation.social.platform.required}")
        @Size(max = 100, message = "{validation.social.platform.max}")
        String platform,

        @NotBlank(message = "{validation.social.url.required}")
        @Size(max = 500, message = "{validation.social.url.max}")
        @Pattern(regexp = "^(https?://|mailto:)\\S+$", message = "{validation.social.url.invalid}")
        String url,

        @Size(max = 100, message = "{validation.social.icon.max}")
        String icon,

        boolean visible,

        @Min(value = 0, message = "{validation.display_order.min}")
        int displayOrder
) {
}
