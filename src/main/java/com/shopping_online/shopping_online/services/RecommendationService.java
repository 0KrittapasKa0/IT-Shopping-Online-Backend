package com.shopping_online.shopping_online.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shopping_online.shopping_online.dto.ProductWithSellerDTO;
import com.shopping_online.shopping_online.entities.UserProductView;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import com.shopping_online.shopping_online.repositories.UserProductViewRepository;

@Service
public class RecommendationService {

    @Autowired
    private UserProductViewRepository userProductViewRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * บันทึกการดูสินค้าของผู้ใช้
     * จะไม่บันทึกซ้ำถ้าดูสินค้าเดิมภายใน 1 ชั่วโมง
     */
    public boolean trackProductView(int userId, int productId, int categoryId) {
        // ตรวจสอบว่าเพิ่งดูสินค้านี้ไปหรือยัง (ภายใน 1 ชั่วโมง)
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        boolean recentlyViewed = userProductViewRepository
                .existsByUserIdAndProductIdAndViewedAtAfter(userId, productId, oneHourAgo);

        if (recentlyViewed) {
            return false; // ไม่บันทึกซ้ำ
        }

        // บันทึกการดูสินค้าใหม่
        UserProductView view = new UserProductView(userId, productId, categoryId);
        userProductViewRepository.save(view);
        return true;
    }

    /**
     * ดึงสินค้าแนะนำสำหรับผู้ใช้
     * Logic:
     * 1. หาหมวดหมู่ที่ผู้ใช้ดูบ่อยที่สุดใน 30 วัน
     * 2. ดึงสินค้าจากหมวดหมู่เหล่านั้น
     * 3. ไม่รวมสินค้าที่ดูไปแล้วล่าสุด 20 ชิ้น
     * 4. สุ่มเรียงลำดับเพื่อความหลากหลาย
     */
    public List<ProductWithSellerDTO> getRecommendationsForUser(int userId, int limit) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        // หา Top 3 หมวดหมู่ที่ดูบ่อย
        List<Integer> topCategories = userProductViewRepository
                .findTopCategoriesByUserId(userId, thirtyDaysAgo, 3);

        if (topCategories.isEmpty()) {
            // ถ้าไม่มีประวัติ ส่งคืนสินค้ายอดนิยมทั่วไป
            return getDefaultRecommendations(limit);
        }

        // หาสินค้าที่ดูไปแล้วล่าสุด 20 ชิ้น
        List<Integer> recentlyViewedIds = userProductViewRepository
                .findRecentlyViewedProductIds(userId, 20);

        // ดึงสินค้าจากหมวดหมู่ที่ชอบ
        List<ProductWithSellerDTO> recommendations = new ArrayList<>();

        for (Integer categoryId : topCategories) {
            List<ProductWithSellerDTO> categoryProducts = productRepository
                    .findRecommendedProductsByCategoryId(categoryId);

            // กรองสินค้าที่ดูไปแล้ว
            List<ProductWithSellerDTO> filtered = categoryProducts.stream()
                    .filter(p -> !recentlyViewedIds.contains(p.getProductId()))
                    .collect(Collectors.toList());

            recommendations.addAll(filtered);
        }

        // สุ่มเรียงลำดับเพื่อความหลากหลาย
        Collections.shuffle(recommendations);

        // จำกัดจำนวน
        if (recommendations.size() > limit) {
            recommendations = recommendations.subList(0, limit);
        }

        // ถ้าสินค้าไม่พอ เติมด้วยสินค้าทั่วไป
        if (recommendations.size() < limit) {
            List<ProductWithSellerDTO> additional = getDefaultRecommendations(limit - recommendations.size());
            recommendations.addAll(additional);
        }

        return recommendations;
    }

    /**
     * ดึงสินค้าแนะนำเริ่มต้น (สำหรับผู้ใช้ใหม่หรือไม่มีประวัติ)
     */
    public List<ProductWithSellerDTO> getDefaultRecommendations(int limit) {
        List<ProductWithSellerDTO> allProducts = productRepository.findAllProductsWithSeller();
        Collections.shuffle(allProducts);

        if (allProducts.size() > limit) {
            return allProducts.subList(0, limit);
        }
        return allProducts;
    }

    /**
     * ดึงสถิติการดูของผู้ใช้ (สำหรับ debug/analytics)
     */
    public List<Object[]> getUserViewStats(int userId) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return userProductViewRepository.getCategoryViewCounts(userId, thirtyDaysAgo);
    }
}
