package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.config.StorageProperties;
import com.openclassrooms.chatop.exception.ImageStorageException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Stores the uploaded pictures on the local disk.
 */
@Service
public class LocalImageStorage implements ImageStorage {
    private final String uploadDir;

    public LocalImageStorage(StorageProperties properties) {
        this.uploadDir = properties.uploadDir();
    }

    /**
     * Returns the extension matching the signature of the file, whatever its name or declared type.
     *
     * @param file the uploaded file
     * @return ".jpg", ".png" or ".webp"
     * @throws InvalidImageException if the file is not a JPEG, PNG or WebP image
     * @throws ImageStorageException if the file cannot be read
     */
    private static String detectExtension(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(12);
            if (startsWith(header, 0, 0xFF, 0xD8, 0xFF)) {
                return ".jpg";
            }
            if (startsWith(header, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
                return ".png";
            }
            if (startsWith(header, 0, 'R', 'I', 'F', 'F') && startsWith(header, 8, 'W', 'E', 'B', 'P')) {
                return ".webp";
            }
        } catch (IOException e) {
            throw new ImageStorageException("Could not read the picture", e);
        }
        throw new InvalidImageException("Picture must be a JPEG, PNG or WebP image");
    }

    private static boolean startsWith(byte[] data, int offset, int... signature) {
        if (data.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((data[offset + i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks that the uploaded file is present and not empty.
     *
     * @param file the uploaded file
     * @throws InvalidImageException if the file is missing or empty
     */
    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("Picture is required");
        }
    }

    @Override
    public String store(MultipartFile file) {
        validate(file);
        String extension = detectExtension(file);
        Path directory = Path.of(uploadDir);
        String filename = UUID.randomUUID() + extension;
        Path target = directory.resolve(filename);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ImageStorageException("Could not store the picture", e);
        }

        return filename;
    }

    @Override
    public void delete(String filename) {
        try {
            Files.deleteIfExists(Path.of(uploadDir).resolve(filename));
        } catch (IOException e) {
            throw new ImageStorageException("Could not delete the picture", e);
        }
    }
}
