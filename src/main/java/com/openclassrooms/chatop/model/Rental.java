package com.openclassrooms.chatop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "RENTALS")
public class Rental extends BaseEntity {
    private String name;

    private BigDecimal surface;

    private BigDecimal price;

    @Column(name = "picture")
    private String pictureUrl;

    private String description;

    @Column(name = "owner_id", nullable = false)
    private int ownerId;
}
