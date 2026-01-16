package com.shopping_online.shopping_online.controllers;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.PendingSellerDTO;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.entities.Seller;
import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import com.shopping_online.shopping_online.repositories.SellerRepository;
import com.shopping_online.shopping_online.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private ProductRepository productRepository;

    // ==================== HELPER METHOD ====================

    private boolean isAdmin(String token) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            Optional<User> userOpt = userRepository.findById(userId);
            return userOpt.isPresent() && "ADMIN".equalsIgnoreCase(userOpt.get().getRole());
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== SELLER VERIFICATION ====================

    /**
     * ดึงรายการ users ที่รอการอนุมัติเป็นผู้ขาย (isVerifiedSeller = 1)
     * GET /api/admin/pending-sellers
     */
    @GetMapping("/pending-sellers")
    public ResponseEntity<?> getPendingSellers(@RequestHeader("Authorization") String token) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            List<User> pendingUsers = userRepository.findByIsVerifiedSeller(1);
            List<PendingSellerDTO> result = pendingUsers.stream().map(user -> {
                PendingSellerDTO dto = new PendingSellerDTO();
                dto.setUserId(user.getUserId());
                dto.setAccountName(user.getAccountName());
                dto.setEmail(user.getEmail());
                dto.setCreatedAt(user.getCreatedAt());

                Optional<Seller> sellerOpt = sellerRepository.findById(user.getUserId());
                if (sellerOpt.isPresent()) {
                    Seller seller = sellerOpt.get();
                    dto.setFirstName(seller.getFirstName());
                    dto.setLastName(seller.getLastName());
                    dto.setIdCardNumber(seller.getIdCardNumber());
                    dto.setPhoneNumber(seller.getPhoneNumber());
                    dto.setCurrentAddress(seller.getCurrentAddress());
                    dto.setRegisteredAddress(seller.getRegisteredAddress());
                    dto.setBankAccountName(seller.getBankAccountName());
                    dto.setBankAccountNumber(seller.getBankAccountNumber());
                    dto.setBankName(seller.getBankName());
                    dto.setIdCardPhotoPath(seller.getIdCardPhotoPath());
                    dto.setSelfiePhotoPath(seller.getSelfiePhotoPath());
                }
                return dto;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/approve-seller/{targetUserId}")
    public ResponseEntity<?> approveSeller(@RequestHeader("Authorization") String token,
            @PathVariable int targetUserId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<User> targetUserOpt = userRepository.findById(targetUserId);
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User targetUser = targetUserOpt.get();
        targetUser.setIsVerifiedSeller(2);
        targetUser.setRole("SELLER");
        userRepository.save(targetUser);

        return ResponseEntity.ok(Map.of("message", "อนุมัติผู้ขายสำเร็จ", "userId", targetUserId));
    }

    @PutMapping("/reject-seller/{targetUserId}")
    public ResponseEntity<?> rejectSeller(@RequestHeader("Authorization") String token,
            @PathVariable int targetUserId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<User> targetUserOpt = userRepository.findById(targetUserId);
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User targetUser = targetUserOpt.get();
        targetUser.setIsVerifiedSeller(-1);
        userRepository.save(targetUser);

        return ResponseEntity.ok(Map.of("message", "ปฏิเสธคำขอเรียบร้อย", "userId", targetUserId));
    }

    // ==================== USER MANAGEMENT ====================

    /**
     * ดึงรายการผู้ใช้งานทั้งหมด
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader("Authorization") String token,
            @RequestParam(required = false) String role) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        List<User> users = userRepository.findAll();

        // Filter by role if specified
        if (role != null && !role.isEmpty()) {
            users = users.stream()
                    .filter(u -> role.equalsIgnoreCase(u.getRole()))
                    .collect(Collectors.toList());
        }

        // Map to safe DTO (exclude password)
        List<Map<String, Object>> result = users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("userId", user.getUserId());
            userMap.put("accountName", user.getAccountName());
            userMap.put("email", user.getEmail());
            userMap.put("role", user.getRole());
            userMap.put("isVerifiedSeller", user.getIsVerifiedSeller());
            userMap.put("status", user.getStatus());
            userMap.put("createdAt", user.getCreatedAt());
            return userMap;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * แบนผู้ใช้
     * PUT /api/admin/users/{userId}/ban
     */
    @PutMapping("/users/{targetUserId}/ban")
    public ResponseEntity<?> banUser(@RequestHeader("Authorization") String token,
            @PathVariable int targetUserId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<User> targetUserOpt = userRepository.findById(targetUserId);
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Don't allow banning admin
        if ("ADMIN".equalsIgnoreCase(targetUserOpt.get().getRole())) {
            return ResponseEntity.badRequest().body(Map.of("error", "ไม่สามารถแบน Admin ได้"));
        }

        User targetUser = targetUserOpt.get();
        targetUser.setStatus("BANNED");
        userRepository.save(targetUser);

        return ResponseEntity.ok(Map.of("message", "แบนผู้ใช้สำเร็จ", "userId", targetUserId));
    }

    /**
     * ปลดแบนผู้ใช้
     * PUT /api/admin/users/{userId}/unban
     */
    @PutMapping("/users/{targetUserId}/unban")
    public ResponseEntity<?> unbanUser(@RequestHeader("Authorization") String token,
            @PathVariable int targetUserId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<User> targetUserOpt = userRepository.findById(targetUserId);
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User targetUser = targetUserOpt.get();
        targetUser.setStatus("ACTIVE");
        userRepository.save(targetUser);

        return ResponseEntity.ok(Map.of("message", "ปลดแบนผู้ใช้สำเร็จ", "userId", targetUserId));
    }

    /**
     * อัปเดต role ของผู้ใช้
     * PUT /api/admin/users/{userId}/role
     */
    @PutMapping("/users/{targetUserId}/role")
    public ResponseEntity<?> updateUserRole(@RequestHeader("Authorization") String token,
            @PathVariable int targetUserId,
            @RequestBody Map<String, String> body) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        String newRole = body.get("role");
        if (newRole == null || newRole.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Role is required"));
        }

        Optional<User> targetUserOpt = userRepository.findById(targetUserId);
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User targetUser = targetUserOpt.get();
        targetUser.setRole(newRole.toUpperCase());
        userRepository.save(targetUser);

        return ResponseEntity.ok(Map.of("message", "อัปเดต role สำเร็จ", "userId", targetUserId, "newRole", newRole));
    }

    /**
     * ลบผู้ใช้
     * DELETE /api/admin/users/{userId}
     */
    @DeleteMapping("/users/{targetUserId}")
    public ResponseEntity<?> deleteUser(@RequestHeader("Authorization") String token,
            @PathVariable int targetUserId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<User> targetUserOpt = userRepository.findById(targetUserId);
        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Don't allow deleting admin
        if ("ADMIN".equalsIgnoreCase(targetUserOpt.get().getRole())) {
            return ResponseEntity.badRequest().body(Map.of("error", "ไม่สามารถลบ Admin ได้"));
        }

        userRepository.deleteById(targetUserId);
        return ResponseEntity.ok(Map.of("message", "ลบผู้ใช้สำเร็จ", "userId", targetUserId));
    }

    // ==================== PRODUCT MANAGEMENT ====================

    /**
     * ดึงรายการสินค้าทั้งหมด
     * GET /api/admin/products
     */
    @GetMapping("/products")
    public ResponseEntity<?> getAllProducts(@RequestHeader("Authorization") String token,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer status) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        List<Product> products = productRepository.findAll();

        // Filter by category
        if (categoryId != null) {
            products = products.stream()
                    .filter(p -> p.getCategoryId() == categoryId)
                    .collect(Collectors.toList());
        }

        // Filter by status
        if (status != null) {
            products = products.stream()
                    .filter(p -> p.getStatus() == status)
                    .collect(Collectors.toList());
        }

        // Add seller info
        List<Map<String, Object>> result = products.stream().map(product -> {
            Map<String, Object> productMap = new HashMap<>();
            productMap.put("productId", product.getProductId());
            productMap.put("productName", product.getProductName());
            productMap.put("categoryId", product.getCategoryId());
            productMap.put("price", product.getPrice());
            productMap.put("quantity", product.getQuantity());
            productMap.put("status", product.getStatus());
            productMap.put("sellerId", product.getSellerId());
            productMap.put("dateCreated", product.getDateCreated());

            // Get seller name
            Optional<Seller> sellerOpt = sellerRepository.findById(product.getSellerId());
            if (sellerOpt.isPresent()) {
                Seller seller = sellerOpt.get();
                productMap.put("sellerName", seller.getShopName() != null ? seller.getShopName()
                        : seller.getFirstName() + " " + seller.getLastName());
            } else {
                productMap.put("sellerName", "Unknown");
            }

            return productMap;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * ซ่อนสินค้า (set status = 0)
     * PUT /api/admin/products/{productId}/hide
     */
    @PutMapping("/products/{productId}/hide")
    public ResponseEntity<?> hideProduct(@RequestHeader("Authorization") String token,
            @PathVariable int productId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product product = productOpt.get();
        product.setStatus(0); // Hidden
        productRepository.save(product);

        return ResponseEntity.ok(Map.of("message", "ซ่อนสินค้าสำเร็จ", "productId", productId));
    }

    /**
     * แสดงสินค้า (set status = 1)
     * PUT /api/admin/products/{productId}/show
     */
    @PutMapping("/products/{productId}/show")
    public ResponseEntity<?> showProduct(@RequestHeader("Authorization") String token,
            @PathVariable int productId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product product = productOpt.get();
        product.setStatus(1); // Active
        productRepository.save(product);

        return ResponseEntity.ok(Map.of("message", "แสดงสินค้าสำเร็จ", "productId", productId));
    }

    /**
     * ลบสินค้า
     * DELETE /api/admin/products/{productId}
     */
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<?> deleteProduct(@RequestHeader("Authorization") String token,
            @PathVariable int productId) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        productRepository.deleteById(productId);
        return ResponseEntity.ok(Map.of("message", "ลบสินค้าสำเร็จ", "productId", productId));
    }

    // ==================== DASHBOARD STATS ====================

    /**
     * ดึงสถิติสำหรับ Dashboard
     * GET /api/admin/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(@RequestHeader("Authorization") String token) {
        if (!isAdmin(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        long totalUsers = userRepository.count();
        long totalProducts = productRepository.count();
        long pendingSellers = userRepository.findByIsVerifiedSeller(1).size();
        long totalSellers = userRepository.findAll().stream()
                .filter(u -> "SELLER".equalsIgnoreCase(u.getRole()))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalProducts", totalProducts);
        stats.put("pendingSellers", pendingSellers);
        stats.put("totalSellers", totalSellers);

        return ResponseEntity.ok(stats);
    }
}
