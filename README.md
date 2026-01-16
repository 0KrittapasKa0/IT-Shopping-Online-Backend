# IT Shopping Online - Backend

## ภาพรวม (Overview)
Backend API สำหรับระบบ E-Commerce จำหน่ายอุปกรณ์ไอที พัฒนาด้วย **Spring Boot 3.4.1** และ **Java 23** รองรับการทำงานแบบ Multi-Role (User, Seller, Admin) พร้อมระบบแนะนำสินค้าอัจฉริยะ

## เทคโนโลยีที่ใช้ (Technology Stack)

### Core Framework
- **Java:** 23
- **Spring Boot:** 3.4.1
- **Maven:** Dependency Management

### Spring Modules
- **Spring Data JPA:** ORM สำหรับจัดการฐานข้อมูล
- **Spring Security:** ระบบความปลอดภัยและ Authentication
- **Spring Web:** RESTful API

### Database & Security
- **MySQL:** ฐานข้อมูลหลัก
- **JWT (jjwt):** 0.12.6 - Token-based Authentication
- **Bcrypt:** การเข้ารหัสรหัสผ่าน

### Development Tools
- **Lombok:** ลดโค้ด Boilerplate
- **Docker:** Containerization

## โครงสร้างโปรเจค (Project Structure)

```
IT-Shopping-Online-Backend/
├── src/main/java/.../
│   ├── config/                  # การตั้งค่า JWT และ Security
│   ├── controllers/             # REST API Controllers (14 ไฟล์)
│   ├── dto/                     # Data Transfer Objects (10 ไฟล์)
│   ├── entities/                # JPA Entities (15 ไฟล์)
│   ├── exception/               # Custom Exceptions
│   ├── repositories/            # JPA Repositories (12 ไฟล์)
│   └── services/                # Business Logic (10 ไฟล์)
├── src/main/resources/
│   ├── application.properties   # การตั้งค่าระบบ
│   ├── static/                  # Static files
│   └── images/                  # รูปภาพสินค้า
├── Dockerfile                   # Docker configuration
└── pom.xml                      # Maven dependencies
```

## ฟีเจอร์หลัก (Key Features)

### 1. Authentication & Authorization
- JWT Token-based Authentication (หมดอายุใน 24 ชั่วโมง)
- Role-Based Access Control (USER, SELLER, ADMIN)
- Bcrypt Password Hashing
- Session Management

### 2. ระบบบทบาทผู้ใช้งาน
- **USER:** ซื้อสินค้า, รีวิว, Wishlist
- **SELLER:** ขายสินค้า, จัดการร้าน, ดูออเดอร์
- **ADMIN:** จัดการผู้ใช้, อนุมัติร้านค้า, Dashboard

### 3. Product Management
- CRUD สินค้า
- อัปโหลดรูปภาพหลายรูป
- จัดการหมวดหมู่
- ระบบค้นหาและกรอง

### 4. Shopping Cart & Orders
- เพิ่ม/ลบสินค้าในตะกร้า
- ระบบชำระเงิน
- ติดตามสถานะออเดอร์
- ผู้ขายอัปเดตสถานะจัดส่ง

### 5. Recommendation System
อัลกอริทึมแนะนำสินค้าอัจฉริยะ:
- วิเคราะห์หมวดหมู่ที่ผู้ใช้ดูบ่อยใน 30 วัน
- ดึงสินค้าจาก Top 3 หมวดหมู่ที่ชื่นชอบ
- กรองสินค้าที่เพิ่งดูล่าสุด 20 ชิ้นออก
- สุ่มเรียงลำดับเพื่อความหลากหลาย
- แสดงสินค้ายอดนิยมสำหรับผู้ใช้ใหม่

### 6. Seller Verification
- สมัครเป็นผู้ขายพร้อมเอกสารยืนยันตัวตน
- Admin อนุมัติ/ปฏิเสธคำขอ
- สถานะการยืนยัน: 0 (ยังไม่สมัคร), 1 (รอตรวจสอบ), 2 (อนุมัติ), -1 (ปฏิเสธ)

### 7. Admin Features
- อนุมัติผู้ขายใหม่
- จัดการผู้ใช้ (แบน/ปลดแบน/ลบ)
- จัดการสินค้า (ซ่อน/แสดง)
- Dashboard สถิติภาพรวม

## API Endpoints

