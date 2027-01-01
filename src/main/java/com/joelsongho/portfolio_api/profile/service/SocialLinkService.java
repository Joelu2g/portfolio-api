package com.joelsongho.portfolio_api.profile.service;

import com.joelsongho.portfolio_api.common.exception.ResourceNotFoundException;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import com.joelsongho.portfolio_api.profile.dto.SocialLinkRequest;
import com.joelsongho.portfolio_api.profile.dto.SocialLinkResponse;
import com.joelsongho.portfolio_api.profile.entity.SocialLink;
import com.joelsongho.portfolio_api.profile.repository.SocialLinkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocialLinkService {

    private final SocialLinkRepository socialLinkRepository;
    private final MessageService messageService;

    @Transactional(readOnly = true)
    public List<SocialLinkResponse> getAllAdmin() {
        return socialLinkRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(SocialLinkResponse::from)
                .toList();
    }

    @Transactional
    public SocialLinkResponse create(SocialLinkRequest request) {
        SocialLink entity = SocialLink.builder()
                .platform(request.platform().trim())
                .url(request.url().trim())
                .icon(trimToNull(request.icon()))
                .visible(request.visible())
                .displayOrder(request.displayOrder())
                .build();

        SocialLink saved = socialLinkRepository.saveAndFlush(entity);
        messageService.logInfo(log, "log.social_link.created", saved.getId(), saved.getPlatform());
        return SocialLinkResponse.from(saved);
    }

    @Transactional
    public SocialLinkResponse update(Long id, SocialLinkRequest request) {
        SocialLink existing = socialLinkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.social_link.not_found")));

        existing.setPlatform(request.platform().trim());
        existing.setUrl(request.url().trim());
        existing.setIcon(trimToNull(request.icon()));
        existing.setVisible(request.visible());
        existing.setDisplayOrder(request.displayOrder());

        SocialLink saved = socialLinkRepository.saveAndFlush(existing);
        messageService.logInfo(log, "log.social_link.updated", saved.getId(), saved.getPlatform());
        return SocialLinkResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        SocialLink existing = socialLinkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("error.social_link.not_found")));

        socialLinkRepository.delete(existing);
        messageService.logInfo(log, "log.social_link.deleted", id);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
