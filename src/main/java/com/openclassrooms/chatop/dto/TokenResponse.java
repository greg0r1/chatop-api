package com.openclassrooms.chatop.dto;

/**
 * JWT returned after a registration or a login.
 */
public record TokenResponse(
        String token
) {
}
