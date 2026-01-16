package com.shopping_online.shopping_online.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shopping_online.shopping_online.entities.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    // JpaRepository already provides findAll() method
}
