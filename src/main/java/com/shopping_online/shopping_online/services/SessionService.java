package com.shopping_online.shopping_online.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.UserRepository;

@Service
public class SessionService {

    @Autowired
    private UserRepository usersRepository;

    public User checkSession(String token) {
        // ตรวจสอบว่า token ถูกต้องหรือไม่
        if (JwtUtil.validateToken(token)) {
            // ดึง id จาก token
            String id = JwtUtil.extractToken(token);

            // ค้นหา user จาก id
            User user = usersRepository.findById(Integer.parseInt(id))
                    .orElseThrow(() -> new RuntimeException("User not found!"));

            return user;
        } else {
            throw new RuntimeException("Invalid token!");
        }
    }
}