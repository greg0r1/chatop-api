package com.openclassrooms.chatop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * A registered user.
 */
@Getter
@Setter
@Entity
@Table(name = "USERS")
public class User extends BaseEntity {
    @Column(unique = true)
    private String email;

    private String name;

    private String password;
}
