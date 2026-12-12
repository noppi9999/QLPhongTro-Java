-- =====================================================================
--  CSDL: QLPhongTro (Quản lý phòng trọ mini) - PHIÊN BẢN 2 cho XAMPP (MySQL / MariaDB)
--  Cách chạy: bật MySQL trong XAMPP Control Panel -> mở http://localhost/phpmyadmin
--             -> tab "Import" -> chọn file này -> Import   (hoặc dán vào tab "SQL" -> Go)
--  Ký hiệu: [MỚI] = bảng/cột mới so với bản C#     [SỬA] = đã chỉnh bản cũ
--  LƯU Ý: chạy script sẽ XÓA DB cũ cùng tên (chỉ dùng khi làm lại từ đầu).
--  Yêu cầu: MariaDB 10.2+ / MySQL 8.0.16+ (XAMPP bản mới đều đạt) để CHECK có hiệu lực.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS QLPhongTro;
CREATE DATABASE QLPhongTro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE QLPhongTro;

-- 1. Bảng PhongTro
CREATE TABLE PhongTro (
    MaPhong     VARCHAR(50)     NOT NULL PRIMARY KEY,   -- Mã phòng
    TenPhong    VARCHAR(50),                            -- Tên phòng
    DienTich    DOUBLE,                                 -- Diện tích (m2)
    GiaPhong    DECIMAL(10,0),                          -- Giá phòng / 1 tháng
    ToiDa       INT,                                    -- Số người tối đa
    HienTai     INT DEFAULT 0,                          -- Số người hiện tại
    TrangThai   VARCHAR(20),
    CONSTRAINT CK_PhongTro_TrangThai CHECK (TrangThai IN ('Đang thuê', 'Trống'))
) ENGINE=InnoDB;

-- 2. Bảng NguoiThue
CREATE TABLE NguoiThue (
    MaNguoi     VARCHAR(50)     NOT NULL PRIMARY KEY,   -- Mã người thuê
    Hoten       VARCHAR(50),                            -- Họ tên
    Sdt         VARCHAR(10),                            -- Số điện thoại
    Cccd        VARCHAR(15),                            -- CCCD
    DiaChi      VARCHAR(100)                            -- Địa chỉ thường trú
) ENGINE=InnoDB;

-- 3. Bảng HopDong
CREATE TABLE HopDong (
    MaHD        VARCHAR(50)     NOT NULL PRIMARY KEY,   -- Mã hợp đồng
    MaPhong     VARCHAR(50),                            -- Mã phòng (từ PhongTro)
    MaNguoi     VARCHAR(50),                            -- Mã người (từ NguoiThue)
    DayStart    DATETIME,                               -- Ngày bắt đầu
    DayEnd      DATETIME,                               -- Ngày kết thúc
    TrangThai   VARCHAR(20),
    TienCoc     DECIMAL(10,0),                          -- Tiền cọc
    CONSTRAINT FK_HopDong_PhongTro  FOREIGN KEY (MaPhong) REFERENCES PhongTro(MaPhong),
    CONSTRAINT FK_HopDong_NguoiThue FOREIGN KEY (MaNguoi) REFERENCES NguoiThue(MaNguoi),
    CONSTRAINT CK_HopDong_TrangThai CHECK (TrangThai IN ('Còn hạn', 'Hết hạn'))
) ENGINE=InnoDB;

-- 4. Bảng HoaDon   [SỬA] thêm TienPhong, DonGiaDien, DonGiaNuoc để lưu "giá tại thời điểm lập"
CREATE TABLE HoaDon (
    MaHoaDon    VARCHAR(50)     NOT NULL PRIMARY KEY,   -- Mã hóa đơn
    MaHD        VARCHAR(50),                            -- Mã hợp đồng (từ HopDong)
    MaPhong     VARCHAR(50),                            -- Mã phòng (từ PhongTro)
    ThoiGian    DATETIME,                               -- Hóa đơn của tháng/năm
    TienPhong   DECIMAL(10,0),                          -- [MỚI] Tiền phòng tại thời điểm lập
    DienCu      INT,                                    -- Số điện cũ
    DienMoi     INT,                                    -- Số điện mới
    DonGiaDien  DECIMAL(10,0),                          -- [MỚI] Đơn giá điện tại thời điểm lập
    NuocCu      INT,                                    -- Số khối nước cũ
    NuocMoi     INT,                                    -- Số khối nước mới
    DonGiaNuoc  DECIMAL(10,0),                          -- [MỚI] Đơn giá nước tại thời điểm lập
    PhiDV       INT,                                    -- Tiền dịch vụ (= tổng ChiTietDichVu)
    Tong        DECIMAL(10,0),                          -- Tổng tiền phải đóng
    TrangThai   VARCHAR(20),
    CONSTRAINT FK_HoaDon_HopDong  FOREIGN KEY (MaHD)    REFERENCES HopDong(MaHD),
    CONSTRAINT FK_HoaDon_PhongTro FOREIGN KEY (MaPhong) REFERENCES PhongTro(MaPhong),
    CONSTRAINT CK_HoaDon_TrangThai CHECK (TrangThai IN ('Đã thu', 'Chưa thu')),
    CONSTRAINT CK_HoaDon_DienMoi CHECK (DienMoi >= DienCu),
    CONSTRAINT CK_HoaDon_NuocMoi CHECK (NuocMoi >= NuocCu)
) ENGINE=InnoDB;

