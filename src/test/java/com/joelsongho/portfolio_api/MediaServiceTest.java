package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.common.config.I18nConfig;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import com.joelsongho.portfolio_api.media.config.MediaProperties;
import com.joelsongho.portfolio_api.media.service.MediaService;
import com.joelsongho.portfolio_api.media.service.MediaStorageService;
import com.joelsongho.portfolio_api.profile.service.ProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

class MediaServiceTest {

    private MediaStorageService mediaStorageService;
    private ProfileService profileService;
    private MediaService mediaService;

    @BeforeEach
    void setUp() {
        mediaStorageService = Mockito.mock(MediaStorageService.class);
        profileService = Mockito.mock(ProfileService.class);
        MediaProperties mediaProperties = new MediaProperties();
        mediaProperties.setMaxFileSizeBytes(16L);
        MessageService messageService = new MessageService(new I18nConfig().messageSource(), "en");
        mediaService = new MediaService(mediaStorageService, mediaProperties, profileService, messageService);
    }

    @Test
    void shouldRejectEmptyAndOversizedFilesBeforeCallingStorage() {
        MockMultipartFile emptyImage = new MockMultipartFile("file", "empty.png", MediaType.IMAGE_PNG_VALUE, new byte[0]);
        assertThatThrownBy(() -> mediaService.uploadImage(emptyImage, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("empty");

        byte[] oversizedPdf = "%PDF-1.7-0123456789-oversized".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile bigCv = new MockMultipartFile("file", "cv.pdf", MediaType.APPLICATION_PDF_VALUE, oversizedPdf);
        assertThatThrownBy(() -> mediaService.uploadCv(bigCv, "fr"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("50 MB");

        verifyNoInteractions(mediaStorageService, profileService);
    }

    @Test
    void shouldRejectSpoofedImageAndPdfMagicBytes() {
        MockMultipartFile fakePng = new MockMultipartFile(
                "file",
                "fake.png",
                MediaType.IMAGE_PNG_VALUE,
                "not-a-png".getBytes(StandardCharsets.UTF_8)
        );
        assertThatThrownBy(() -> mediaService.uploadImage(fakePng, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid image");

        MockMultipartFile fakePdf = new MockMultipartFile(
                "file",
                "fake.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "plain-text".getBytes(StandardCharsets.UTF_8)
        );
        assertThatThrownBy(() -> mediaService.uploadCv(fakePdf, "en"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid CV");

        verifyNoInteractions(mediaStorageService, profileService);
    }
}
