package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.openclassrooms.chatop.model.Rental;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Public view of a rental, as returned by the rental routes.
 * Field names and date format follow the contract expected by the front-end
 * (snake_case names, dates without time).
 */
public record RentalResponse(
        Integer id,
        String name,
        BigDecimal surface,
        BigDecimal price,
        String picture,
        String description,
        @JsonProperty("owner_id")
        Integer ownerId,
        @JsonProperty("created_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime createdAt,
        @JsonProperty("updated_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime updatedAt
) {
    /**
     * Builds the response for a rental from its entity.
     *
     * @param rental the rental entity
     * @param picturesUrl the base URL of the pictures, ending with a slash
     * @return the response to send to the client
     */
    public static RentalResponse from(Rental rental, String picturesUrl) {
        return new RentalResponse(
                rental.getId(),
                rental.getName(),
                rental.getSurface(),
                rental.getPrice(),
                rental.getPictureName() == null ? null : picturesUrl + rental.getPictureName(),
                rental.getDescription(),
                rental.getOwnerId(),
                rental.getCreatedAt(),
                rental.getUpdatedAt());
    }
}
