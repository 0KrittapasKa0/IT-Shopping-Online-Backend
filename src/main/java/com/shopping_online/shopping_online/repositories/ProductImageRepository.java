package com.shopping_online.shopping_online.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopping_online.shopping_online.entities.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Integer> {
    List<ProductImage> findByProductId(int productId);
    List<ProductImage> findByProductIdOrderByImageOrderAsc(int productId);
}