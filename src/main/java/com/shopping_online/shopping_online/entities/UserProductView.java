package com.shopping_online.shopping_online.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "user_product_view", indexes = {
        @Index(name = "idx_user_category", columnList = "userId, categoryId"),
        @Index(name = "idx_user_viewed", columnList = "userId, viewedAt")
})
public class UserProductView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long viewId;

    @Column(nullable = false)
    private int userId;

    @Column(nullable = false)
    private int productId;

    @Column(nullable = false)
    private int categoryId;

    @Column(nullable = false)
    private LocalDateTime viewedAt;

    // Constructor for easy creation
    public UserProductView() {
        this.viewedAt = LocalDateTime.now();
    }

    public UserProductView(int userId, int productId, int categoryId) {
        this.userId = userId;
        this.productId = productId;
        this.categoryId = categoryId;
        this.viewedAt = LocalDateTime.now();
    }
}
