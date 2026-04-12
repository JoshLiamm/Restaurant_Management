-- ============================================================
-- HỆ THỐNG QUẢN LÝ NHÀ HÀNG - DATABASE SCHEMA
-- Restaurant Management System
-- ============================================================

DROP DATABASE IF EXISTS restaurant_db;
CREATE DATABASE restaurant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restaurant_db;

-- ============================================================
-- 1. BẢNG USERS: Lưu thông tin tài khoản người dùng
--    role: MANAGER / CHEF / CUSTOMER
--    is_active: 1 = hoạt động, 0 = bị vô hiệu hóa (ban)
-- ============================================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,       -- Lưu mật khẩu đã hash (BCrypt)
    full_name VARCHAR(100) NOT NULL,
    role ENUM('MANAGER', 'CHEF', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 2. BẢNG TABLES (restaurant_tables): Danh sách bàn ăn
--    status: AVAILABLE (trống) / OCCUPIED (đang dùng)
-- ============================================================
CREATE TABLE restaurant_tables (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    capacity INT NOT NULL,                -- Sức chứa (số ghế)
    status ENUM('AVAILABLE', 'OCCUPIED') NOT NULL DEFAULT 'AVAILABLE'
);

-- ============================================================
-- 3. BẢNG MENU_ITEMS: Thực đơn (đồ ăn & đồ uống)
--    category: FOOD (đồ ăn) / DRINK (đồ uống)
--    stock: Số lượng tồn kho (chỉ áp dụng cho đồ uống)
-- ============================================================
CREATE TABLE menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category ENUM('FOOD', 'DRINK') NOT NULL,
    price DOUBLE NOT NULL,
    stock INT DEFAULT 0,                  -- Tồn kho (dùng cho DRINK)
    is_available TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 4. BẢNG ORDERS: Đơn đặt hàng của khách theo bàn
--    status: ACTIVE (đang dùng) / COMPLETED (đã thanh toán)
-- ============================================================
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    table_id INT NOT NULL,
    status ENUM('ACTIVE', 'COMPLETED') NOT NULL DEFAULT 'ACTIVE',
    total_amount DOUBLE DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    checked_out_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id)
);

-- ============================================================
-- 5. BẢNG ORDER_ITEMS: Chi tiết từng món trong đơn hàng
--    order_status: PENDING -> APPROVED -> COOKING -> READY -> SERVED
--    (CANCELLED nếu khách hủy hoặc manager từ chối)
-- ============================================================
CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    order_status ENUM('PENDING', 'APPROVED', 'COOKING', 'READY', 'SERVED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

-- ============================================================
-- 6. BẢNG REVIEWS: Đánh giá dịch vụ của khách hàng
--    rating: 1-5 sao
-- ============================================================
CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    order_id INT,
    menu_item_id INT,                     -- NULL nếu đánh giá chung nhà hàng
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

-- ============================================================
-- DỮ LIỆU MẪU (Sample Data)
-- ============================================================

-- Tài khoản mặc định (mật khẩu đã hash bằng jBCrypt: "123456")
-- INSERT INTO users (username, password, full_name, role, is_active) VALUES
-- ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Quản lý Nhà Hàng', 'MANAGER', 1),
-- ('chef01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Đầu bếp Minh', 'CHEF', 1),
-- ('customer01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Khách Hùng', 'CUSTOMER', 1);

-- LƯU Ý: Tài khoản mẫu được tạo tự động bởi DatabaseSeeder.java khi khởi động lần đầu.
-- Tài khoản mẫu: admin/123456 | chef01/123456 | customer01/123456


-- Bàn ăn mẫu
INSERT INTO restaurant_tables (table_name, capacity, status) VALUES
('Bàn 1', 4, 'AVAILABLE'),
('Bàn 2', 6, 'AVAILABLE'),
('Bàn 3', 2, 'AVAILABLE'),
('Bàn 4', 8, 'AVAILABLE'),
('Bàn 5', 4, 'AVAILABLE');

-- Thực đơn mẫu
INSERT INTO menu_items (name, category, price, stock, is_available) VALUES
('Phở Bò', 'FOOD', 55000, 0, 1),
('Cơm Sườn Nướng', 'FOOD', 60000, 0, 1),
('Bún Chả Hà Nội', 'FOOD', 50000, 0, 1),
('Gỏi Cuốn (2 cuốn)', 'FOOD', 35000, 0, 1),
('Cánh Gà Chiên Nước Mắm', 'FOOD', 75000, 0, 1),
('Coca Cola', 'DRINK', 20000, 50, 1),
('Trà Đá', 'DRINK', 5000, 100, 1),
('Nước Cam Ép', 'DRINK', 30000, 30, 1),
('Bia Sài Gòn', 'DRINK', 18000, 60, 1),
('Sinh Tố Bơ', 'DRINK', 35000, 20, 1);
