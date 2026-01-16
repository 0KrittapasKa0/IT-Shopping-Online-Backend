package com.shopping_online.shopping_online.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shopping_online.shopping_online.entities.Review;
import com.shopping_online.shopping_online.repositories.OrderRepository;
import com.shopping_online.shopping_online.repositories.ReviewRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private OrderRepository orderRepository;

    // ตรวจสอบว่าผู้ใช้เคยซื้อสินค้านี้และซื้อสำเร็จ (SHIPPED) หรือไม่
    public boolean canReview(int userId, int productId) {
        // ต้องซื้อสำเร็จ (ผู้ขายจัดส่งแล้ว) ก่อนถึงจะรีวิวได้
        boolean hasCompletedPurchase = orderRepository.existsByBuyerIdAndProductIdAndShippingStatus(userId, productId,
                "SHIPPED");
        boolean hasReviewed = reviewRepository.existsByUserIdAndProductId(userId, productId);
        return hasCompletedPurchase && !hasReviewed;
    }

    // บันทึกรีวิว
    public Review submitReview(Review review) {
        review.setCreatedAt(LocalDateTime.now());
        return reviewRepository.save(review);
    }

    // ดึงรีวิวตามสินค้า
    public List<Review> getReviewsByProduct(int productId) {
        return reviewRepository.findByProductId(productId);
    }
}