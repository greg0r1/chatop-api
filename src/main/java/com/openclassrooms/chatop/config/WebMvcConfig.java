package com.openclassrooms.chatop.config;

import com.openclassrooms.chatop.exception.ImageStorageException;
import com.openclassrooms.chatop.routes.ApiRoutes;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Web MVC configuration: serves the uploaded pictures from the upload directory.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final String uploadDir;

    public WebMvcConfig(@Value("${storage.upload-dir}") String uploadDir) {
        this.uploadDir = uploadDir;
    }

    /**
     * Creates the upload directory at startup, so that it exists when the resource handler is registered.
     *
     * @throws ImageStorageException if the directory cannot be created
     */
    @PostConstruct
    void init() {
        try {
            Files.createDirectories(Path.of(uploadDir));
        } catch (IOException e) {
            throw new ImageStorageException("Could not create the upload directory", e);
        }
    }

    /**
     * Maps the uploads path of the API to the upload directory of the disk,
     * so that the stored pictures can be displayed by their URL.
     *
     * @param registry the registry of the resource handlers of the application
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(ApiRoutes.Uploads.ROOT + "/**")
                .addResourceLocations(Path.of(uploadDir).toAbsolutePath().toUri().toString());
    }
}
