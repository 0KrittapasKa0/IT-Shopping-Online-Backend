package com.shopping_online.shopping_online.services;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.entities.Product;
import com.shopping_online.shopping_online.entities.ProductImage;
import com.shopping_online.shopping_online.repositories.ProductImageRepository;
import com.shopping_online.shopping_online.repositories.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    public Product addProduct(String authorizationHeader, String name, String description, BigDecimal price,
            int category, int type, int quantity, List<MultipartFile> images) {
        String sellerId = JwtUtil.extractToken(authorizationHeader);

        // สร้าง object Product
        Product product = new Product();
        product.setProductName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setDateCreated(LocalDateTime.now());
        product.setCategoryId(category);
        product.setType(type);
        product.setQuantity(quantity);
        product.setSellerId(Integer.parseInt(sellerId));
        product.setStatus(1);

        // บันทึก Product ลงฐานข้อมูลก่อน เพื่อให้ได้ productId
        product = productRepository.save(product); // บันทึกแล้วให้ได้ productId

        // พาธสำหรับจัดเก็บรูปภาพ
        String uploadDir = "src/main/resources/static/images/product/";

        // ตรวจสอบว่าพาธมีอยู่หรือไม่ ถ้าไม่มีให้สร้าง
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // ตัวแปรนับจำนวนรูปภาพ
        int imageOrder = 1;

        // เก็บ URL หรือพาธของรูปภาพในฐานข้อมูล
        for (MultipartFile image : images) {
            if (!image.isEmpty()) {
                // ตั้งชื่อไฟล์ใหม่เพื่อหลีกเลี่ยงชื่อซ้ำ
                String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, fileName);

                try {
                    // บันทึกไฟล์ลงในระบบไฟล์
                    Files.write(filePath, image.getBytes());

                    // สร้าง ProductImage
                    ProductImage productImage = new ProductImage();
                    productImage.setProductId(product.getProductId()); // ใช้ productId ที่ได้จาก Product
                    productImage.setImageUrl("/images/product/" + fileName);
                    productImage.setImageOrder(imageOrder); // กำหนดลำดับรูปภาพ

                    // บันทึก ProductImage ลงฐานข้อมูล
                    productImageRepository.save(productImage);

                    // เพิ่มค่า imageOrder สำหรับรูปภาพถัดไป
                    imageOrder++;
                } catch (Exception e) {
                    // จัดการข้อผิดพลาด (เช่น ไม่สามารถบันทึกไฟล์ได้)
                    e.printStackTrace();
                }
            }
        }

        return product; // ส่งกลับ Product ที่บันทึกลงฐานข้อมูล
    }

    public Product updateProduct(int productId, String authorizationHeader, String name, String description,
            BigDecimal price,
            int category, int type, int quantity) {
        int sellerId = Integer.parseInt(JwtUtil.extractToken(authorizationHeader));

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null || product.getSellerId() != sellerId) {
            return null;
        }
        product.setProductId(productId);
        product.setProductName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setDateCreated(LocalDateTime.now());
        product.setCategoryId(category);
        product.setType(type);
        product.setQuantity(quantity);
        product.setSellerId(sellerId);
        return productRepository.save(product);
    }

}