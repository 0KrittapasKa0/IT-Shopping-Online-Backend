package com.shopping_online.shopping_online.dto;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PendingSellerDTO {
    private int userId;
    private String accountName;
    private String email;
    private String firstName;
    private String lastName;
    private String idCardNumber;
    private String phoneNumber;
    private String currentAddress;
    private String registeredAddress;
    private String bankAccountName;
    private String bankAccountNumber;
    private String bankName;
    private String idCardPhotoPath;
    private String selfiePhotoPath;
    private LocalDateTime createdAt;
}
