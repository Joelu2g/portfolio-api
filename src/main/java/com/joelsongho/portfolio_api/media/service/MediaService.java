package com.joelsongho.portfolio_api.media.service;

import com.joelsongho.portfolio_api.common.exception.MediaStorageException;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import com.joelsongho.portfolio_api.media.config.MediaProperties;
import com.joelsongho.portfolio_api.media.dto.MediaUploadResponse;
import com.joelsongho.portfolio_api.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediaService {

    private static final Set<String> ALLOWED_IMAGE_MIME_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );
    private static final String PDF_MIME_TYPE = "application/pdf";

    private final MediaStorageService mediaStorageService;
    private final MediaProperties mediaProperties;
    private final ProfileService profileService;
    private final MessageService messageService;

    public MediaUploadResponse uploadImage(MultipartFile file, String target) {
        validatePresenceAndSize(file);

        String contentType = normalizeMimeType(file.getContentType());
        if (!ALLOWED_IMAGE_MIME_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_image_type"));
        }

        byte[] bytes = readBytes(file);
        if (!hasValidImageSignature(bytes, contentType)) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_image_type"));
        }

        MediaStorageService.StoredMedia stored = mediaStorageService.uploadImage(
                bytes,
                file.getOriginalFilename(),
                contentType
        );

        if ("hero".equalsIgnoreCase(target)) {
            profileService.updateHeroImageUrl(stored.secureUrl());
        }

        messageService.logInfo(log, "log.media.image.uploaded", stored.publicId(), file.getSize());
        return new MediaUploadResponse(stored.secureUrl(), stored.publicId(), contentType, file.getSize(), null);
    }

    public MediaUploadResponse uploadCv(MultipartFile file, String lang) {
        String normalizedLang = normalizeCvLanguage(lang);
        validatePresenceAndSize(file);

        String contentType = normalizeMimeType(file.getContentType());
        if (!PDF_MIME_TYPE.equals(contentType)) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_pdf_type"));
        }

        byte[] bytes = readBytes(file);
        if (!hasPdfSignature(bytes)) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_pdf_type"));
        }

        MediaStorageService.StoredMedia stored = mediaStorageService.uploadCvPdf(bytes, normalizedLang);
        profileService.updateCvUrl(normalizedLang, stored.secureUrl());

        messageService.logInfo(log, "log.media.cv.uploaded", normalizedLang, stored.publicId(), file.getSize());
        return new MediaUploadResponse(stored.secureUrl(), stored.publicId(), contentType, file.getSize(), normalizedLang);
    }

    private void validatePresenceAndSize(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.empty_file"));
        }
        long maxSize = mediaProperties.getMaxFileSizeBytes();
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.file_too_large"));
        }
    }

    private String normalizeCvLanguage(String lang) {
        if (lang == null || lang.isBlank()) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_cv_lang"));
        }
        String normalized = lang.trim().toLowerCase(Locale.ROOT);
        if (!"fr".equals(normalized) && !"en".equals(normalized)) {
            throw new IllegalArgumentException(messageService.getMessage("error.media.invalid_cv_lang"));
        }
        return normalized;
    }

    private static String normalizeMimeType(String contentType) {
        if (contentType == null) {
            return "";
        }
        int semicolon = contentType.indexOf(';');
        String base = semicolon >= 0 ? contentType.substring(0, semicolon) : contentType;
        return base.trim().toLowerCase(Locale.ROOT);
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new MediaStorageException(messageService.getMessage("error.media.upload_failed"), ex);
        }
    }

    private static boolean hasPdfSignature(byte[] bytes) {
        if (bytes.length < 5) {
            return false;
        }
        String header = new String(bytes, 0, 5, StandardCharsets.US_ASCII);
        return "%PDF-".equals(header);
    }

    private static boolean hasValidImageSignature(byte[] bytes, String contentType) {
        if (bytes.length < 4) {
            return false;
        }
        return switch (contentType) {
            case "image/jpeg" -> (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            case "image/png" -> bytes.length >= 8
                    && (bytes[0] & 0xFF) == 0x89
                    && bytes[1] == 0x50
                    && bytes[2] == 0x4E
                    && bytes[3] == 0x47;
            case "image/gif" -> bytes.length >= 6
                    && (new String(bytes, 0, 6, StandardCharsets.US_ASCII).equals("GIF87a")
                    || new String(bytes, 0, 6, StandardCharsets.US_ASCII).equals("GIF89a"));
            case "image/webp" -> bytes.length >= 12
                    && new String(bytes, 0, 4, StandardCharsets.US_ASCII).equals("RIFF")
                    && new String(bytes, 8, 4, StandardCharsets.US_ASCII).equals("WEBP");
            default -> false;
        };
    }
}
