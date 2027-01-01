package com.joelsongho.portfolio_api.media.service;

public interface MediaStorageService {

    StoredMedia uploadImage(byte[] bytes, String originalFilename, String contentType);

    StoredMedia uploadCvPdf(byte[] bytes, String lang);

    record StoredMedia(String secureUrl, String publicId) {
    }
}
