package com.openclassrooms.chatop.dto;

import java.util.List;

/**
 * Response of the rental list route: the rentals are wrapped in a "rentals" field,
 * as expected by the front-end.
 */
public record RentalsResponse(List<RentalResponse> rentals) {
}
