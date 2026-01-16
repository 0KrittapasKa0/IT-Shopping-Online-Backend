package com.shopping_online.shopping_online.controllers;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.ProductWithSellerDTO;
import com.shopping_online.shopping_online.dto.SellerProfileDTO;
import com.shopping_online.shopping_online.entities.Seller;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import com.shopping_online.shopping_online.repositories.SellerRepository;
import com.shopping_online.shopping_online.services.SellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class SellerController {

    @Autowired
    private SellerService sellerService;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * ดึงข้อมูลโปรไฟล์ร้านค้า (Public)
     * GET /api/sellers/{sellerId}/profile
     */
    @GetMapping("/api/sellers/{sellerId}/profile")
    public ResponseEntity<?> getSellerProfile(@PathVariable int sellerId) {
        try {
            Optional<Seller> sellerOpt = sellerRepository.findById(sellerId);
            if (sellerOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Seller seller = sellerOpt.get();

            // นับจำนวนสินค้า
            List<?> products = productRepository.findBySellerId(sellerId);
            int productCount = products.size();

            // คำนวณ rating และ reviewCount จาก products query
            List<ProductWithSellerDTO> productsWithSeller = productRepository.findAllProductsWithSeller();
            double rating = 0;
            long reviewCount = 0;
            for (ProductWithSellerDTO p : productsWithSeller) {
                // ใช้ rating จากสินค้าตัวแรกของร้านนี้
                if (productsWithSeller.stream().anyMatch(prod -> {
                    try {
                        java.lang.reflect.Field f = prod.getClass().getDeclaredField("sellerId");
                        f.setAccessible(true);
                        return false; // DTO ไม่มี sellerId
                    } catch (Exception e) {
                        return false;
                    }
                })) {
                    break;
                }
            }

            // ใช้ค่าจาก ProductDetailsDTO ถ้ามีสินค้า
            if (!products.isEmpty()) {
                var firstProduct = products.get(0);
                if (firstProduct instanceof com.shopping_online.shopping_online.entities.Product) {
                    var prod = (com.shopping_online.shopping_online.entities.Product) firstProduct;
                    var details = productRepository.findProductDetailByProductId(prod.getProductId());
                    if (details != null) {
                        rating = details.getSellerRating();
                        reviewCount = details.getReviewCount();
                    }
                }
            }

            // สร้างชื่อร้านถ้ายังไม่มี
            String shopName = seller.getShopName();
            if (shopName == null || shopName.isEmpty()) {
                shopName = seller.getFirstName() + " " + seller.getLastName();
            }

            SellerProfileDTO profile = new SellerProfileDTO(
                    sellerId,
                    shopName,
                    productCount,
                    rating,
                    reviewCount);

            return ResponseEntity.ok(profile);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * ดึงสินค้าทั้งหมดของร้าน (Public)
     * GET /api/sellers/{sellerId}/products
     */
    @GetMapping("/api/sellers/{sellerId}/products")
    public ResponseEntity<?> getSellerProducts(@PathVariable int sellerId) {
        try {
            // ตรวจสอบว่า seller มีอยู่
            if (!sellerRepository.existsById(sellerId)) {
                return ResponseEntity.notFound().build();
            }

            // ดึงสินค้าทั้งหมดของ seller พร้อม seller info
            List<ProductWithSellerDTO> allProducts = productRepository.findAllProductsWithSeller();

            // Filter เฉพาะสินค้าของ seller นี้
            // เนื่องจาก ProductWithSellerDTO ไม่มี sellerId, เราต้อง query แบบอื่น
            List<com.shopping_online.shopping_online.entities.Product> sellerProducts = productRepository
                    .findBySellerId(sellerId);

            // Map product IDs
            List<Integer> productIds = sellerProducts.stream()
                    .map(p -> p.getProductId())
                    .toList();

            // Filter allProducts by productIds
            List<ProductWithSellerDTO> result = allProducts.stream()
                    .filter(p -> productIds.contains(p.getProductId()))
                    .toList();

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/seller-verified")
    public ResponseEntity<?> submitSellerForm(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("idCardNumber") String idCardNumber,
            @RequestParam("currentAddress") String currentAddress,
            @RequestParam("registeredAddress") String registeredAddress,
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam("email") String email,
            @RequestParam("bankAccountName") String bankAccountName,
            @RequestParam("bankAccountNumber") String bankAccountNumber,
            @RequestParam("bankName") String bankName,
            @RequestParam("idCardImage") MultipartFile idCardImage,
            @RequestParam("selfieImage") MultipartFile selfieImage) {
        try {
            // ตรวจสอบ Authorization header
            if (authorizationHeader == null || authorizationHeader.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token format");
            }
            String userId = JwtUtil.extractToken(authorizationHeader);

            // ตรวจสอบว่า userId ไม่เป็น null หรือว่างเปล่า
            if (userId == null || userId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            // แปลง userId เป็น Integer
            int sellerId;
            try {
                sellerId = Integer.parseInt(userId);
            } catch (NumberFormatException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid user ID");
            }

            // เรียกใช้ SellerService เพื่อประมวลผล
            Seller seller = sellerService.submitSellerForm(
                    sellerId,
                    firstName,
                    lastName,
                    idCardNumber,
                    currentAddress,
                    registeredAddress,
                    phoneNumber,
                    email,
                    bankAccountName,
                    bankAccountNumber,
                    bankName,
                    idCardImage,
                    selfieImage);

            // ส่งกลับข้อมูล Seller ที่สร้างสำเร็จ
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(seller);
        } catch (Exception e) {
            // ส่งกลับข้อผิดพลาดในรูปแบบ JSON
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "An error occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}