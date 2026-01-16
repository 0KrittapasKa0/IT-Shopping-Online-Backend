package com.shopping_online.shopping_online.config;

import java.io.IOException;
import java.util.ArrayList;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.shopping_online.shopping_online.entities.User;
import com.shopping_online.shopping_online.repositories.UserRepository;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String userId = null;
        String jwt = null;

        if (authorizationHeader != null && !authorizationHeader.isEmpty()) {
            // ตรวจสอบว่าขึ้นต้นด้วย "Bearer " หรือเป็น token โดยตรง
            // โค้ดเดิมดูเหมือนจะใช้ token โดยตรงเป็นค่า header
            // "Authorization: token"
            jwt = authorizationHeader;

            // พยายามดึง userId (ซึ่งดูเหมือนจะเป็น subject ตามการใช้งานโค้ดเดิม)
            try {
                userId = JwtUtil.extractToken(jwt);
            } catch (Exception e) {
                // Token ไม่ถูกต้อง
            }
        }

        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // ในแอปจริง เราอาจจะโหลด UserDetails จาก UserDetailsService
            // แต่ตอนนี้เราจะตรวจสอบว่ามีอยู่ในฐานข้อมูลหรือไม่
            User user = userRepository.findById(Integer.parseInt(userId)).orElse(null);

            if (user != null) {
                // สร้าง authentication token
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        user, null, new ArrayList<>());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // ตั้งค่า context
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        chain.doFilter(request, response);
    }
}
