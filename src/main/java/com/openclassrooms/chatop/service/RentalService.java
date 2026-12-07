package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.exception.RentalNotFoundException;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.repository.RentalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic related to rentals.
 */
@Service
public class RentalService {
    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    /**
     * Retrieves all the rentals.
     *
     * @return the list of rentals, empty if there are none
     */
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
    public Rental getRental(Integer id) {
        return rentalRepository.findById(id).orElseThrow(RentalNotFoundException::new);
    }
}
