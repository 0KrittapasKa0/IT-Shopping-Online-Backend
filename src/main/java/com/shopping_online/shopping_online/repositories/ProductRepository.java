package com.shopping_online.shopping_online.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shopping_online.shopping_online.dto.ProductDetailsDTO;
import com.shopping_online.shopping_online.dto.ProductWithSellerDTO;
import com.shopping_online.shopping_online.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

        Optional<Product> findByProductId(int productId);

        List<Product> findAllBySellerId(int sellerId);

        List<Product> findBySellerId(int sellerId);

        @Query("SELECT new com.shopping_online.shopping_online.dto.ProductWithSellerDTO(" +
                        "p.productId, p.categoryId, p.productName, p.dateCreated, p.quantity, p.price, p.description, p.type, p.status, "
                        +
                        "s.firstName, s.lastName, pi.imageUrl, " +
                        "COALESCE((SELECT AVG(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0), "
                        +
                        "COALESCE((SELECT COUNT(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0)) "
                        +
                        "FROM Product p " +
                        "JOIN Seller s ON p.sellerId = s.sellerId " +
                        "JOIN ProductImage pi ON p.productId = pi.productId AND pi.imageOrder = 1 " +
                        "WHERE p.productName LIKE %:query% AND p.quantity > 0 AND p.status = 1 " +
                        "GROUP BY p.productId, p.categoryId, s.firstName, s.lastName, pi.imageUrl")
        List<ProductWithSellerDTO> searchProductsByName(String query);

        @Query("SELECT new com.shopping_online.shopping_online.dto.ProductWithSellerDTO(" +
                        "p.productId, p.categoryId, p.productName, p.dateCreated, p.quantity, p.price, p.description, p.type, p.status, "
                        +
                        "s.firstName, s.lastName, pi.imageUrl, " +
                        "COALESCE((SELECT AVG(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0), "
                        +
                        "COALESCE((SELECT COUNT(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0)) "
                        +
                        "FROM Product p " +
                        "JOIN Seller s ON p.sellerId = s.sellerId " +
                        "JOIN ProductImage pi ON p.productId = pi.productId AND pi.imageOrder = 1 " +
                        "WHERE p.quantity > 0 AND p.status = 1 " +
                        "GROUP BY p.productId, p.categoryId, s.firstName, s.lastName, pi.imageUrl")
        List<ProductWithSellerDTO> findAllProductsWithSeller();

        @Query("SELECT new com.shopping_online.shopping_online.dto.ProductWithSellerDTO(" +
                        "p.productId, p.categoryId, p.productName, p.dateCreated, p.quantity, p.price, p.description, p.type, p.status, "
                        +
                        "s.firstName, s.lastName, pi.imageUrl, " +
                        "COALESCE((SELECT AVG(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0), "
                        +
                        "COALESCE((SELECT COUNT(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0)) "
                        +
                        "FROM Product p " +
                        "JOIN Seller s ON p.sellerId = s.sellerId " +
                        "JOIN ProductImage pi ON p.productId = pi.productId AND pi.imageOrder = 1 " +
                        "WHERE p.categoryId = :categoryId AND p.quantity > 0 AND p.status = 1 " +
                        "GROUP BY p.productId, p.categoryId, s.firstName, s.lastName, pi.imageUrl")
        List<ProductWithSellerDTO> findRecommendedProductsByCategoryId(int categoryId);

        @Query("SELECT new com.shopping_online.shopping_online.dto.ProductDetailsDTO(" +
                        "p.productId, p.categoryId, s.sellerId, p.productName, p.quantity, p.price, p.description, p.type, "
                        +
                        "s.firstName, s.lastName, s.shopName, " +
                        "COALESCE((SELECT AVG(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0), "
                        +
                        "COALESCE((SELECT COUNT(r.rating) FROM Review r JOIN Product pr ON r.productId = pr.productId WHERE pr.sellerId = s.sellerId), 0)) "
                        +
                        "FROM Product p " +
                        "JOIN Seller s ON p.sellerId = s.sellerId " +
                        "WHERE p.productId = :productId")
        ProductDetailsDTO findProductDetailByProductId(int productId);
}