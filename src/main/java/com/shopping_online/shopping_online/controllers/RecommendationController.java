package com.shopping_online.shopping_online.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.ProductWithSellerDTO;
import com.shopping_online.shopping_online.services.RecommendationService;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    /**
     * บันทึกการดูสินค้า
     * POST /api/recommendations/track-view
     * Body: { "productId": 123, "categoryId": 1 }
     */
    @PostMapping("/track-view")
    public ResponseEntity<Map<String, Object>> trackProductView(
            @RequestBody Map<String, Integer> requestBody,
            @RequestHeader("Authorization") String token) {

        Map<String, Object> response = new HashMap<>();

        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            int productId = requestBody.get("productId");
            int categoryId = requestBody.get("categoryId");

            boolean tracked = recommendationService.trackProductView(userId, productId, categoryId);

            response.put("success", true);
            response.put("tracked", tracked);
            response.put("message", tracked ? "บันทึกการดูสินค้าสำเร็จ" : "เพิ่งดูสินค้านี้ไปแล้ว");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "เกิดข้อผิดพลาด: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * ดึงสินค้าแนะนำสำหรับผู้ใช้
     * GET /api/recommendations/for-you?limit=10
     */
    @GetMapping("/for-you")
    public ResponseEntity<List<ProductWithSellerDTO>> getRecommendationsForUser(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "10") int limit) {

        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            List<ProductWithSellerDTO> recommendations = recommendationService
                    .getRecommendationsForUser(userId, limit);

            return ResponseEntity.ok(recommendations);

        } catch (Exception e) {
            // Log error และ fallback ไปใช้ default recommendations
            System.err.println("Error getting recommendations for user: " + e.getMessage());
            e.printStackTrace();
            try {
                // Fallback: ใช้ popular/default recommendations แทน
                List<ProductWithSellerDTO> fallback = recommendationService.getDefaultRecommendations(limit);
                return ResponseEntity.ok(fallback);
            } catch (Exception fallbackError) {
                System.err.println("Fallback also failed: " + fallbackError.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
    }

    /**
     * ดึงสินค้าแนะนำสำหรับผู้ที่ไม่ได้ login (Guest)
     * GET /api/recommendations/popular?limit=10
     */
    @GetMapping("/popular")
    public ResponseEntity<List<ProductWithSellerDTO>> getPopularProducts(
            @RequestParam(defaultValue = "10") int limit) {

        try {
            List<ProductWithSellerDTO> products = recommendationService
                    .getDefaultRecommendations(limit);

            return ResponseEntity.ok(products);

        } catch (Exception e) {
            System.err.println("Error getting popular products: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * ดึงสถิติการดูของผู้ใช้ (สำหรับ debug)
     * GET /api/recommendations/my-stats
     */
    @GetMapping("/my-stats")
    public ResponseEntity<Map<String, Object>> getMyViewStats(
            @RequestHeader("Authorization") String token) {

        Map<String, Object> response = new HashMap<>();

        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            List<Object[]> stats = recommendationService.getUserViewStats(userId);

            response.put("userId", userId);
            response.put("categoryStats", stats);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
