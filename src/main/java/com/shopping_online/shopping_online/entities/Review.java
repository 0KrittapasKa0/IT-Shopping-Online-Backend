    package com.shopping_online.shopping_online.entities;

    import jakarta.persistence.*;
    import lombok.Data;
    import java.time.LocalDateTime;

    @Data
    @Entity
    public class Review {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private int reviewId;

        private int userId;
        private int productId;
        private int rating;

        @Column(columnDefinition = "TEXT")
        private String comment;

        private LocalDateTime createdAt;
    }
