package com.shopping_online.shopping_online.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.shopping_online.shopping_online.entities.UserProductView;

@Repository
public interface UserProductViewRepository extends JpaRepository<UserProductView, Long> {

    // ตรวจสอบว่าผู้ใช้เคยดูสินค้านี้ใน 1 ชั่วโมงล่าสุดหรือไม่ (ป้องกันบันทึกซ้ำ)
    boolean existsByUserIdAndProductIdAndViewedAtAfter(int userId, int productId, LocalDateTime after);

    // หา Top Categories ที่ผู้ใช้ดูบ่อยที่สุดใน 30 วันล่าสุด
    @Query(value = "SELECT category_id FROM user_product_view " +
            "WHERE user_id = :userId AND viewed_at > :since " +
            "GROUP BY category_id " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT :limit", nativeQuery = true)
    List<Integer> findTopCategoriesByUserId(
            @Param("userId") int userId,
            @Param("since") LocalDateTime since,
            @Param("limit") int limit);

    // หาสินค้าที่ผู้ใช้ดูล่าสุด (เพื่อไม่แนะนำซ้ำ)
    @Query(value = "SELECT DISTINCT product_id FROM user_product_view " +
            "WHERE user_id = :userId " +
            "ORDER BY viewed_at DESC " +
            "LIMIT :limit", nativeQuery = true)
    List<Integer> findRecentlyViewedProductIds(
            @Param("userId") int userId,
            @Param("limit") int limit);

    // นับจำนวนครั้งที่ดูในแต่ละหมวดหมู่
    @Query(value = "SELECT category_id, COUNT(*) as view_count FROM user_product_view " +
            "WHERE user_id = :userId AND viewed_at > :since " +
            "GROUP BY category_id " +
            "ORDER BY view_count DESC", nativeQuery = true)
    List<Object[]> getCategoryViewCounts(
            @Param("userId") int userId,
            @Param("since") LocalDateTime since);
}
