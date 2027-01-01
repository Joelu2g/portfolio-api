package com.joelsongho.portfolio_api.media.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.media")
public class MediaProperties {

    /**
     * Maximum allowed upload size in bytes (defaults to 50 MB).
     */
    private long maxFileSizeBytes = 52_428_800L;
}
