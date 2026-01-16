package com.shopping_online.shopping_online.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopping_online.shopping_online.entities.Seller;

public interface SellerRepository extends JpaRepository<Seller, Integer> {
}
