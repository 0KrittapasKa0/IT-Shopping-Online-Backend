package com.shopping_online.shopping_online.controllers;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.dto.ProductDetailsDTO;
import com.shopping_online.shopping_online.dto.ProductWithSellerDTO;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.repositories.ProductRepository;
import com.shopping_online.shopping_online.services.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    @GetMapping("/all")
    public List<ProductWithSellerDTO> getAllProducts() {
        return productRepository.findAllProductsWithSeller();
    }

    @GetMapping("/test")
    public ResponseEntity<List<Product>> getAllProductsBySeller(@RequestHeader("Authorization") String token) {
        try {
            // Extract sellerId from the token
            int sellerId = Integer.parseInt(JwtUtil.extractToken(token));
            // Find products by sellerId
            List<Product> products = productRepository.findAllBySellerId(sellerId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
    }

    @GetMapping("/recommended/{categoryId}")
    public ResponseEntity<List<ProductWithSellerDTO>> getRecommendedProducts(
            @PathVariable int categoryId) {
        List<ProductWithSellerDTO> recommendedProducts = productRepository
                .findRecommendedProductsByCategoryId(categoryId);
        if (recommendedProducts.isEmpty()) {
            return ResponseEntity.noContent().build(); // Return 204 if no products found
        }
        return ResponseEntity.ok(recommendedProducts); // Return 200 with recommended products
    }

    @GetMapping("/details/{productId}")
    public ResponseEntity<ProductDetailsDTO> getProductDetails(@PathVariable Integer productId) {
        ProductDetailsDTO productDetail = productRepository.findProductDetailByProductId(productId);
        if (productDetail == null) {
            return ResponseEntity.notFound().build(); // Return 404 if product not found
        }
        return ResponseEntity.ok(productDetail); // Return 200 with product details
    }

    @GetMapping("/details-edit/{productId}")
    public ResponseEntity<?> getProductEdit(@PathVariable Integer productId,
            @RequestHeader("Authorization") String token) {
        // ดึง sellerId จาก token
        int sellerId = Integer.parseInt(JwtUtil.extractToken(token));

        // ตรวจสอบว่า sellerId ของสินค้าตรงกับ sellerId จาก token หรือไม่
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null || product.getSellerId() != sellerId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("คุณไม่มีสิทธิ์ในการแก้ไขสินค้าดังกล่าว"); // You do not have permission to edit this product
        }

        // ดึงข้อมูลสินค้าที่จะแก้ไข
        Optional<Product> productOptional = productRepository.findByProductId(productId);

        if (productOptional.isPresent()) {
            return ResponseEntity.ok(productOptional.get()); // ส่งคืนข้อมูลสินค้า
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ไม่พบรายละเอียดสินค้า"); // Product details not
                                                                                              // found
        }
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Integer productId,
            @RequestHeader("Authorization") String token) { // รับ token จาก header

        // ดึง sellerId จาก token
        int sellerId = Integer.parseInt(JwtUtil.extractToken(token));

        // ตรวจสอบว่าสินค้ามีอยู่จริงหรือไม่
        if (!productRepository.existsById(productId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ไม่พบสินค้าดังกล่าว");
        }

        // ตรวจสอบว่า sellerId ของสินค้าตรงกับ sellerId จาก token หรือไม่
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null || product.getSellerId() != sellerId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("คุณไม่มีสิทธิ์ในการลบสินค้าดังกล่าว");
        }

        // ลบสินค้า
        productRepository.deleteById(productId);
        return ResponseEntity.ok("ลบรายการสินค้าดังกล่าวเรียบร้อยแล้ว");
    }

    @PostMapping("/add-product")
    public Product addProduct(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") BigDecimal price,
            @RequestParam("category") int category,
            @RequestParam("type") int type,
            @RequestParam("quantity") int quantity,
            @RequestParam("images") List<MultipartFile> images // รับรูปภาพหลายๆ รูป
    ) throws IOException {
        return productService.addProduct(authorizationHeader, name, description, price, category, type, quantity,
                images);
    }

    @PostMapping("/update-product")
    public Product updateProduct(
            @RequestHeader("productId") int productId,
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") BigDecimal price,
            @RequestParam("category") int category,
            @RequestParam("type") int type,
            @RequestParam("quantity") int quantity) throws IOException {
        return productService.updateProduct(productId, authorizationHeader, name, description, price, category, type,
                quantity);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductWithSellerDTO>> searchProducts(@RequestParam String query) {
        List<ProductWithSellerDTO> products = productRepository.searchProductsByName(query);
        return ResponseEntity.ok(products);
    }
}