package com.shopping_online.shopping_online.dto;

import java.time.LocalDateTime;

import com.shopping_online.shopping_online.entities.Review;

import lombok.Data;

@Data
public class ReviewResponseDTO {
    private int reviewId;
    private int userId;
    private int productId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
    private String accountName;

    public ReviewResponseDTO(Review review, String accountName) {
        this.reviewId = review.getReviewId();
        this.userId = review.getUserId();
        this.productId = review.getProductId();
        this.rating = review.getRating();
        this.comment = review.getComment();
        this.createdAt = review.getCreatedAt();
        this.accountName = accountName;
    }
}