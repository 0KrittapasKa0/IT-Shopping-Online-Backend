package com.shopping_online.shopping_online.controllers;

import com.shopping_online.shopping_online.entities.ProductImage;
import com.shopping_online.shopping_online.services.ProductImageService; // สร้าง Service class ในขั้นตอนถัดไป
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product-images")
public class ProductImageController {

    @Autowired
    private ProductImageService productImageService;

    @GetMapping("/product/{productId}")
    public List<ProductImage> getProductImagesByProductId(@PathVariable int productId) {
        return productImageService.getProductImagesByProductId(productId);
    }
}