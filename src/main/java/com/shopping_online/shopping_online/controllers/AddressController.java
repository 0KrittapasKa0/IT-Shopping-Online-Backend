package com.shopping_online.shopping_online.controllers;

import com.shopping_online.shopping_online.config.JwtUtil;
import com.shopping_online.shopping_online.entities.Addresse;
import com.shopping_online.shopping_online.services.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public ResponseEntity<List<Addresse>> getAddresses(@RequestHeader("Authorization") String token) {
        int userId = Integer.parseInt(JwtUtil.extractToken(token));
        return ResponseEntity.ok(addressService.getAddressesByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<Addresse> addAddress(@RequestHeader("Authorization") String token,
            @RequestBody Addresse address) {
        int userId = Integer.parseInt(JwtUtil.extractToken(token));
        return ResponseEntity.ok(addressService.addAddress(userId, address));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<?> deleteAddress(@RequestHeader("Authorization") String token, @PathVariable int addressId) {
        try {
            int userId = Integer.parseInt(JwtUtil.extractToken(token));
            addressService.deleteAddress(addressId, userId);
            return ResponseEntity.ok("Address deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
