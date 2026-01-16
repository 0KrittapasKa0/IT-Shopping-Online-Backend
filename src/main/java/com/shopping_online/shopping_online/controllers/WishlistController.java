package com.shopping_online.shopping_online.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.entities.Wishlist;
import com.shopping_online.shopping_online.repositories.ProductImageRepository;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import com.shopping_online.shopping_online.repositories.WishlistRepository;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    /**
     * เพิ่มสินค้าลงรายการถูกใจ
     */
    @PostMapping("/{productId}")
    public ResponseEntity<?> addToWishlist(
            @RequestHeader("Authorization") String token,
            @PathVariable int productId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            // ตรวจสอบว่าถูกใจแล้วหรือยัง
            if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
                return ResponseEntity.badRequest().body(Map.of("error", "สินค้านี้อยู่ในรายการถูกใจแล้ว"));
            }

            Wishlist wishlist = new Wishlist();
            wishlist.setUserId(userId);
            wishlist.setProductId(productId);
            wishlist.setCreatedAt(LocalDateTime.now());
            wishlistRepository.save(wishlist);

            return ResponseEntity.ok(Map.of("message", "เพิ่มลงรายการถูกใจแล้ว"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * ลบสินค้าออกจากรายการถูกใจ
     */
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromWishlist(
            @RequestHeader("Authorization") String token,
            @PathVariable int productId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            wishlistRepository.deleteByUserIdAndProductId(userId, productId);
            return ResponseEntity.ok(Map.of("message", "ลบออกจากรายการถูกใจแล้ว"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * ดึงรายการสินค้าที่ถูกใจทั้งหมด
     */
    @GetMapping
    public ResponseEntity<?> getWishlist(@RequestHeader("Authorization") String token) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            List<Wishlist> wishlistItems = wishlistRepository.findByUserId(userId);

            List<Map<String, Object>> result = wishlistItems.stream().map(item -> {
                Product product = productRepository.findById(item.getProductId()).orElse(null);
                if (product == null)
                    return null;

                String imageUrl = productImageRepository.findByProductIdOrderByImageOrderAsc(item.getProductId())
                        .stream().findFirst().map(img -> img.getImageUrl()).orElse("");

                java.util.HashMap<String, Object> map = new java.util.HashMap<>();
                map.put("wishlistId", item.getWishlistId());
                map.put("productId", product.getProductId());
                map.put("productName", product.getProductName());
                map.put("price", product.getPrice());
                map.put("imageUrl", imageUrl);
                map.put("createdAt", item.getCreatedAt());
                return map;
            }).filter(item -> item != null).collect(Collectors.toList());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * เช็คว่าสินค้านี้อยู่ในรายการถูกใจหรือไม่
     */
    @GetMapping("/check/{productId}")
    public ResponseEntity<?> checkWishlist(
            @RequestHeader("Authorization") String token,
            @PathVariable int productId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            boolean isInWishlist = wishlistRepository.existsByUserIdAndProductId(userId, productId);
            return ResponseEntity.ok(Map.of("isInWishlist", isInWishlist));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("isInWishlist", false));
        }
    }
}
