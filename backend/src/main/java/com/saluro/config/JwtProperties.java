package com.saluro.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "saluro.jwt")
public record JwtProperties(
        String secret,
        @DefaultValue("3600") long expirationSeconds
) {
}