### Authentication (`/api/auth`)
- `POST /register` - สมัครสมาชิก
- `POST /login` - เข้าสู่ระบบ
- `GET /check-session` - ตรวจสอบ Session
- `PUT /profile` - อัปเดตโปรไฟล์
- `DELETE /account` - ลบบัญชี

### Products (`/api/products`)
- `GET /all` - ดึงสินค้าทั้งหมด
- `GET /details/{productId}` - รายละเอียดสินค้า
- `GET /recommended/{categoryId}` - สินค้าแนะนำ
- `GET /search?query=` - ค้นหาสินค้า
- `POST /add-product` - เพิ่มสินค้า
- `PUT /update-product` - แก้ไขสินค้า
- `DELETE /{productId}` - ลบสินค้า

### Cart (`/api/cart`)
- `GET /items` - ดึงรายการในตะกร้า
- `POST /add` - เพิ่มสินค้าลงตะกร้า
- `PUT /increase/{itemId}` - เพิ่มจำนวน
- `PUT /decrease/{itemId}` - ลดจำนวน
- `DELETE /{orderId}` - ลบออกจากตะกร้า

### Orders (`/api/orders`)
- `POST /checkout` - ชำระเงิน
- `GET /history` - ประวัติการสั่งซื้อ
- `GET /{orderId}` - รายละเอียดออเดอร์
- `GET /seller/orders` - ออเดอร์ของผู้ขาย
- `PUT /{orderId}/ship` - อัปเดตสถานะจัดส่ง

### Admin (`/api/admin`)
- `GET /pending-sellers` - รายการรออนุมัติ
- `PUT /sellers/{id}/approve` - อนุมัติผู้ขาย
- `PUT /sellers/{id}/reject` - ปฏิเสธผู้ขาย
- `GET /users` - รายการผู้ใช้ทั้งหมด
- `PUT /users/{id}/ban` - แบนผู้ใช้
- `GET /stats` - สถิติ Dashboard

### Other APIs
- `/api/wishlist/*` - จัดการรายการโปรด
- `/api/reviews/*` - จัดการรีวิว
- `/api/categories/*` - หมวดหมู่สินค้า
- `/api/addresses/*` - จัดการที่อยู่

## Database Schema

### ตารางหลัก
- **User:** ข้อมูลผู้ใช้งาน (user_id, account_name, email, password, role, status)
- **Product:** สินค้า (product_id, seller_id, category_id, name, price, quantity)
- **Category:** หมวดหมู่
- **Seller:** ข้อมูลผู้ขาย (เอกสารยืนยัน, บัญชีธนาคาร)
- **Orders:** คำสั่งซื้อ
- **CartItem:** ตะกร้าสินค้า
- **Review:** รีวิวและคะแนน
- **Wishlist:** รายการโปรด
- **UserProductView:** ประวัติการดูสินค้า (สำหรับ Recommendation)
- **Address:** ที่อยู่จัดส่ง
- **ProductImage:** รูปภาพสินค้า

## Security Features

1. **JWT Authentication** - Stateless Token-based
2. **Password Hashing** - BCrypt Algorithm
3. **Role-based Access Control** - ป้องกันการเข้าถึงที่ไม่ได้รับอนุญาต
4. **Input Validation** - Jakarta Validation
5. **Seller Verification** - ยืนยันตัวตนด้วยเอกสาร

## Environment Variables

สร้างไฟล์ `application.properties` พร้อมค่าต่อไปนี้:

```properties
DB_URL=jdbc:mysql://host:port/database
DB_USER=username
DB_PASS=password
PORT=8080
```

## การติดตั้งและรัน (Installation)

### ต้องการ
- Java 23 หรือสูงกว่า
- Maven
- MySQL Server

### ขั้นตอน

1. Clone repository
2. ติดตั้ง dependencies:
   ```bash
   mvn clean install
   ```
3. ตั้งค่า application.properties
4. Import demo_data.sql เข้า MySQL
5. รันโปรเจค:
   ```bash
   mvn spring-boot:run
   ```

## Docker Deployment

```bash
docker build -t it-shopping-backend .
docker run -p 8080:8080 it-shopping-backend
```

## Production Deployment
- **URL:** https://it-shopping-online-system-backend.onrender.com
- พร้อม Deploy บน Container Platform

---

**Developed by:** [Wintapas]
*Full-Stack Developer*
