package com.shopping_online.shopping_online.dto;

import com.shopping_online.shopping_online.entities.Orders;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.entities.ProductImage;
import com.shopping_online.shopping_online.repositories.ProductImageRepository;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderHistoryDTO {
    private int orderId;
    private int productId;
    private int buyerId;
    private String productName;
    private int quantity;
    private BigDecimal totalAmount;
    private String productImage;
    private LocalDateTime orderDate;
    private String shippingStatus;

    public OrderHistoryDTO(Orders order, ProductRepository productRepository,
            ProductImageRepository productImageRepository) {
        this.orderId = order.getOrderId();
        this.productId = order.getProductId();
        this.buyerId = order.getBuyerId();
        this.quantity = order.getQuantity();
        this.totalAmount = order.getTotalAmount();
        this.orderDate = order.getOrderDate();
        this.shippingStatus = order.getShippingStatus();

        // Fetch product details
        Product product = productRepository.findById(order.getProductId()).orElse(null);
        if (product != null) {
            this.productName = product.getProductName();
        } else {
            this.productName = "Unknown Product";
        }

        // Fetch product image
        ProductImage image = productImageRepository.findByProductIdOrderByImageOrderAsc(order.getProductId()).stream()
                .findFirst().orElse(null);
        if (image != null) {
            this.productImage = image.getImageUrl();
        } else {
            this.productImage = ""; // Default image URL or placeholder
        }
    }
}