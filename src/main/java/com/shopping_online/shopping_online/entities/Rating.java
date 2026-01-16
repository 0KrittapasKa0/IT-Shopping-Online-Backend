package com.shopping_online.shopping_online.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int ratingId;
    private int sellerId;
    private int buyerId;
    private int orderId;;
    private int rating;
    private String comment;	
    private LocalDateTime ratingDate;
}
