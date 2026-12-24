package com.saluro.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "saluro.admin")
public record AdminProperties(
        @DefaultValue("admin") String username,
        @DefaultValue("") String password
) {
}
