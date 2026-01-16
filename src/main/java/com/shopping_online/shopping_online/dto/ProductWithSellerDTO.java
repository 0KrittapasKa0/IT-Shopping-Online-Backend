package com.shopping_online.shopping_online.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductWithSellerDTO {
    private int productId;
    private int categoryId;
    private String productName;
    private LocalDateTime dateCreated;
    private int quantity;
    private BigDecimal price;
    private String description;
    private int type;
    private int status;
    private String sellerFirstName;
    private String sellerLastName;
    private String imageUrl;
    private double rating;
    private long reviewCount;

    public ProductWithSellerDTO(int productId, int categoryId, String productName, LocalDateTime dateCreated,
            int quantity, BigDecimal price, String description, int type, int status, String sellerFirstName,
            String sellerLastName, String imageUrl, double rating, long reviewCount) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.productName = productName;
        this.dateCreated = dateCreated;
        this.quantity = quantity;
        this.price = price;
        this.description = description;
        this.type = type;
        this.status = status;
        this.sellerFirstName = sellerFirstName;
        this.sellerLastName = sellerLastName;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.reviewCount = reviewCount;
    }
}