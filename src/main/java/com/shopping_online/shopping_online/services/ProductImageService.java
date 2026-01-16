package com.shopping_online.shopping_online.services;

import com.shopping_online.shopping_online.entities.ProductImage;
import com.shopping_online.shopping_online.repositories.ProductImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductImageService {

    @Autowired
    private ProductImageRepository productImageRepository;

    public List<ProductImage> getProductImagesByProductId(int productId) {
        return productImageRepository.findByProductIdOrderByImageOrderAsc(productId);
    }
}