-- 5. Bảng TaiKhoan   [SỬA] thêm HoTen, VaiTro. MatKhau lưu mã băm BCrypt (60 ký tự)
CREATE TABLE TaiKhoan (
    MaTK          INT AUTO_INCREMENT PRIMARY KEY,
    TenDangNhap   VARCHAR(50)    NOT NULL UNIQUE,
    HoTen         VARCHAR(50)    NOT NULL,                   -- [MỚI] Họ tên hiển thị
    Email         VARCHAR(100)   NOT NULL UNIQUE,
    SoDienThoai   VARCHAR(11)    NOT NULL,
    MatKhau       VARCHAR(255)   NOT NULL,                   -- Mã băm BCrypt, KHÔNG lưu mật khẩu thô
    VaiTro        VARCHAR(20)    NOT NULL DEFAULT 'NhanVien',-- [MỚI] Phân quyền
    NgayTao       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT CK_TaiKhoan_VaiTro CHECK (VaiTro IN ('Admin', 'NhanVien'))
) ENGINE=InnoDB;

-- 6. Bảng DichVu   [SỬA] thêm DonVi
CREATE TABLE DichVu (
    MaDV        VARCHAR(50)     NOT NULL PRIMARY KEY,   -- Mã dịch vụ
    TenDV       VARCHAR(50),                            -- Tên dịch vụ
    DonGia      DECIMAL(10,0),                          -- Đơn giá
    DonVi       VARCHAR(20)                             -- [MỚI] Đơn vị tính (tháng, người, xe...)
) ENGINE=InnoDB;

-- 7. Bảng ChiTietDichVu   [SỬA] thêm SoLuong
CREATE TABLE ChiTietDichVu (
    MaHoaDon  VARCHAR(50) NOT NULL,
    MaDV      VARCHAR(50) NOT NULL,
    SoLuong   INT NOT NULL DEFAULT 1,                   -- [MỚI] Số lượng
    DonGia    DECIMAL(10,0),                            -- Đơn giá tại thời điểm lập hóa đơn
    PRIMARY KEY (MaHoaDon, MaDV),
    CONSTRAINT FK_CTDV_HoaDon FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon) ON DELETE CASCADE,
    CONSTRAINT FK_CTDV_DichVu FOREIGN KEY (MaDV)     REFERENCES DichVu(MaDV)
) ENGINE=InnoDB;

-- =====================  CÁC BẢNG MỚI  =====================

-- 8. Bảng CauHinh   [MỚI] Tham số hệ thống (đơn giá điện, nước...)
CREATE TABLE CauHinh (
    TenThamSo   VARCHAR(50)     NOT NULL PRIMARY KEY,   -- Tên tham số (VD: DonGiaDien)
    GiaTri      DECIMAL(10,0)   NOT NULL,               -- Giá trị
    MoTa        VARCHAR(100)                            -- Mô tả
) ENGINE=InnoDB;

-- 9. Bảng ThietBi   [MỚI] Thiết bị trong phòng
CREATE TABLE ThietBi (
    MaTB        VARCHAR(50)     NOT NULL,               -- Mã thiết bị
    MaPhong     VARCHAR(50)     NOT NULL,               -- Mã phòng (từ PhongTro)
    TenTB       VARCHAR(50)     NOT NULL,               -- Tên thiết bị
    SoLuong     INT             NOT NULL DEFAULT 1,     -- Số lượng
    TinhTrang   VARCHAR(20)     NOT NULL DEFAULT 'Tốt',
    NgayNhap    DATETIME        DEFAULT CURRENT_TIMESTAMP,
    GhiChu      VARCHAR(100),
    CONSTRAINT PK_ThietBi PRIMARY KEY (MaTB),
    CONSTRAINT FK_ThietBi_PhongTro FOREIGN KEY (MaPhong) REFERENCES PhongTro(MaPhong),
    CONSTRAINT CK_ThietBi_TinhTrang CHECK (TinhTrang IN ('Tốt', 'Hỏng', 'Đang sửa')),
    CONSTRAINT CK_ThietBi_SoLuong CHECK (SoLuong > 0)
) ENGINE=InnoDB;

