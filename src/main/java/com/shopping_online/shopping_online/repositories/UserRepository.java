package com.shopping_online.shopping_online.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shopping_online.shopping_online.entities.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByUserId(int userId);

    boolean existsByUserId(int userId);

    // ค้นหา users ตามสถานะ isVerifiedSeller
    java.util.List<User> findByIsVerifiedSeller(int status);
}