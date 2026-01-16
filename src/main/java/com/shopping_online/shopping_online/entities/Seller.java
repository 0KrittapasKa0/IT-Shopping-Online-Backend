package com.shopping_online.shopping_online.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Seller {

    @Id
    private Integer sellerId;
    private String shopName;
    private String firstName;
    private String lastName;
    private String idCardNumber;
    private String currentAddress;
    private String registeredAddress;
    private String phoneNumber;
    private String email;
    private String bankAccountName;
    private String bankAccountNumber;
    private String bankName;
    private String idCardPhotoPath;
    private String selfiePhotoPath;
}