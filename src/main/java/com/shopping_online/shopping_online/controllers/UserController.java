package com.shopping_online.shopping_online.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.LoginRequest;
import com.shopping_online.shopping_online.dto.RegisterRequest;
import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.UserRepository;
import com.shopping_online.shopping_online.services.AuthenticationService;
import com.shopping_online.shopping_online.services.SessionService;
import com.shopping_online.shopping_online.services.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Autowired
    private UserService usersService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest request) {
        // แปลง DTO เป็น Map เพื่อให้เข้ากันได้กับ service เดิม
        Map<String, String> requestData = new HashMap<>();
        requestData.put("accountName", request.getAccountName());
        requestData.put("email", request.getEmail());
        requestData.put("password", request.getPassword());

        try {
            User newUser = usersService.registerUser(requestData);
            return ResponseEntity.ok("สมัครสมาชิกสำเร็จ!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest request) {
        Map<String, String> requestData = new HashMap<>();
        requestData.put("email", request.getEmail());
        requestData.put("password", request.getPassword());

        try {
            String token = authenticationService.loginUser(requestData);
            User user = userRepository.findByEmail(request.getEmail()).orElse(null);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login successful!");
            response.put("token", token);
            if (user != null) {
                response.put("userId", user.getUserId());
                response.put("role", user.getRole()); // ส่ง role กลับไปให้ Frontend
            }

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/check-session")
    public ResponseEntity<?> checkSession(@RequestHeader("Authorization") String token) {
        try {
            User user = sessionService.checkSession(token);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @GetMapping("/check-verification")
    public ResponseEntity<?> checkVerification(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            String userId = JwtUtil.extractToken(authorizationHeader);
            if (userId == null || userId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            int userIdInt = Integer.parseInt(userId);
            User user = userRepository.findById(userIdInt).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            Map<String, Integer> response = new HashMap<>();
            response.put("isVerifiedSeller", user.getIsVerifiedSeller());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> requestData) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            User updatedUser = usersService.updateProfile(userId, requestData);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/account")
    public ResponseEntity<?> deleteAccount(@RequestHeader("Authorization") String token) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            usersService.deleteAccount(userId);
            return ResponseEntity.ok("Account deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
