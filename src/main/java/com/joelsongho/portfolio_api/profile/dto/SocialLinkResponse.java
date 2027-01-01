package com.joelsongho.portfolio_api.profile.dto;

import com.joelsongho.portfolio_api.profile.entity.SocialLink;

public record SocialLinkResponse(
        Long id,
        String platform,
        String url,
        String icon,
        boolean visible,
        int displayOrder
) {
    public static SocialLinkResponse from(SocialLink link) {
        return new SocialLinkResponse(
                link.getId(),
                link.getPlatform(),
                link.getUrl(),
                link.getIcon(),
                link.isVisible(),
                link.getDisplayOrder()
        );
    }
}
