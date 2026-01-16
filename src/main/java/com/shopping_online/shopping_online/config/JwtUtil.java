package com.shopping_online.shopping_online.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

import java.security.Key;
import java.util.Date;

public class JwtUtil {

    private static final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS512); // สร้างคีย์ที่ปลอดภัย
    private static final long EXPIRATION_TIME = 86400000; // 24 ชั่วโมง

    public static String generateToken(int id) {
        return Jwts.builder()
                .setSubject(String.valueOf(id))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY) // ใช้ Key ที่สร้าง
                .compact();
    }

    public static boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (SignatureException ex) {
            // ลายเซ็น JWT ไม่ตรงกับที่คำนวณในเครื่อง ไม่สามารถยืนยันความถูกต้องได้
            // และไม่ควรเชื่อถือ
        } catch (MalformedJwtException ex) {
            // JWT ถูกสร้างไม่ถูกต้องและไม่ควรเชื่อถือ
        } catch (ExpiredJwtException ex) {
            // JWT หมดอายุแล้วและไม่ควรเชื่อถือ
        } catch (UnsupportedJwtException ex) {
            // JWT ไม่รองรับและไม่ควรเชื่อถือ
        } catch (IllegalArgumentException ex) {
            // JWT เป็นค่าว่างหรือ null
        }
        return false;
    }

    public static String extractToken(String token) {
        if (token == null || token.isEmpty()) {
            throw new IllegalArgumentException("Token is null or empty");
        }

        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }
}