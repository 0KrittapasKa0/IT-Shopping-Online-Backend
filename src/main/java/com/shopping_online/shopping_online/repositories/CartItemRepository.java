package com.shopping_online.shopping_online.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopping_online.shopping_online.entities.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    List<CartItem> findByBuyerId(int buyerId);

    Optional<CartItem> findByBuyerIdAndProductIdAndStatus(int buyerId, int productId, int status);

    Optional<CartItem> findByOrderIdAndBuyerId(int orderId, int buyerId);

    Optional<CartItem> findByOrderId(int orderId);
}