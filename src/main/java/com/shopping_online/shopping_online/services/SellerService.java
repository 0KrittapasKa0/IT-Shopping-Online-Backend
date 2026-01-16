package com.shopping_online.shopping_online.services;

import com.shopping_online.shopping_online.entities.Seller;
import com.shopping_online.shopping_online.repositories.SellerRepository;
import com.shopping_online.shopping_online.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class SellerService {

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private UserRepository userRepository;

    private static final String UPLOAD_DIR = "src/main/resources/static/images/seller-verified/";

    public Seller submitSellerForm(
            int sellerId,
            String firstName,
            String lastName,
            String idCardNumber,
            String currentAddress,
            String registeredAddress,
            String phoneNumber,
            String email,
            String bankAccountName,
            String bankAccountNumber,
            String bankName,
            MultipartFile idCardImage,
            MultipartFile selfieImage) throws Exception {
        // ตรวจสอบข้อมูลที่จำเป็น
        if (firstName == null || firstName.isEmpty() ||
                lastName == null || lastName.isEmpty() ||
                idCardNumber == null || idCardNumber.isEmpty() ||
                currentAddress == null || currentAddress.isEmpty() ||
                registeredAddress == null || registeredAddress.isEmpty() ||
                phoneNumber == null || phoneNumber.isEmpty() ||
                email == null || email.isEmpty() ||
                bankAccountName == null || bankAccountName.isEmpty() ||
                bankAccountNumber == null || bankAccountNumber.isEmpty() ||
                bankName == null || bankName.isEmpty() ||
                idCardImage == null || idCardImage.isEmpty() ||
                selfieImage == null || selfieImage.isEmpty()) {
            throw new IllegalArgumentException("All fields are required");
        }

        // สร้าง Seller entity และตั้งค่าข้อมูล
        Seller seller = new Seller();
        seller.setSellerId(sellerId);
        seller.setFirstName(firstName);
        seller.setLastName(lastName);
        seller.setIdCardNumber(idCardNumber);
        seller.setCurrentAddress(currentAddress);
        seller.setRegisteredAddress(registeredAddress);
        seller.setPhoneNumber(phoneNumber);
        seller.setEmail(email);
        seller.setBankAccountName(bankAccountName);
        seller.setBankAccountNumber(bankAccountNumber);
        seller.setBankName(bankName);

        // บันทึกไฟล์รูปภาพและเก็บพาธ
        String idCardImagePath = saveImage(idCardImage);
        String selfieImagePath = saveImage(selfieImage);

        // ตั้งค่า path ของรูปภาพใน Seller entity
        seller.setIdCardPhotoPath(idCardImagePath);
        seller.setSelfiePhotoPath(selfieImagePath);

        // บันทึก Seller ลงฐานข้อมูล
        sellerRepository.save(seller);

        // อัปเดตค่า isVerifiedSeller ใน User เป็น 1
        userRepository.findById(sellerId).ifPresent(user -> {
            user.setIsVerifiedSeller(1); // เปลี่ยนค่า isVerifiedSeller เป็น 1
            userRepository.save(user); // บันทึกการเปลี่ยนแปลง
        });

        return seller;
    }

    public String saveImage(MultipartFile image) throws Exception {
        // ตรวจสอบว่าไฟล์ไม่ว่างเปล่า
        if (image.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // ตรวจสอบประเภทไฟล์
        if (!image.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("File is not an image");
        }

        // ตรวจสอบขนาดไฟล์ (ไม่เกิน 5MB)
        if (image.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds the limit of 5MB");
        }

        // ตรวจสอบและสร้างโฟลเดอร์ถ้ายังไม่มี
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // ตั้งชื่อไฟล์ใหม่เพื่อหลีกเลี่ยงชื่อซ้ำ
        String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR, fileName);

        // บันทึกไฟล์ลงในระบบไฟล์
        Files.write(filePath, image.getBytes());

        // คืนค่า URL path ของไฟล์ที่บันทึก (สำหรับใช้ใน Frontend)
        return "/images/seller-verified/" + fileName;
    }
}