package com.shopping_online.shopping_online.controllers;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.ProductWithSellerDTO;
import com.shopping_online.shopping_online.entities.Favorite;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.repositories.FavoriteRepository;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * เพิ่มสินค้าลง Favorites
     * POST /api/favorites/{productId}
     */
    @PostMapping("/{productId}")
    public ResponseEntity<?> addFavorite(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer productId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            // ตรวจสอบว่าเคยถูกใจแล้วหรือยัง
            if (favoriteRepository.existsByUserIdAndProductId(userId, productId)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "สินค้านี้ถูกใจแล้ว");
                response.put("isFavorite", true);
                return ResponseEntity.ok(response);
            }

            // เพิ่มลง favorites
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setProductId(productId);
            favoriteRepository.save(favorite);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "เพิ่มลงรายการถูกใจแล้ว");
            response.put("isFavorite", true);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ลบสินค้าออกจาก Favorites
     * DELETE /api/favorites/{productId}
     */
    @DeleteMapping("/{productId}")
    @Transactional
    public ResponseEntity<?> removeFavorite(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer productId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            favoriteRepository.deleteByUserIdAndProductId(userId, productId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "ลบออกจากรายการถูกใจแล้ว");
            response.put("isFavorite", false);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ตรวจสอบว่าสินค้านี้ถูกใจหรือยัง
     * GET /api/favorites/check/{productId}
     */
    @GetMapping("/check/{productId}")
    public ResponseEntity<?> checkFavorite(
            @RequestHeader("Authorization") String token,
            @PathVariable Integer productId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            boolean isFavorite = favoriteRepository.existsByUserIdAndProductId(userId, productId);

            Map<String, Object> response = new HashMap<>();
            response.put("isFavorite", isFavorite);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("isFavorite", false);
            return ResponseEntity.ok(response);
        }
    }

    /**
     * ดึงรายการสินค้าที่ถูกใจทั้งหมด
     * GET /api/favorites
     */
    @GetMapping
    public ResponseEntity<?> getFavorites(@RequestHeader("Authorization") String token) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));

            List<Favorite> favorites = favoriteRepository.findByUserId(userId);
            List<Integer> productIds = favorites.stream()
                    .map(Favorite::getProductId)
                    .collect(Collectors.toList());

            // ดึงสินค้าพร้อม seller info
            List<ProductWithSellerDTO> allProducts = productRepository.findAllProductsWithSeller();
            List<ProductWithSellerDTO> favoriteProducts = allProducts.stream()
                    .filter(p -> productIds.contains(p.getProductId()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(favoriteProducts);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
