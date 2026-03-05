-- =========================
-- FASHOP - MySQL 8.0 schema (ĐÃ CHỈNH KHÔNG CÓ KÍCH THƯỚC)
-- =========================

CREATE DATABASE IF NOT EXISTS fashop
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE fashop;

DROP VIEW IF EXISTS v_doanh_thu_hd;
DROP TRIGGER IF EXISTS trg_cthd_before_ins;
DROP TABLE IF EXISTS chi_tiet_hoa_don;
DROP TABLE IF EXISTS hoa_don;
DROP TABLE IF EXISTS san_pham;
DROP TABLE IF EXISTS khach_hang;

CREATE TABLE IF NOT EXISTS users(
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS khach_hang (
  ma_kh       BIGINT PRIMARY KEY AUTO_INCREMENT,
  ho_ten      VARCHAR(150) NOT NULL,
  sdt         VARCHAR(20),
  email       VARCHAR(255) UNIQUE,
  dia_chi     VARCHAR(255),
  ngay_tao    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS san_pham (
  ma_sp        BIGINT PRIMARY KEY AUTO_INCREMENT,
  ten_sp       VARCHAR(200) NOT NULL,
  thuong_hieu  VARCHAR(100),
  mo_ta        TEXT,
  gia          DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (gia >= 0),
  gia_cu       DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (gia_cu >= 0),
  so_luong     INT NOT NULL DEFAULT 0 CHECK (so_luong >= 0),
  mau_sac      VARCHAR(50),
  hinh_anh     VARCHAR(255),
  danh_muc     VARCHAR(50),
  new_arrival  TINYINT(1) NOT NULL DEFAULT 0,
  trang_thai   TINYINT NOT NULL DEFAULT 1,
  ngay_tao     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_ten_sp (ten_sp),
  INDEX idx_trang_thai (trang_thai),
  INDEX idx_ngay_tao (ngay_tao),
  INDEX idx_danh_muc (danh_muc),
  INDEX idx_new (new_arrival)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS hoa_don (
  ma_hd         BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id       BIGINT,
  ma_kh         BIGINT,
  tong_tien     DECIMAL(14,2) NOT NULL DEFAULT 0 CHECK (tong_tien >= 0),
  phuong_thuc   VARCHAR(50),
  trang_thai    VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  ghi_chu       VARCHAR(255),
  ngay_lap      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_hd_user  FOREIGN KEY (user_id) REFERENCES users(id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT fk_hd_kh    FOREIGN KEY (ma_kh)  REFERENCES khach_hang(ma_kh)
    ON UPDATE CASCADE ON DELETE SET NULL,
  INDEX idx_trang_thai (trang_thai),
  INDEX idx_ngay_lap (ngay_lap)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS chi_tiet_hoa_don (
  ma_hd       BIGINT NOT NULL,
  ma_sp       BIGINT NOT NULL,
  so_luong    INT NOT NULL CHECK (so_luong > 0),
  don_gia     DECIMAL(12,2) NOT NULL CHECK (don_gia >= 0),
  thanh_tien  DECIMAL(14,2) AS (so_luong * don_gia) STORED,
  PRIMARY KEY (ma_hd, ma_sp),
  CONSTRAINT fk_cthd_hd FOREIGN KEY (ma_hd)
    REFERENCES hoa_don(ma_hd) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_cthd_sp FOREIGN KEY (ma_sp)
    REFERENCES san_pham(ma_sp) ON UPDATE CASCADE,
  INDEX idx_sp (ma_sp)
) ENGINE=InnoDB;

DELIMITER $$
CREATE TRIGGER trg_cthd_before_ins
BEFORE INSERT ON chi_tiet_hoa_don
FOR EACH ROW
BEGIN
  DECLARE cur_qty INT;
  SELECT so_luong INTO cur_qty
  FROM san_pham
  WHERE ma_sp = NEW.ma_sp
  FOR UPDATE;
  IF cur_qty IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'San pham khong ton tai';
  END IF;
  IF cur_qty < NEW.so_luong THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'So luong ton khong du';
  END IF;
  UPDATE san_pham
  SET so_luong = cur_qty - NEW.so_luong
  WHERE ma_sp = NEW.ma_sp;
END$$
DELIMITER ;

CREATE OR REPLACE VIEW v_doanh_thu_hd AS
SELECT hd.ma_hd, hd.ngay_lap, hd.tong_tien, hd.trang_thai,
       kh.ho_ten, kh.sdt
FROM hoa_don hd
LEFT JOIN khach_hang kh ON kh.ma_kh = hd.ma_kh;

INSERT INTO san_pham
(ten_sp, thuong_hieu, mo_ta, gia, gia_cu, so_luong, mau_sac, hinh_anh, danh_muc, new_arrival, trang_thai, ngay_tao)
VALUES
('Basic Tee Oversize', 'Acme', 'Áo thun phom rộng chất cotton mát', 199000, 0, 50, 'Trắng', '/assets/img/p1.jpg', 'men', 1, 1, NOW()),
('Denim Jacket', 'Acme', 'Áo khoác denim cổ điển', 599000, 799000, 40, 'Xanh', '/assets/img/p2.jpg', 'unisex', 0, 1, NOW() - INTERVAL 2 DAY),
('Classic Sneakers', 'Acme', 'Giày thể thao cổ điển', 899000, 0, 60, 'Trắng', '/assets/img/p3.jpg', 'men', 1, 1, NOW() - INTERVAL 1 DAY),
('Pleated Skirt', 'Acme', 'Chân váy xếp ly', 349000, 449000, 35, 'Đen', '/assets/img/p4.jpg', 'women', 0, 1, NOW() - INTERVAL 5 DAY),
('Linen Shirt', 'Acme', 'Áo sơ mi linen thoáng mát', 429000, 0, 45, 'Be', '/assets/img/p5.jpg', 'women', 0, 1, NOW() - INTERVAL 3 DAY),
('Slim Jeans', 'Acme', 'Quần jeans slim fit', 649000, 0, 55, 'Xanh', '/assets/img/p6.jpg', 'men', 0, 1, NOW() - INTERVAL 7 DAY),
('Hoodie Classic', 'UrbanWear', 'Áo hoodie form rộng chất nỉ ấm', 499000, 0, 70, 'Đen', '/assets/img/p7.jpg', 'unisex', 1, 1, NOW() - INTERVAL 1 DAY),
('Tote Bag Canvas', 'EcoStyle', 'Túi tote vải canvas bền đẹp', 189000, 0, 120, 'Be', '/assets/img/p8.jpg', 'accessories', 1, 1, NOW() - INTERVAL 2 DAY),
('Polo Shirt', 'Acme', 'Áo polo cotton co giãn', 259000, 329000, 80, 'Xanh navy', '/assets/img/p9.jpg', 'men', 0, 1, NOW() - INTERVAL 4 DAY),
('Maxi Dress', 'Bloom', 'Đầm maxi hoa nhí dáng dài', 559000, 0, 50, 'Hồng', '/assets/img/p10.jpg', 'women', 1, 1, NOW() - INTERVAL 1 DAY),
('Leather Belt', 'VintageCo', 'Thắt lưng da thật cao cấp', 299000, 0, 90, 'Nâu', '/assets/img/p11.jpg', 'men', 0, 1, NOW() - INTERVAL 10 DAY),
('Oversized Blazer', 'Acme', 'Áo blazer dáng rộng phong cách Hàn', 799000, 999000, 25, 'Be', '/assets/img/p12.jpg', 'women', 0, 1, NOW() - INTERVAL 6 DAY),
('Running Shoes', 'Acme', 'Giày chạy bộ nhẹ và êm', 749000, 0, 40, 'Xám', '/assets/img/p13.jpg', 'men', 1, 1, NOW() - INTERVAL 1 DAY),
('Denim Shorts', 'Acme', 'Quần short denim năng động', 299000, 399000, 60, 'Xanh nhạt', '/assets/img/p14.jpg', 'women', 0, 1, NOW() - INTERVAL 8 DAY),
('Crop Top Basic', 'Bloom', 'Áo crop top ngắn tay', 199000, 0, 100, 'Trắng', '/assets/img/p15.jpg', 'women', 1, 1, NOW() - INTERVAL 1 DAY),
('Bomber Jacket', 'Acme', 'Áo khoác bomber cá tính', 689000, 0, 45, 'Xanh rêu', '/assets/img/p16.jpg', 'unisex', 0, 1, NOW() - INTERVAL 3 DAY),
('Cardigan Knit', 'SoftWear', 'Áo cardigan len nhẹ ấm', 459000, 0, 30, 'Kem', '/assets/img/p17.jpg', 'women', 0, 1, NOW() - INTERVAL 9 DAY),
('Chino Pants', 'Acme', 'Quần chino vải dày dặn', 499000, 0, 50, 'Nâu đất', '/assets/img/p18.jpg', 'men', 0, 1, NOW() - INTERVAL 2 DAY),
('Bucket Hat', 'UrbanWear', 'Mũ bucket vải cotton', 159000, 0, 100, 'Đen', '/assets/img/p19.jpg', 'unisex', 1, 1, NOW() - INTERVAL 1 DAY),
('Tennis Skirt', 'Bloom', 'Chân váy tennis trẻ trung', 319000, 0, 70, 'Trắng', '/assets/img/p20.jpg', 'women', 1, 1, NOW());

INSERT INTO khach_hang (ho_ten, sdt, email, dia_chi) VALUES
('Nguyễn Văn A', '0900000001', 'a@example.com', 'Quy Nhơn'),
('Trần Thị B', '0900000002', 'b@example.com', 'Tuy Phước');
