package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.ImageStorageException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import org.springframework.web.multipart.MultipartFile;

/**
 * Storage of the rental pictures.
 */
public interface ImageStorage {
    /**
     * Saves an uploaded picture under a generated name.
     *
     * @param file the uploaded picture
     * @return the generated file name, with its extension
     * @throws InvalidImageException if the file is missing, empty or is not a JPEG, PNG or WebP image
     * @throws ImageStorageException if the file cannot be read or written
     */
    String store(MultipartFile file);

    /**
     * Deletes a stored picture. Does nothing if it does not exist.
     *
     * @param filename the file name returned by {@link #store}
     * @throws ImageStorageException if the picture cannot be deleted
     */
    void delete(String filename);
}
