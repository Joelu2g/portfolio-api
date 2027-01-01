package com.joelsongho.portfolio_api.media.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.joelsongho.portfolio_api.common.exception.MediaStorageException;
import com.joelsongho.portfolio_api.common.i18n.MessageService;
import com.joelsongho.portfolio_api.media.config.CloudinaryProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryMediaStorageService implements MediaStorageService {

    private final CloudinaryProperties cloudinaryProperties;
    private final MessageService messageService;

    @Override
    public StoredMedia uploadImage(byte[] bytes, String originalFilename, String contentType) {
        Cloudinary cloudinary = buildClient();
        String folder = normalizeFolder() + "/images";
        Map<?, ?> options = ObjectUtils.asMap(
                "resource_type", "image",
                "folder", folder,
                "unique_filename", true,
                "overwrite", false
        );
        return executeUpload(cloudinary, bytes, options);
    }

    @Override
    public StoredMedia uploadCvPdf(byte[] bytes, String lang) {
        Cloudinary cloudinary = buildClient();
        String folder = normalizeFolder() + "/cv";
        Map<?, ?> options = ObjectUtils.asMap(
                "resource_type", "raw",
                "folder", folder,
                "public_id", "cv_" + lang + ".pdf",
                "overwrite", true,
                "invalidate", true
        );
        return executeUpload(cloudinary, bytes, options);
    }

    private Cloudinary buildClient() {
        if (!cloudinaryProperties.isConfigured()) {
            throw new MediaStorageException(messageService.getMessage("error.media.storage_not_configured"));
        }
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudinaryProperties.getCloudName().trim(),
                "api_key", cloudinaryProperties.getApiKey().trim(),
                "api_secret", cloudinaryProperties.getApiSecret().trim(),
                "secure", true
        ));
    }

    private StoredMedia executeUpload(Cloudinary cloudinary, byte[] bytes, Map<?, ?> options) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(bytes, options);
            Object secureUrl = result.get("secure_url");
            Object publicId = result.get("public_id");
            if (secureUrl == null || secureUrl.toString().isBlank()) {
                throw new MediaStorageException(messageService.getMessage("error.media.upload_failed"));
            }
            return new StoredMedia(
                    secureUrl.toString(),
                    publicId != null ? publicId.toString() : ""
            );
        } catch (IOException ex) {
            messageService.logError(log, "log.media.upload.failed", ex);
            throw new MediaStorageException(messageService.getMessage("error.media.upload_failed"), ex);
        }
    }

    private String normalizeFolder() {
        String folder = cloudinaryProperties.getFolder();
        if (folder == null || folder.isBlank()) {
            return "portfolio";
        }
        return folder.trim().replaceAll("^/+|/+$", "");
    }
}
