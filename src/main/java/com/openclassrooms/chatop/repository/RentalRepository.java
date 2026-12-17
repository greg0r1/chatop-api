package com.openclassrooms.chatop.repository;

import com.openclassrooms.chatop.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data access for the rentals.
 */
public interface RentalRepository extends JpaRepository<Rental, Integer> {
}
