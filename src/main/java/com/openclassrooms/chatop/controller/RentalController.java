package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.RentalsResponse;
import com.openclassrooms.chatop.routes.ApiRoutes;
import com.openclassrooms.chatop.service.RentalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing the rental routes.
 */
@RestController
public class RentalController {
    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /**
     * Returns all the rentals (GET "/api/rentals").
     * <p>
     * Responds with 200 on success, or 401 if the token is missing or invalid.
     *
     * @return the rentals wrapped in a "rentals" field, with an empty list if there are none
     */
    @GetMapping(ApiRoutes.Rentals.ROOT)
    public RentalsResponse getRentals() {
        List<RentalResponse> rentals = rentalService.getAll().stream().map(RentalResponse::from).toList();
        return new RentalsResponse(rentals);
    }
}
