USE travel_go;

DELIMITER $$

DROP PROCEDURE IF EXISTS GenerateClients$$

CREATE PROCEDURE GenerateClients()
BEGIN
    DECLARE i        INT DEFAULT 1;
    DECLARE j        INT;
    DECLARE v_account_id  INT;
    DECLARE v_user_id     INT;
    DECLARE v_point       INT;
    DECLARE v_rank        VARCHAR(50);
    DECLARE v_ho          VARCHAR(50);
    DECLARE v_ten         VARCHAR(100);
    DECLARE v_num_orders  INT;

    SET autocommit = 0;

    WHILE i <= 100 DO

        -- ------------------------------------------------
        -- Tính điểm & hạng thành viên
        -- ------------------------------------------------
        SET v_point = FLOOR(RAND() * 5000);

        SET v_rank = CASE
            WHEN v_point >= 3000 THEN 'DIAMOND'
            WHEN v_point >= 2000 THEN 'GOLD'
            WHEN v_point >= 1000 THEN 'SILVER'
            ELSE 'BRONZE'
        END;

        -- ------------------------------------------------
        -- Họ (10 họ phổ biến của người Việt)
        -- ------------------------------------------------
        SET v_ho = ELT(1 + FLOOR(RAND() * 10),
            'Nguyễn', 'Trần', 'Lê', 'Phạm', 'Hoàng',
            'Vũ', 'Phan', 'Võ', 'Đặng', 'Bùi');

        -- ------------------------------------------------
        -- Tên đệm + tên (15 tên thông dụng, xen kẽ nam/nữ)
        -- ------------------------------------------------
        SET v_ten = ELT(1 + FLOOR(RAND() * 15),
            'Văn An',    'Thị Bích',   'Văn Cường',  'Thị Dung',   'Văn Đức',
            'Thị Hằng',  'Văn Hùng',   'Thị Lan',    'Văn Minh',   'Thị Ngọc',
            'Văn Quang', 'Thị Trang',  'Văn Tuấn',   'Thị Uyên',   'Văn Vinh');

        -- ------------------------------------------------
        -- 1. INSERT ACCOUNTS
        -- ------------------------------------------------
        INSERT INTO accounts (
            email, password, is_admin_root, role,
            status, point, image_url
        ) VALUES (
            CONCAT('client', i, '@gmail.com'),
            '$2a$10$DummyHashedPasswordForUser',
            0,
            'USER',
            IF(RAND() < 0.9, 'ACTIVE', 'INACTIVE'),   -- 90% ACTIVE
            v_point,
            NULL
        );
        SET v_account_id = LAST_INSERT_ID();

        -- ------------------------------------------------
        -- 2. INSERT USERS
        -- ------------------------------------------------
        INSERT INTO users (
            username, fullname, date_of_birth,
            phone_number, account_id, user_rank
        ) VALUES (
            CONCAT('client', i),
            CONCAT(v_ho, ' ', v_ten),
            -- Tuổi ngẫu nhiên từ 18 → 55
            DATE_SUB(CURDATE(), INTERVAL (18 + FLOOR(RAND() * 38)) YEAR),
            -- Số điện thoại 10 số, đầu 03x / 07x / 08x / 09x
            CONCAT(
                ELT(1 + FLOOR(RAND() * 4), '03', '07', '08', '09'),
                LPAD(FLOOR(RAND() * 100000000), 8, '0')
            ),
            v_account_id,
            v_rank
        );
        SET v_user_id = LAST_INSERT_ID();

        -- ------------------------------------------------
        -- 3. INSERT ORDERS — chỉ 70 client đầu
        -- ------------------------------------------------
        IF i <= 70 THEN
            -- Mỗi client đặt 1 → 3 đơn tour
            SET v_num_orders = 1 + FLOOR(RAND() * 3);
            SET j = 1;

            WHILE j <= v_num_orders DO
                INSERT INTO orders (
                    date, item_id, user_id,
                    status, amount_ticket, address
                ) VALUES (
                    -- Đơn được đặt trong 180 ngày qua
                    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 180) DAY),
                    -- Tour ngẫu nhiên trong 500 tour đã sinh
                    1 + FLOOR(RAND() * 500),
                    v_user_id,
                    -- 0=Đợi, 1=Đang đi, 2=Đã đi, 3=Hủy
                    ELT(1 + FLOOR(RAND() * 4), 0, 1, 2, 3),
                    -- Mua 1 → 4 vé
                    1 + FLOOR(RAND() * 4),
                    ELT(1 + FLOOR(RAND() * 8),
                        '12 Nguyễn Huệ, Quận 1, TP.HCM',
                        '45 Lê Lợi, Quận Hải Châu, Đà Nẵng',
                        '78 Trần Phú, Nha Trang, Khánh Hòa',
                        '23 Điện Biên Phủ, Ba Đình, Hà Nội',
                        '56 Nguyễn Văn Cừ, Ninh Kiều, Cần Thơ',
                        '99 Lý Thường Kiệt, Hồng Bàng, Hải Phòng',
                        '34 Hùng Vương, TP. Huế, Thừa Thiên Huế',
                        '67 Hoàng Diệu, TP. Đà Lạt, Lâm Đồng')
                );
                SET j = j + 1;
            END WHILE;
        END IF;
        -- client 71 → 100 không có lệnh INSERT orders → thoả yêu cầu 30 chưa đặt

        SET i = i + 1;
    END WHILE;

    COMMIT;
    SET autocommit = 1;
END$$

DELIMITER ;

-- Thực thi
CALL GenerateClients();

-- Dọn dẹp
DROP PROCEDURE IF EXISTS GenerateClients;

-- ============================================================
-- Kiểm tra nhanh sau khi chạy
-- ============================================================

-- Tổng số client vừa tạo
SELECT COUNT(*) AS total_clients
FROM accounts
WHERE role = 'USER' AND email LIKE 'client%';

-- Phân bố hạng thành viên
SELECT user_rank, COUNT(*) AS so_luong
FROM users
WHERE username LIKE 'client%'
GROUP BY user_rank
ORDER BY FIELD(user_rank, 'DIAMOND', 'GOLD', 'SILVER', 'BRONZE');

-- Đếm client có đơn / chưa có đơn
SELECT
    has_order,
    COUNT(*) AS so_client
FROM (
    SELECT
        u.user_id,
        IF(COUNT(o.order_id) > 0, 'Có đặt tour', 'Chưa đặt tour') AS has_order
    FROM users u
    LEFT JOIN orders o ON u.user_id = o.user_id
    WHERE u.username LIKE 'client%'
    GROUP BY u.user_id
) t
GROUP BY has_order;