package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalUpdateRequest;
import com.openclassrooms.chatop.exception.ImageStorageException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import com.openclassrooms.chatop.exception.RentalAccessDeniedException;
import com.openclassrooms.chatop.exception.RentalNotFoundException;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic related to rentals.
 */
@Service
public class RentalService {
    private final RentalRepository rentalRepository;
    private final ImageStorage imageStorage;

    public RentalService(RentalRepository rentalRepository, ImageStorage imageStorage) {
        this.rentalRepository = rentalRepository;
        this.imageStorage = imageStorage;
    }

    /**
     * Retrieves all the rentals.
     *
     * @return the list of rentals, empty if there are none
     */
    @Transactional(readOnly = true)
    public List<Rental> getAll() {
        return rentalRepository.findAll();
    }

    /**
     * Retrieves a rental by its identifier.
     *
     * @param id the identifier of the rental
     * @return the matching rental
     * @throws RentalNotFoundException if no rental has this identifier
     */
    @Transactional(readOnly = true)
    public Rental getRental(Integer id) {
        return rentalRepository.findById(id).orElseThrow(RentalNotFoundException::new);
    }

    /**
     * Creates a rental with its picture. The picture is validated and stored first,
     * so that no rental is saved with an invalid picture.
     *
     * @param request the name, surface, price, description and picture of the rental
     * @param ownerId the identifier of the user who owns the rental
     * @throws InvalidImageException if the picture is missing, empty or is not an image
     * @throws ImageStorageException if the picture cannot be written
     */
    public void createRental(RentalRequest request, int ownerId) {
        String pictureName = imageStorage.store(request.picture());
        Rental rental = new Rental();
        rental.setName(request.name());
        rental.setSurface(request.surface());
        rental.setPrice(request.price());
        rental.setDescription(request.description());
        rental.setPictureName(pictureName);
        rental.setOwnerId(ownerId);
        try {
            rentalRepository.save(rental);
        } catch (RuntimeException e) {
            imageStorage.delete(pictureName);
            throw e;
        }
    }

    /**
     * Updates the name, surface, price and description of a rental.
     * The picture and the owner are not modified.
     *
     * @param rentalId the identifier of the rental to update
     * @param request  the new name, surface, price and description of the rental
     * @param userId   the identifier of the user who requests the update
     * @throws RentalNotFoundException     if no rental has this identifier
     * @throws RentalAccessDeniedException if the user does not own the rental
     */
    @Transactional
    public void updateRental(int rentalId, RentalUpdateRequest request, int userId) {
        Rental rental = getRental(rentalId);
        if (rental.getOwnerId() != userId) {
            throw new RentalAccessDeniedException();
        }
        rental.setName(request.name());
        rental.setSurface(request.surface());
        rental.setPrice(request.price());
        rental.setDescription(request.description());
    }
}
