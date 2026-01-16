package com.shopping_online.shopping_online.controllers;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.ReviewResponseDTO;
import com.shopping_online.shopping_online.entities.Review;
import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.services.ReviewService;
import com.shopping_online.shopping_online.services.UserService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;

    @GetMapping("/can-review")
    public boolean canReview(@RequestHeader("Authorization") String token, @RequestParam int productId) {
        int userId = Integer.parseInt(JwtUtil.extractToken(token));
        return reviewService.canReview(userId, productId);
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitReview(@RequestHeader("Authorization") String token,
            @RequestBody ReviewRequest reviewRequest) {
        int userId = Integer.parseInt(JwtUtil.extractToken(token));

        if (!reviewService.canReview(userId, reviewRequest.getProductId())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "คุณไม่สามารถรีวิวสินค้านี้ได้ (อาจเคยรีวิวแล้วหรือยังไม่ได้ซื้อสินค้านี้)");
            return ResponseEntity.badRequest().body(error);
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setProductId(reviewRequest.getProductId());
        review.setRating(reviewRequest.getRating());
        review.setComment(reviewRequest.getComment());

        Review savedReview = reviewService.submitReview(review);
        return ResponseEntity.ok(savedReview);
    }

    @GetMapping("/product/{productId}")
    public List<ReviewResponseDTO> getProductReviews(@PathVariable int productId) {
        List<Review> reviews = reviewService.getReviewsByProduct(productId);
        return reviews.stream().map(review -> {
            User user = userService.getUserById(review.getUserId());
            return new ReviewResponseDTO(review, user.getAccountName());
        }).collect(Collectors.toList());
    }

    public static class ReviewRequest {
        private int productId;
        private int rating;
        private String comment;

        // Getters and Setters
        public int getProductId() {
            return productId;
        }

        public void setProductId(int productId) {
            this.productId = productId;
        }

        public int getRating() {
            return rating;
        }

        public void setRating(int rating) {
            this.rating = rating;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
    }
}