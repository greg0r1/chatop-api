package com.openclassrooms.chatop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * A message sent by a user about a rental.
 */
@Getter
@Setter
@Entity
@Table(name = "MESSAGES")
public class Message extends BaseEntity {
    @Column(name = "rental_id")
    private Integer rentalId;

    @Column(name = "user_id")
    private Integer userId;

    private String message;
}
