package com.joelsongho.portfolio_api.media.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MediaUploadResponse(
        String url,
        String publicId,
        String contentType,
        long size,
        String lang
) {
}
