package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.ImageStorageException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import com.openclassrooms.chatop.routes.ApiRoutes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Stores the uploaded pictures on the disk and builds the URL they are served at.
 */
@Service
public class FileStorageService {
    private final String uploadDir;
    private final String baseUrl;

    public FileStorageService(@Value("${storage.upload-dir}") String uploadDir, @Value("${app.base-url}") String baseUrl) {
        this.uploadDir = uploadDir;
        this.baseUrl = baseUrl;
    }

    /**
     * Returns the extension of the original name of the uploaded file.
     *
     * @param file the uploaded file
     * @return the extension with its dot (for example ".jpg"), or an empty string if the name has none
     */
    private static String getExtension(MultipartFile file) {
        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        return extension;
    }

    /**
     * Checks that the uploaded file is present, not empty and declared as an image.
     *
     * @param file the uploaded file
     * @throws InvalidImageException if the file is missing, empty or is not an image
     */
    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("Picture is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidImageException("Picture must be an image");
        }
    }

    /**
     * Saves an uploaded picture in the upload directory under a generated name.
     *
     * @param file the uploaded picture
     * @return the absolute URL the picture is served at
     * @throws InvalidImageException if the file is missing, empty or is not an image
     * @throws ImageStorageException if the file cannot be written
     */
    public String store(MultipartFile file) {
        validate(file);
        String extension = getExtension(file);
        Path directory = Path.of(uploadDir);
        String filename = UUID.randomUUID() + extension;
        Path target = directory.resolve(filename);
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ImageStorageException("Could not store the picture", e);
        }

        return baseUrl + ApiRoutes.Uploads.ROOT + "/" + filename;
    }
}
