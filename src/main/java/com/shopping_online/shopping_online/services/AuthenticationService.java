package com.shopping_online.shopping_online.services;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.UserRepository;

@Service
public class AuthenticationService {

    @Autowired
    private UserRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String loginUser(Map<String, String> requestData) {
        String email = requestData.get("email");
        String password = requestData.get("password");

        User user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // ตรวจสอบว่าถูกแบนหรือไม่
        if ("BANNED".equalsIgnoreCase(user.getStatus())) {
            throw new RuntimeException("บัญชีของคุณถูกระงับ กรุณาติดต่อผู้ดูแลระบบ");
        }

        if (passwordEncoder.matches(password, user.getPassword())) {
            // สร้าง JWT token
            String token = JwtUtil.generateToken(user.getUserId());
            return token;
        } else {
            throw new RuntimeException("Invalid email or password!");
        }
    }
}
