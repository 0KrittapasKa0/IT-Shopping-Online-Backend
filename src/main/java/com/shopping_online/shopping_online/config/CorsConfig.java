package com.shopping_online.shopping_online.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // อนุญาตทุก path
                        .allowedOrigins("https://it-shopping-online.netlify.app/") // อนุญาต origin นี้
                        .allowedMethods("GET", "POST", "PUT", "DELETE") // อนุญาต HTTP methods เหล่านี้
                        .allowCredentials(true); // อนุญาตให้ส่ง credentials เช่น cookies
            }
        };
    }
}