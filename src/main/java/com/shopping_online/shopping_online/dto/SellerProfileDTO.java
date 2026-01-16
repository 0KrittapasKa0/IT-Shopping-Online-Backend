package com.shopping_online.shopping_online.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SellerProfileDTO {
    private int sellerId;
    private String shopName;
    private int productCount;
    private double rating;
    private long reviewCount;
}
