package com.shopping_online.shopping_online.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shopping_online.shopping_online.dto.ReviewWithUserDTO;
import com.shopping_online.shopping_online.entities.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByProductId(int productId);

    boolean existsByUserIdAndProductId(int userId, int productId);

    @Query("SELECT new com.shopping_online.shopping_online.dto.ReviewWithUserDTO(" +
            "r.reviewId, r.userId, u.accountName, r.productId, r.rating, r.comment, r.createdAt) " +
            "FROM Review r " +
            "JOIN User u ON r.userId = u.userId " +
            "WHERE r.productId = :productId")
    List<ReviewWithUserDTO> findReviewsWithUserByProductId(int productId);
}
