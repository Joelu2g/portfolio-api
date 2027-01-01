package com.joelsongho.portfolio_api.profile.service;

import com.joelsongho.portfolio_api.common.exception.ResourceNotFoundException;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import com.joelsongho.portfolio_api.profile.dto.ProfileResponse;
import com.joelsongho.portfolio_api.profile.dto.ProfileUpdateRequest;
import com.joelsongho.portfolio_api.profile.dto.PublicProfileResponse;
import com.joelsongho.portfolio_api.profile.dto.SocialLinkResponse;
import com.joelsongho.portfolio_api.profile.entity.Profile;
import com.joelsongho.portfolio_api.profile.repository.ProfileRepository;
import com.joelsongho.portfolio_api.profile.repository.SocialLinkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final SocialLinkRepository socialLinkRepository;
    private final MessageService messageService;

    @Transactional(readOnly = true)
    public PublicProfileResponse getPublicProfile() {
        Profile profile = profileRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.profile.not_found")));

        List<SocialLinkResponse> visibleLinks = socialLinkRepository.findByVisibleTrueOrderByDisplayOrderAsc()
                .stream()
                .map(SocialLinkResponse::from)
                .toList();

        return PublicProfileResponse.from(profile, visibleLinks);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getAdminProfile() {
        Profile profile = profileRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.profile.not_found")));
        return ProfileResponse.from(profile);
    }

    @Transactional
    public ProfileResponse upsertProfile(ProfileUpdateRequest request) {
        Profile profile = profileRepository.findFirstByOrderByIdAsc()
                .orElseGet(Profile::new);

        profile.setFullName(request.fullName().trim());
        profile.setTitleFr(request.titleFr().trim());
        profile.setTitleEn(request.titleEn().trim());
        profile.setBioFr(trimToNull(request.bioFr()));
        profile.setBioEn(trimToNull(request.bioEn()));
        profile.setLocation(trimToNull(request.location()));
        profile.setAvailabilityStatus(trimToNull(request.availabilityStatus()));
        profile.setEmailPublic(request.emailPublic().trim());

        if (request.heroImageUrl() != null) {
            profile.setHeroImageUrl(trimToNull(request.heroImageUrl()));
        }
        if (request.cvUrlFr() != null) {
            profile.setCvUrlFr(trimToNull(request.cvUrlFr()));
        }
        if (request.cvUrlEn() != null) {
            profile.setCvUrlEn(trimToNull(request.cvUrlEn()));
        }

        Profile saved = profileRepository.saveAndFlush(profile);
        messageService.logInfo(log, "log.profile.updated", saved.getId());
        return ProfileResponse.from(saved);
    }

    @Transactional
    public ProfileResponse updateCvUrl(String lang, String secureUrl) {
        Profile profile = profileRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.profile.not_found")));

        String normalized = lang.trim().toLowerCase(Locale.ROOT);
        if ("fr".equals(normalized)) {
            profile.setCvUrlFr(secureUrl);
        } else if ("en".equals(normalized)) {
            profile.setCvUrlEn(secureUrl);
        } else {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_cv_lang"));
        }

        Profile saved = profileRepository.saveAndFlush(profile);
        messageService.logInfo(log, "log.profile.cv_updated", normalized, saved.getId());
        return ProfileResponse.from(saved);
    }

    @Transactional
    public ProfileResponse updateHeroImageUrl(String secureUrl) {
        Profile profile = profileRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.profile.not_found")));

        profile.setHeroImageUrl(secureUrl);
        Profile saved = profileRepository.saveAndFlush(profile);
        messageService.logInfo(log, "log.profile.hero_image_updated", saved.getId());
        return ProfileResponse.from(saved);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
