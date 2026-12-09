package com.openclassrooms.chatop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Body of the rental update request, sent as multipart form data.
 * The picture and the owner cannot be modified: the owner is always the authenticated user.
 */
public record RentalUpdateRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull @Positive BigDecimal surface,
        @NotNull @Positive BigDecimal price,
        @NotBlank @Size(max = 2000) String description
) {
}
