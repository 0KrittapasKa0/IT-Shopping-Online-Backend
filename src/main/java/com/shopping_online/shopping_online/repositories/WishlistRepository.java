package com.shopping_online.shopping_online.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.shopping_online.shopping_online.entities.Wishlist;

public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {
    List<Wishlist> findByUserId(int userId);

    boolean existsByUserIdAndProductId(int userId, int productId);

    Optional<Wishlist> findByUserIdAndProductId(int userId, int productId);

    @Transactional
    void deleteByUserIdAndProductId(int userId, int productId);
}
