package com.shopping_online.shopping_online.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ReviewWithUserDTO {
    private int reviewId;
    private int userId;
    private String accountName;
    private int productId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public ReviewWithUserDTO(int reviewId, int userId, String accountName, int productId, int rating, String comment, LocalDateTime createdAt) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.accountName = accountName;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

}