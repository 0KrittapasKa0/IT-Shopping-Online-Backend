package com.shopping_online.shopping_online.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDetailsDTO {
    private int productId;
    private int categoryId;
    private int sellerId;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private String description;
    private int type;
    private String firstName;
    private String lastName;
    private String shopName;
    private double sellerRating;
    private long reviewCount;

    public ProductDetailsDTO(int productId, int categoryId, int sellerId, String productName, int quantity,
            BigDecimal price, String description, int type, String firstName, String lastName, String shopName,
            double sellerRating, long reviewCount) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.sellerId = sellerId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.description = description;
        this.type = type;
        this.firstName = firstName;
        this.lastName = lastName;
        this.shopName = shopName;
        this.sellerRating = sellerRating;
        this.reviewCount = reviewCount;
    }
}