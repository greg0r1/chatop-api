package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body of the message creation request. The sender is not read from the body:
 * it is always the authenticated user, so a "user_id" field sent by the client is ignored.
 */
public record MessageRequest(
        @NotNull @JsonProperty("rental_id") Integer rentalId,
        @NotBlank @Size(max = 2000) String message
) {
}
