package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.openclassrooms.chatop.model.User;

import java.time.LocalDateTime;

/**
 * Public view of a user, as returned by the user routes.
 * The password is deliberately not part of it.
 */
public record UserResponse(
        Integer id,
        String name,
        String email,
        @JsonProperty("created_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime createdAt,
        @JsonProperty("updated_at") @JsonFormat(pattern = "yyyy/MM/dd") LocalDateTime updatedAt
) {
    /**
     * Builds the public response for a user from its entity.
     *
     * @param user the user entity
     * @return the response, without the password
     */
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt(), user.getUpdatedAt());
    }
}
