package com.joelsongho.portfolio_api.profile.dto;

import com.joelsongho.portfolio_api.profile.entity.Profile;

import java.time.LocalDateTime;
import java.util.List;

public record PublicProfileResponse(
        Long id,
        String fullName,
        String titleFr,
        String titleEn,
        String bioFr,
        String bioEn,
        String location,
        String availabilityStatus,
        String heroImageUrl,
        String cvUrlFr,
        String cvUrlEn,
        String emailPublic,
        LocalDateTime updatedAt,
        List<SocialLinkResponse> socialLinks
) {
    public static PublicProfileResponse from(Profile profile, List<SocialLinkResponse> socialLinks) {
        return new PublicProfileResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getTitleFr(),
                profile.getTitleEn(),
                profile.getBioFr(),
                profile.getBioEn(),
                profile.getLocation(),
                profile.getAvailabilityStatus(),
                profile.getHeroImageUrl(),
                profile.getCvUrlFr(),
                profile.getCvUrlEn(),
                profile.getEmailPublic(),
                profile.getUpdatedAt(),
                socialLinks
        );
    }
}