-- 10. Bảng SuCo   [MỚI] Báo cáo sự cố / yêu cầu sửa chữa
CREATE TABLE SuCo (
    MaSuCo      VARCHAR(50)     NOT NULL,               -- Mã sự cố
    MaPhong     VARCHAR(50)     NOT NULL,               -- Phòng xảy ra sự cố
    MaNguoi     VARCHAR(50)     NULL,                   -- Người báo (có thể để trống)
    TieuDe      VARCHAR(100)    NOT NULL,               -- Tiêu đề ngắn
    MoTa        VARCHAR(255),                           -- Mô tả chi tiết
    NgayBao     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    NgayXong    DATETIME        NULL,                   -- Ngày xử lý xong
    ChiPhi      DECIMAL(10,0)   NOT NULL DEFAULT 0,     -- Chi phí sửa chữa
    TrangThai   VARCHAR(20)     NOT NULL DEFAULT 'Chờ xử lý',
    CONSTRAINT PK_SuCo PRIMARY KEY (MaSuCo),
    CONSTRAINT FK_SuCo_PhongTro  FOREIGN KEY (MaPhong) REFERENCES PhongTro(MaPhong),
    CONSTRAINT FK_SuCo_NguoiThue FOREIGN KEY (MaNguoi) REFERENCES NguoiThue(MaNguoi),
    CONSTRAINT CK_SuCo_TrangThai CHECK (TrangThai IN ('Chờ xử lý', 'Đang xử lý', 'Đã xong'))
) ENGINE=InnoDB;

-- 11. Bảng ThanhToan   [MỚI] Lịch sử thu tiền của hóa đơn
CREATE TABLE ThanhToan (
    MaTT        VARCHAR(50)     NOT NULL,               -- Mã thanh toán
    MaHoaDon    VARCHAR(50)     NOT NULL,               -- Hóa đơn được thu (từ HoaDon)
    NgayThu     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    SoTien      DECIMAL(10,0)   NOT NULL,               -- Số tiền thu
    HinhThuc    VARCHAR(20)     NOT NULL DEFAULT 'Tiền mặt',
    MaTK        INT             NULL,                   -- Người thu (từ TaiKhoan)
    GhiChu      VARCHAR(100),
    CONSTRAINT PK_ThanhToan PRIMARY KEY (MaTT),
    CONSTRAINT FK_ThanhToan_HoaDon   FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon),
    CONSTRAINT FK_ThanhToan_TaiKhoan FOREIGN KEY (MaTK)     REFERENCES TaiKhoan(MaTK),
    CONSTRAINT CK_ThanhToan_HinhThuc CHECK (HinhThuc IN ('Tiền mặt', 'Chuyển khoản')),
    CONSTRAINT CK_ThanhToan_SoTien CHECK (SoTien > 0)
) ENGINE=InnoDB;

-- =====================  DỮ LIỆU KHỞI TẠO TỐI THIỂU  =====================
-- (Dữ liệu mẫu đầy đủ do TV2 viết thêm - xem file phân công)

-- Tài khoản admin mặc định:  tên đăng nhập = admin   |   mật khẩu = admin123  (ĐỔI SAU KHI ĐĂNG NHẬP)
INSERT INTO TaiKhoan (TenDangNhap, HoTen, Email, SoDienThoai, MatKhau, VaiTro)
VALUES ('admin', 'Quản trị viên', 'admin@qlphongtro.local', '0900000000',
        '$2a$10$aX5Jgy.agEaqfnmBlza.p.ct4ekdmFzrLOrui4zBilv0jn4GlA9xK', 'Admin');

INSERT INTO CauHinh (TenThamSo, GiaTri, MoTa) VALUES
('DonGiaDien',    3500,  'Đơn giá điện (đồng/kWh)'),
('DonGiaNuoc',    20000, 'Đơn giá nước (đồng/m3)'),
('SoNgayCanhBao', 30,    'Cảnh báo hợp đồng sắp hết hạn trước bao nhiêu ngày');

INSERT INTO DichVu (MaDV, TenDV, DonGia, DonVi) VALUES
('DV01', 'Internet', 100000, 'tháng'),
('DV02', 'Rác sinh hoạt', 20000, 'tháng'),
('DV03', 'Gửi xe máy', 50000, 'xe');
