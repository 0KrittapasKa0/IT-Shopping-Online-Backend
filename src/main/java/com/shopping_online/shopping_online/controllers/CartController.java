package com.shopping_online.shopping_online.controllers;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.entities.CartItem;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.entities.ProductImage;
import com.shopping_online.shopping_online.repositories.CartItemRepository;
import com.shopping_online.shopping_online.repositories.ProductImageRepository;
import com.shopping_online.shopping_online.repositories.ProductRepository;

@RestController
@RequestMapping("api/cart")
public class CartController {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addToCart(@RequestBody Map<String, Integer> requestBody,
            @RequestHeader("Authorization") String token) {
        Map<String, String> response = new HashMap<>();
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            int productId = requestBody.get("productId");

            // ✅ ตรวจสอบข้อมูลสินค้าจาก productId
            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                response.put("error", "ไม่พบสินค้าที่ระบุ");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            // ✅ ตรวจสอบรายการในตะกร้าที่มี status = 0 (รอชำระเงิน)
            CartItem existingCartItem = cartItemRepository
                    .findByBuyerIdAndProductIdAndStatus(userId, productId, 0)
                    .orElse(null); // เพิ่มเงื่อนไข status = 0

            int currentQuantityInCart = (existingCartItem != null) ? existingCartItem.getQuantity() : 0;
            int quantityToAdd = requestBody.getOrDefault("quantity", 1);
            int totalQuantityInCart = currentQuantityInCart + quantityToAdd;

            // ✅ ตรวจสอบว่าจำนวนสินค้าในสต็อกเพียงพอหรือไม่
            if (totalQuantityInCart > product.getQuantity()) {
                response.put("error", "จำนวนสินค้าในสต็อกไม่เพียงพอในการเพิ่มลงตะกร้า");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (existingCartItem != null) {
                // ✅ อัปเดตจำนวนสินค้าในตะกร้า ถ้ามีอยู่แล้ว (และ status = 0)
                existingCartItem.setQuantity(existingCartItem.getQuantity() + quantityToAdd);
                existingCartItem.setTotalAmount(existingCartItem.getPrice().multiply(
                        new BigDecimal(existingCartItem.getQuantity())));
                cartItemRepository.save(existingCartItem);
                response.put("message", "อัปเดตจำนวนสินค้าในตะกร้าเรียบร้อยแล้ว");
            } else {
                // ✅ เพิ่มสินค้าใหม่ในตะกร้า ถ้ายังไม่มีรายการที่รอชำระเงิน (status = 0)
                CartItem newCartItem = new CartItem();
                newCartItem.setProductId(productId);
                newCartItem.setBuyerId(userId);
                newCartItem.setQuantity(quantityToAdd);
                newCartItem.setPrice(product.getPrice());
                newCartItem.setTotalAmount(product.getPrice().multiply(new BigDecimal(quantityToAdd)));
                newCartItem.setStatus(0); // กำหนดให้สถานะเป็น "รอชำระเงิน"

                cartItemRepository.save(newCartItem);
                response.put("message", "เพิ่มสินค้าลงในตะกร้าเรียบร้อยแล้ว");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "เกิดข้อผิดพลาด: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/items")
    public ResponseEntity<List<Map<String, Object>>> getCartItems(@RequestHeader("Authorization") String token) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            List<CartItem> cartItems = cartItemRepository.findByBuyerId(userId);
            List<Integer> productIds = cartItems.stream()
                    .map(CartItem::getProductId)
                    .collect(Collectors.toList());

            List<Product> products = productRepository.findAllById(productIds);
            Map<Integer, Product> productMap = products.stream()
                    .collect(Collectors.toMap(Product::getProductId, p -> p));

            List<Map<String, Object>> items = cartItems.stream().map(item -> {
                Map<String, Object> itemData = new HashMap<>();
                Product product = productMap.get(item.getProductId());

                if (product != null) {
                    itemData.put("orderId", item.getOrderId());
                    itemData.put("productId", product.getProductId());
                    itemData.put("productName", product.getProductName());
                    itemData.put("price", item.getPrice());
                    itemData.put("quantity", item.getQuantity());
                    itemData.put("totalAmount", item.getTotalAmount());

                    // ดึง imageUrl โดยใช้ ProductId
                    List<ProductImage> productImages = productImageRepository.findByProductId(product.getProductId());
                    if (!productImages.isEmpty()) { // ตรวจสอบว่ามีรูปภาพหรือไม่
                        itemData.put("ImageUrl", productImages.get(0).getImageUrl()); // ใช้รูปแรก ถ้ามีหลายรูป
                    } else {
                        itemData.put("ImageUrl", null); // หรือใส่ค่า default image ถ้าไม่มีรูป
                    }

                } else {
                    itemData.put("error", "Product not found");
                }

                return itemData;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

        // ✅ เพิ่มจำนวนสินค้าในตะกร้า
        @PostMapping("/items/{itemId}/increase")
        public ResponseEntity<?> increaseItemQuantity(@PathVariable int itemId, @RequestHeader("Authorization") String token) {
            try {
                int userId = Integer.parseInt(JwtUtil.extractToken(token));
                CartItem cartItem = cartItemRepository.findById(itemId).orElse(null);
    
                if (cartItem == null || cartItem.getBuyerId() != userId) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ไม่พบรายการสินค้าในตะกร้า");
                }
    
                Product product = productRepository.findById(cartItem.getProductId()).orElse(null);
                if (product == null || cartItem.getQuantity() >= product.getQuantity()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("สินค้าในสต็อกไม่เพียงพอ");
                }
    
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                cartItem.setTotalAmount(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
                cartItemRepository.save(cartItem);
    
                return ResponseEntity.ok("เพิ่มจำนวนสินค้าเรียบร้อยแล้ว");
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("เกิดข้อผิดพลาด: " + e.getMessage());
            }
        }
    
        // ✅ ลดจำนวนสินค้าในตะกร้า
        @PostMapping("/items/{itemId}/decrease")
        public ResponseEntity<?> decreaseItemQuantity(@PathVariable int itemId, @RequestHeader("Authorization") String token) {
            try {
                int userId = Integer.parseInt(JwtUtil.extractToken(token));
                CartItem cartItem = cartItemRepository.findById(itemId).orElse(null);
    
                if (cartItem == null || cartItem.getBuyerId() != userId) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ไม่พบรายการสินค้าในตะกร้า");
                }
    
                if (cartItem.getQuantity() <= 1) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("ไม่สามารถลดจำนวนต่ำกว่า 1 ได้");
                }
    
                cartItem.setQuantity(cartItem.getQuantity() - 1);
                cartItem.setTotalAmount(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
                cartItemRepository.save(cartItem);
    
                return ResponseEntity.ok("ลดจำนวนสินค้าเรียบร้อยแล้ว");
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("เกิดข้อผิดพลาด: " + e.getMessage());
            }
        }
    
    // ✅ ลบสินค้าจากตะกร้าโดยใช้ orderId และตรวจสอบ userId
    @DeleteMapping("/items/{orderId}")
    public ResponseEntity<Map<String, String>> removeCartItem(
            @PathVariable Integer orderId,
            @RequestHeader("Authorization") String token) {

        Map<String, String> response = new HashMap<>();

        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            CartItem cartItem = cartItemRepository.findByOrderId(orderId).orElse(null);

            if (cartItem == null) {
                response.put("error", "ไม่พบรายการสินค้าในตะกร้า");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (cartItem.getBuyerId() != userId) {
                response.put("error", "คุณไม่มีสิทธิ์ลบสินค้านี้");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            cartItemRepository.delete(cartItem);
            response.put("message", "ลบสินค้าจากตะกร้าเรียบร้อยแล้ว");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "เกิดข้อผิดพลาด: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    }

