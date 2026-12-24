package com.saluro.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

@ConfigurationProperties(prefix = "saluro.cors")
public record CorsProperties(
        @DefaultValue("http://localhost:5500") List<String> allowedOrigins
) {
}
