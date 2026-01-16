package com.shopping_online.shopping_online.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.Data;

@Data
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int productId;
    private int sellerId;
    private int categoryId;
    private String productName;
    private LocalDateTime dateCreated;
    private int quantity;
    private BigDecimal price;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;
    private int type;
    private int status;
}
