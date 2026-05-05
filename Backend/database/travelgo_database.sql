-- ============================================================
-- TravelGo Database Schema
-- Database: MySQL 8.x
-- Phần mềm quản lý tour du lịch
-- ============================================================

-- Tạo database (nếu chạy trên localhost)
CREATE DATABASE IF NOT EXISTS travel_go
    CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;

USE travel_go;

-- ============================================================
-- 1. BẢNG ROLES (Vai trò)
-- ============================================================
CREATE TABLE IF NOT EXISTS roles (
    role_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL COMMENT 'Tên vai trò: ADMIN, USER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dữ liệu mặc định
INSERT INTO roles (name) VALUES ('ADMIN'), ('USER');

-- ============================================================
-- 2. BẢNG ACCOUNTS (Tài khoản đăng nhập)
-- ============================================================
CREATE TABLE IF NOT EXISTS accounts (
    account_id      INT AUTO_INCREMENT PRIMARY KEY,
    email           VARCHAR(255) NOT NULL COMMENT 'Email đăng nhập',
    password        VARCHAR(255) NOT NULL COMMENT 'Mật khẩu đã mã hóa (BCrypt)',
    is_admin_root   TINYINT(1) DEFAULT 0 COMMENT 'Có phải admin gốc không (0=Không, 1=Có)',
    role            VARCHAR(50) NOT NULL COMMENT 'Vai trò: ADMIN / USER',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày tạo tài khoản',
    deleted_at      DATETIME NULL COMMENT 'Ngày xóa mềm (soft delete)',
    last_activity   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Lần hoạt động cuối',
    point           INT DEFAULT 0 COMMENT 'Điểm tích lũy',
    status          VARCHAR(50) NOT NULL COMMENT 'Trạng thái: ACTIVE / INACTIVE',
    image_url       VARCHAR(500) NULL COMMENT 'URL ảnh đại diện (Cloudinary)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. BẢNG USERS (Thông tin người dùng)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id         INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(45) NOT NULL COMMENT 'Tên đăng nhập',
    fullname        VARCHAR(255) NULL COMMENT 'Họ và tên đầy đủ',
    date_of_birth   DATE NULL COMMENT 'Ngày sinh',
    phone_number    VARCHAR(20) NULL COMMENT 'Số điện thoại',
    account_id      INT NULL COMMENT 'Liên kết tới tài khoản',
    user_rank       VARCHAR(50) NOT NULL DEFAULT 'BRONZE' COMMENT 'Hạng thành viên: BRONZE / SILVER / GOLD / DIAMOND',

    CONSTRAINT fk_users_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. BẢNG EMPLOYEES (Nhân viên / Hướng dẫn viên)
-- ============================================================
CREATE TABLE IF NOT EXISTS employees (
    employee_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(255) NULL COMMENT 'Họ tên nhân viên',
    phone_number    VARCHAR(20) NULL COMMENT 'Số điện thoại',
    date_of_birth   DATE NULL COMMENT 'Ngày sinh',
    gender          VARCHAR(20) NOT NULL COMMENT 'Giới tính: NAM / NU / KHAC',
    account_id      INT NULL COMMENT 'Liên kết tới tài khoản',
    description     VARCHAR(500) NULL COMMENT 'Mô tả về nhân viên',

    CONSTRAINT fk_employees_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. BẢNG CATEGORIES (Danh mục tour)
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    category_id     INT AUTO_INCREMENT PRIMARY KEY,
    category_name   VARCHAR(255) NOT NULL UNIQUE COMMENT 'Tên danh mục (duy nhất)',
    description     TEXT NULL COMMENT 'Mô tả danh mục',
    status          INT NOT NULL DEFAULT 1 COMMENT 'Trạng thái: 0=Ẩn, 1=Hoạt động',
    created_at      DATETIME NULL COMMENT 'Ngày tạo',
    updated_at      DATETIME NULL COMMENT 'Ngày cập nhật',
    deleted_at      DATETIME NULL COMMENT 'Ngày xóa mềm',
    image_url       VARCHAR(500) NULL COMMENT 'URL ảnh danh mục'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. BẢNG ITEMS (Tour du lịch)
-- ============================================================
CREATE TABLE IF NOT EXISTS items (
    item_id             INT AUTO_INCREMENT PRIMARY KEY,
    category_id         INT NULL COMMENT 'Danh mục tour',
    employee_id         INT NULL COMMENT 'Hướng dẫn viên phụ trách',
    title_tour          VARCHAR(255) NULL COMMENT 'Tên tour',
    description         TEXT NULL COMMENT 'Mô tả chi tiết tour',
    date_tour           DATE NULL COMMENT 'Ngày bắt đầu tour',
    date_end_tour       DATE NULL COMMENT 'Ngày kết thúc tour',
    located             VARCHAR(255) NULL COMMENT 'Địa điểm tour',
    vehicle             VARCHAR(50) NULL COMMENT 'Phương tiện: Xe buýt, Máy bay,...',
    comparating_price   DECIMAL(10,2) NULL COMMENT 'Giá gốc (để so sánh giảm giá)',
    discount            FLOAT NULL COMMENT 'Phần trăm giảm giá',
    price               DECIMAL(10,2) NULL COMMENT 'Giá tour hiện tại',
    total               INT NULL COMMENT 'Tổng số lượng vé',
    status              INT NULL DEFAULT 1 COMMENT 'Trạng thái: 0=Ẩn, 1=Hiện, 2=Đang đi',
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày tạo',
    deleted_at          DATETIME NULL COMMENT 'Ngày xóa mềm',
    image_urls          JSON NULL COMMENT 'Danh sách URL ảnh tour (lưu dạng JSON array)',

    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories(category_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_items_employee FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. BẢNG ORDERS (Đơn đặt tour)
-- ============================================================
CREATE TABLE IF NOT EXISTS orders (
    order_id        INT AUTO_INCREMENT PRIMARY KEY,
    date            DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày đặt đơn',
    item_id         INT NULL COMMENT 'Tour được đặt',
    user_id         INT NULL COMMENT 'Người đặt tour',
    status          INT NULL DEFAULT 0 COMMENT 'Trạng thái: 0=Đợi, 1=Đang đi, 2=Đã đi, 3=Hủy',
    amount_ticket   INT NULL COMMENT 'Số lượng vé đặt',
    deleted_at      DATETIME NULL COMMENT 'Ngày xóa mềm',
    address         VARCHAR(500) NULL COMMENT 'Địa chỉ nhận',

    CONSTRAINT fk_orders_item FOREIGN KEY (item_id) REFERENCES items(item_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 8. BẢNG CARTS (Giỏ hàng)
-- ============================================================
CREATE TABLE IF NOT EXISTS carts (
    cart_id         INT AUTO_INCREMENT PRIMARY KEY,
    created_at      DATE DEFAULT (CURRENT_DATE) COMMENT 'Ngày tạo giỏ hàng',
    account_id      INT NULL COMMENT 'Tài khoản sở hữu giỏ hàng',

    CONSTRAINT fk_carts_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 9. BẢNG TRUNG GIAN: ITEM_CARTS (Giỏ hàng chứa nhiều tour)
-- Quan hệ ManyToMany giữa Cart và Item
-- ============================================================
CREATE TABLE IF NOT EXISTS item_carts (
    cart_id     INT NOT NULL,
    item_id     INT NOT NULL,
    PRIMARY KEY (cart_id, item_id),

    CONSTRAINT fk_item_carts_cart FOREIGN KEY (cart_id) REFERENCES carts(cart_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_carts_item FOREIGN KEY (item_id) REFERENCES items(item_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 10. BẢNG PROMOTIONS (Khuyến mãi / Voucher)
-- ============================================================
CREATE TABLE IF NOT EXISTS promotions (
    promotion_id        INT AUTO_INCREMENT PRIMARY KEY,
    percent_decrease    DOUBLE NULL COMMENT 'Phần trăm giảm giá (VD: 10.5 = giảm 10.5%)',
    code                VARCHAR(100) UNIQUE COMMENT 'Mã voucher (duy nhất)',
    category_id         INT NULL COMMENT 'Áp dụng cho danh mục nào',
    start_date          DATE NULL COMMENT 'Ngày bắt đầu khuyến mãi',
    end_date            DATE NULL COMMENT 'Ngày kết thúc khuyến mãi',
    title               VARCHAR(50) NULL COMMENT 'Tiêu đề khuyến mãi',
    description         VARCHAR(255) NULL COMMENT 'Mô tả chi tiết',
    deleted_at          DATETIME NULL COMMENT 'Ngày xóa mềm',

    CONSTRAINT fk_promotions_category FOREIGN KEY (category_id) REFERENCES categories(category_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 11. BẢNG TRUNG GIAN: USER_PROMOTIONS (User sử dụng Promotion)
-- Quan hệ ManyToMany giữa User và Promotion
-- ============================================================
CREATE TABLE IF NOT EXISTS user_promotions (
    user_id         INT NOT NULL,
    promotion_id    INT NOT NULL,
    PRIMARY KEY (user_id, promotion_id),

    CONSTRAINT fk_user_promotions_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_user_promotions_promotion FOREIGN KEY (promotion_id) REFERENCES promotions(promotion_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 12. BẢNG REVIEWS (Đánh giá tour)
-- ============================================================
CREATE TABLE IF NOT EXISTS reviews (
    review_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL COMMENT 'Người đánh giá',
    rating      DOUBLE NULL COMMENT 'Điểm đánh giá (VD: 4.5)',
    comment     VARCHAR(255) NULL COMMENT 'Nội dung bình luận',
    image_url   VARCHAR(500) NULL COMMENT 'URL ảnh đánh giá',
    rate_date   DATETIME NULL COMMENT 'Ngày đánh giá',
    item_id     INT NOT NULL COMMENT 'Tour được đánh giá',

    -- Mỗi user chỉ đánh giá 1 lần cho mỗi item
    UNIQUE KEY uq_user_item (user_id, item_id),

    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_reviews_item FOREIGN KEY (item_id) REFERENCES items(item_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 13. BẢNG CONTENTS (Bài viết / Blog)
-- ============================================================
CREATE TABLE IF NOT EXISTS contents (
    content_id      INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(255) NULL COMMENT 'Tiêu đề bài viết',
    content         LONGTEXT NULL COMMENT 'Nội dung bài viết (HTML)',
    employee_id     INT NULL COMMENT 'Nhân viên viết bài',
    created_at      DATETIME NULL COMMENT 'Ngày tạo',
    published_at    DATETIME NULL COMMENT 'Ngày xuất bản',
    status          INT NULL DEFAULT 1 COMMENT 'Trạng thái: 0=Đã xuất bản, 1=Nháp, 2=Ẩn',
    deleted_at      DATETIME NULL COMMENT 'Ngày xóa mềm',
    image_url       VARCHAR(500) NULL COMMENT 'URL ảnh bài viết',

    CONSTRAINT fk_contents_employee FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 14. BẢNG SETTINGS (Cài đặt hệ thống)
-- ============================================================
CREATE TABLE IF NOT EXISTS settings (
    setting_id          INT AUTO_INCREMENT PRIMARY KEY,
    company_name        VARCHAR(255) NULL COMMENT 'Tên công ty',
    company_tax         VARCHAR(255) NULL COMMENT 'Mã số thuế',
    company_address     TEXT NULL COMMENT 'Địa chỉ công ty',
    phone               VARCHAR(15) NULL COMMENT 'Số điện thoại công ty',
    company_email       VARCHAR(255) NULL COMMENT 'Email công ty',
    url_logo            VARCHAR(255) NULL COMMENT 'URL logo công ty',
    account_id          INT NULL COMMENT 'Admin quản lý cài đặt',

    CONSTRAINT fk_settings_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 15. BẢNG ADMIN_PERMISSIONS (Quyền quản trị)
-- ============================================================
CREATE TABLE IF NOT EXISTS admin_permissions (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(255) NULL COMMENT 'Tên quyền: MANAGE_TOUR, MANAGE_USER,...'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 16. BẢNG TRUNG GIAN: ADMIN_ROLE_PERMISSIONS
-- Quan hệ ManyToMany giữa Setting (Admin) và AdminPermission
-- ============================================================
CREATE TABLE IF NOT EXISTS admin_role_permissions (
    admin_id        INT NOT NULL COMMENT 'ID của Setting (admin)',
    permission_id   INT NOT NULL COMMENT 'ID của Permission',
    PRIMARY KEY (admin_id, permission_id),

    CONSTRAINT fk_arp_admin FOREIGN KEY (admin_id) REFERENCES settings(setting_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_arp_permission FOREIGN KEY (permission_id) REFERENCES admin_permissions(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- DỮ LIỆU MẪU (SAMPLE DATA)
-- ============================================================

-- Tài khoản admin mặc định
INSERT INTO accounts (email, password, is_admin_root, role, status, point) VALUES
('admin@travelgo.com', '$2a$10$DummyHashedPasswordForAdmin', 1, 'ADMIN', 'ACTIVE', 0);

-- Tài khoản user mẫu
INSERT INTO accounts (email, password, is_admin_root, role, status, point) VALUES
('user@gmail.com', '$2a$10$DummyHashedPasswordForUser', 0, 'USER', 'ACTIVE', 100);

-- User mẫu
INSERT INTO users (username, fullname, date_of_birth, phone_number, account_id, user_rank) VALUES
('nguyenvana', 'Nguyễn Văn A', '1995-06-15', '0901234567', 2, 'BRONZE');

-- Danh mục mẫu
INSERT INTO categories (category_name, description, status, created_at) VALUES
('Du lịch biển', 'Các tour du lịch biển đảo', 1, NOW()),
('Du lịch núi', 'Các tour trekking, leo núi', 1, NOW()),
('Du lịch văn hóa', 'Khám phá văn hóa địa phương', 1, NOW());

-- Employee mẫu
INSERT INTO employees (full_name, phone_number, date_of_birth, gender, account_id, description) VALUES
('Trần Văn B', '0987654321', '1990-03-20', 'NAM', 1, 'Hướng dẫn viên giàu kinh nghiệm');

-- Settings mẫu
INSERT INTO settings (company_name, company_tax, company_address, phone, company_email, url_logo, account_id) VALUES
('TravelGo', '0123456789', '123 Đường ABC, Quận 1, TP.HCM', '02812345678', 'contact@travelgo.com', NULL, 1);