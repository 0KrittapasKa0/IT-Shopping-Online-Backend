package com.shopping_online.shopping_online.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.OrderHistoryDTO;
import com.shopping_online.shopping_online.entities.CartItem;
import com.shopping_online.shopping_online.services.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestHeader("Authorization") String token,
            @RequestBody List<CartItem> cartItems) {
        System.out.println("checkout");
        try {
            orderService.processOrder(token, cartItems);
            return ResponseEntity.ok("ชำระเงินสำเร็จ!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("เกิดข้อผิดพลาดในการชำระเงิน");
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<OrderHistoryDTO>> getOrderHistory(@RequestHeader("Authorization") String token) {
        int userId = Integer.parseInt(JwtUtil.extractToken(token));
        List<OrderHistoryDTO> orderHistory = orderService.getOrderHistoryByUserId(userId);
        return ResponseEntity.ok(orderHistory);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderDetails(@RequestHeader("Authorization") String token, @PathVariable int orderId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            OrderHistoryDTO order = orderService.getOrderById(orderId, userId);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/seller/orders")
    public ResponseEntity<?> getSellerOrders(@RequestHeader("Authorization") String token) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            List<OrderHistoryDTO> orders = orderService.getSellerOrders(userId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * ผู้ขายกดจัดส่งสินค้า
     * PUT /api/orders/{orderId}/ship
     */
    @PutMapping("/{orderId}/ship")
    public ResponseEntity<?> markAsShipped(@RequestHeader("Authorization") String token, @PathVariable int orderId) {
        try {
            int sellerId = Integer.parseInt(JwtUtil.extractToken(token));
            orderService.markAsShipped(orderId, sellerId);
            return ResponseEntity.ok(Map.of("message", "จัดส่งสินค้าสำเร็จ", "orderId", orderId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }
}
