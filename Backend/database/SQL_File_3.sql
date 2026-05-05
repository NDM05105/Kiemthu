USE travel_go;
-- 1. Cập nhật Logo công ty (Thay cho giá trị NULL cũ)
-- UPDATE settings 
-- SET url_logo = 'https://www.vnas.vn/public/upload/files/29.9.2020/%E1%BA%A3nh%20vinayuuki%20vinh/04.10/06.10/10.10/%C4%91%E1%BA%A1i%20h%E1%BB%8Dc%20vinh/16.10/trang%20nh%C6%B0/ng%C3%A0y%2018.10/%C4%90%E1%BA%A1i%20h%20vinh/ng%C3%A0y%2030.10/th%C3%A1ng%2011/logo%2C/logo%2C%2C%2C/logo-hang-hang-khong-pacific-airlines-co-diem-gi-noi-bat-4.jpg' 
-- WHERE setting_id = 1;
-- 2. Tạo Procedure để sinh 500 tour tự động
DELIMITER $$
DROP PROCEDURE IF EXISTS Generate500Tours$$
CREATE PROCEDURE Generate500Tours()
BEGIN
    DECLARE i INT DEFAULT 1;
    WHILE i <= 500 DO
        INSERT INTO items (
            category_id, 
            employee_id, 
            title_tour, 
            description, 
            date_tour, 
            date_end_tour, 
            located, 
            vehicle, 
            comparating_price, 
            discount, 
            price, 
            total, 
            status, 
            image_urls
        ) 
        VALUES (
            FLOOR(1 + RAND() * 3), -- Ngẫu nhiên danh mục từ 1-3
            1, -- Gán cho nhân viên ID 1
            CONCAT('Siêu Tour: ', 
                ELT(FLOOR(1 + RAND() * 4), 'Khám phá', 'Nghỉ dưỡng', 'Trải nghiệm', 'Hành trình'), 
                ' vùng đất mới số ', i),
            CONCAT('Mô tả chi tiết cho tour du lịch thứ ', i, '. Trải nghiệm dịch vụ TravelGo đẳng cấp, tận hưởng trọn vẹn từng khoảnh khắc.'),
            DATE_ADD(CURDATE(), INTERVAL FLOOR(RAND() * 60) DAY), -- Ngày đi trong 60 ngày tới
            DATE_ADD(CURDATE(), INTERVAL FLOOR(61 + RAND() * 5) DAY),
            ELT(FLOOR(1 + RAND() * 6), 'Hà Nội', 'Đà Nẵng', 'Phú Quốc', 'Sapa', 'Nha Trang', 'Hà Giang'),
            ELT(FLOOR(1 + RAND() * 3), 'Máy bay', 'Xe khách', 'Tàu hỏa'),
            (2000000 + (RAND() * 8000000)), -- Giá gốc từ 2tr - 10tr
            10.0,
            (1800000 + (RAND() * 7200000)), -- Giá sau giảm
            20 + FLOOR(RAND() * 30),
            1,
            -- Link ảnh mẫu ngẫu nhiên từ Picsum (mỗi ID sẽ ra 1 ảnh khác nhau)
            CONCAT('["https://picsum.photos/seed/', i, '/800/600"]')
        );
        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;
-- 3. Thực thi sinh dữ liệu
CALL Generate500Tours();
-- 4. Xóa procedure sau khi xong
DROP PROCEDURE IF EXISTS Generate500Tours;