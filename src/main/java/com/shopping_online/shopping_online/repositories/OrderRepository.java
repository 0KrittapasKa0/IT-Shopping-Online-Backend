package com.shopping_online.shopping_online.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shopping_online.shopping_online.entities.Orders;

public interface OrderRepository extends JpaRepository<Orders, Integer> {
    List<Orders> findByBuyerId(int buyerId);

    // Find orders for a list of product Ids (for seller)
    List<Orders> findByProductIdIn(List<Integer> productIds);

    // ตรวจสอบว่าผู้ใช้ (buyerId) เคยซื้อสินค้านั้น (productId) หรือไม่
    boolean existsByBuyerIdAndProductId(int buyerId, int productId);

    // ตรวจสอบว่าผู้ใช้ซื้อสินค้าและผู้ขายจัดส่งสำเร็จแล้วหรือไม่
    boolean existsByBuyerIdAndProductIdAndShippingStatus(int buyerId, int productId, String shippingStatus);
}
