package com.joelsongho.portfolio_api.media.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({CloudinaryProperties.class, MediaProperties.class})
public class MediaConfig {
}
