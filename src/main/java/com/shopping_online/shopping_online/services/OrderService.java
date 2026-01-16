package com.shopping_online.shopping_online.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.OrderHistoryDTO;
import com.shopping_online.shopping_online.entities.CartItem;
import com.shopping_online.shopping_online.entities.Orders;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.CartItemRepository;
import com.shopping_online.shopping_online.repositories.OrderRepository;
import com.shopping_online.shopping_online.repositories.ProductImageRepository;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import com.shopping_online.shopping_online.repositories.UserRepository;

@Service
public class OrderService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    public List<OrderHistoryDTO> getOrderHistoryByUserId(int userId) {
        List<Orders> orders = orderRepository.findByBuyerId(userId);
        return orders.stream()
                .map(order -> new OrderHistoryDTO(order, productRepository, productImageRepository))
                .collect(Collectors.toList());
    }

    public OrderHistoryDTO getOrderById(int orderId, int userId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getBuyerId() != userId) {
            throw new RuntimeException("Access denied");
        }

        return new OrderHistoryDTO(order, productRepository, productImageRepository);
    }

    public List<OrderHistoryDTO> getSellerOrders(int sellerId) {
        List<Product> products = productRepository.findBySellerId(sellerId);
        List<Integer> productIds = products.stream().map(Product::getProductId).collect(Collectors.toList());

        List<Orders> orders = orderRepository.findByProductIdIn(productIds);

        return orders.stream()
                .map(order -> new OrderHistoryDTO(order, productRepository, productImageRepository))
                .collect(Collectors.toList());
    }

    @Transactional
    public void processOrder(String token, List<CartItem> cartItems) {
        int userId = Integer.parseInt(JwtUtil.extractToken(token));
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

            // ตรวจสอบจำนวนสินค้า
            if (product.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("สินค้า " + product.getProductName() + " คงเหลือไม่เพียงพอ");
            }

            // ลดจำนวนสินค้า
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            // บันทึกคำสั่งซื้อใหม่
            Orders order = new Orders();
            order.setBuyerId(userId);
            order.setOrderDate(LocalDateTime.now());
            order.setProductId(item.getProductId());
            order.setQuantity(item.getQuantity());
            order.setTotalAmount(item.getTotalAmount());
            order.setShippingStatus("PENDING_SHIPMENT"); // รอผู้ขายจัดส่ง
            orderRepository.save(order);

            // อัปเดตสถานะสินค้าในตะกร้าเป็น "ชำระเงินแล้ว" (1)
            item.setStatus(1);
            cartItemRepository.save(item);
        }
    }

    /**
     * ผู้ขายกดจัดส่งสินค้า
     */
    @Transactional
    public void markAsShipped(int orderId, int sellerId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // ตรวจสอบว่า order นี้เป็นของสินค้าที่ผู้ขายขายหรือไม่
        Product product = productRepository.findById(order.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getSellerId() != sellerId) {
            throw new RuntimeException("Access denied: This order does not belong to your products");
        }

        order.setShippingStatus("SHIPPED");
        orderRepository.save(order);
    }
}
