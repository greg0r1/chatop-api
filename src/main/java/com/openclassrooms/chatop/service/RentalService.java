package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.ImageStorageException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import com.openclassrooms.chatop.exception.RentalAccessDeniedException;
import com.openclassrooms.chatop.exception.RentalNotFoundException;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic related to rentals.
 */
@Service
public class RentalService {
    private final RentalRepository rentalRepository;
    private final FileStorageService fileStorageService;

    public RentalService(RentalRepository rentalRepository, FileStorageService fileStorageService) {
        this.rentalRepository = rentalRepository;
        this.fileStorageService = fileStorageService;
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
     * @param name        the name of the rental
     * @param surface     the surface of the rental
     * @param price       the price of the rental
     * @param description the description of the rental
     * @param file        the picture of the rental
     * @param ownerId     the identifier of the user who owns the rental
     * @throws InvalidImageException if the picture is missing, empty or is not an image
     * @throws ImageStorageException if the picture cannot be written
     */
    public void createRental(String name, BigDecimal surface, BigDecimal price, String description, MultipartFile file, int ownerId) {
        String pictureUrl = fileStorageService.store(file);
        Rental rental = new Rental();
        rental.setName(name);
        rental.setSurface(surface);
        rental.setPrice(price);
        rental.setDescription(description);
        rental.setPictureUrl(pictureUrl);
        rental.setOwnerId(ownerId);
        rentalRepository.save(rental);
    }

    /**
     * Updates the name, surface, price and description of a rental.
     * The picture and the owner are not modified.
     *
     * @param rentalId    the identifier of the rental to update
     * @param name        the new name of the rental
     * @param surface     the new surface of the rental
     * @param price       the new price of the rental
     * @param description the new description of the rental
     * @param userId      the identifier of the user who requests the update
     * @throws RentalNotFoundException     if no rental has this identifier
     * @throws RentalAccessDeniedException if the user does not own the rental
     */
    @Transactional
    public void updateRental(int rentalId, String name, BigDecimal surface, BigDecimal price, String description, int userId) {
        Rental rental = getRental(rentalId);
        if (rental.getOwnerId() != userId) {
            throw new RentalAccessDeniedException();
        }
        rental.setName(name);
        rental.setSurface(surface);
        rental.setPrice(price);
        rental.setDescription(description);
        rentalRepository.save(rental);
    }
}
