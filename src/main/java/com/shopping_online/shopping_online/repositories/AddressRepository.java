package com.shopping_online.shopping_online.repositories;

import com.shopping_online.shopping_online.entities.Addresse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Addresse, Integer> {
    List<Addresse> findByUserId(int userId);
}
