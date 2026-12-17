package com.openclassrooms.chatop.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Settings of the picture storage: the directory the files are written to.
 */
@Validated
@ConfigurationProperties(prefix = "storage")
public record StorageProperties(@NotBlank String uploadDir) {
}
