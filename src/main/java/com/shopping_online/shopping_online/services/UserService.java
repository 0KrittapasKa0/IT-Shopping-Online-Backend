package com.shopping_online.shopping_online.services;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(Map<String, String> requestData) {
        if (usersRepository.existsByEmail(requestData.get("email"))) {
            throw new IllegalArgumentException("Email is already taken!");
        }

        User user = new User();
        user.setAccountName(requestData.get("accountName"));
        user.setEmail(requestData.get("email"));
        user.setPassword(passwordEncoder.encode(requestData.get("password")));

        // Set ค่าเริ่มต้น
        user.setIsVerifiedSeller(0);
        user.setRole("2");
        user.setStatus("0");
        user.setCreatedAt(LocalDateTime.now());

        return usersRepository.save(user);
    }

    public User getUserById(int userId) {
        return usersRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateProfile(int userId, Map<String, String> requestData) {
        User user = getUserById(userId);

        if (requestData.containsKey("accountName")) {
            user.setAccountName(requestData.get("accountName"));
        }

        if (requestData.containsKey("password") && !requestData.get("password").isEmpty()) {
            user.setPassword(passwordEncoder.encode(requestData.get("password")));
        }

        user.setUpdatedAt(LocalDateTime.now());
        return usersRepository.save(user);
    }

    public void deleteAccount(int userId) {
        if (!usersRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        usersRepository.deleteById(userId);
    }

}
