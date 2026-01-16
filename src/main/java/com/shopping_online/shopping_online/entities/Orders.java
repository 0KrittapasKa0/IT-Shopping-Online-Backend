package com.shopping_online.shopping_online.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int orderId;
    private int buyerId;
    private int productId;
    private int quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private LocalDateTime orderDate;
    private String status;
    private String paymentMethod;
    private String shippingStatus; // PENDING_SHIPMENT, SHIPPED
}
