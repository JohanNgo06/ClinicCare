USE master;
GO

IF EXISTS (SELECT name FROM sys.databases WHERE name = N'ClinicCareDB')
BEGIN
    ALTER DATABASE ClinicCareDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE ClinicCareDB;
END
GO

CREATE DATABASE ClinicCareDB;
GO

USE ClinicCareDB;
GO

-- =========================================================================
-- 1. NHÓM TÀI KHOẢN & PHÂN QUYỀN
-- =========================================================================
CREATE TABLE TaiKhoan (
    MaTaiKhoan INT IDENTITY(1,1) PRIMARY KEY,
    Email VARCHAR(100) NOT NULL UNIQUE,
    MatKhau VARCHAR(255) NOT NULL,
    VaiTro VARCHAR(20) NOT NULL CHECK (VaiTro IN ('BENH_NHAN', 'BAC_SI', 'LE_TAN', 'ADMIN')),
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG' CHECK (TrangThai IN ('HOAT_DONG', 'BI_KHOA')),
    MaOTP VARCHAR(10) NULL,
    HanOTP DATETIME NULL,
    NgayTao DATETIME NOT NULL DEFAULT GETDATE()
);

-- =========================================================================
-- 2. NHÓM BỆNH NHÂN & NGƯỜI THÂN
-- =========================================================================
CREATE TABLE BenhNhan (
    MaBenhNhan VARCHAR(20) PRIMARY KEY,
    MaTaiKhoan INT NULL UNIQUE FOREIGN KEY REFERENCES TaiKhoan(MaTaiKhoan),
    HoTen NVARCHAR(100) NOT NULL,
    NgaySinh DATE NULL,
    GioiTinh NVARCHAR(10) NULL,
    SoDienThoai VARCHAR(15) NOT NULL,
    CCCD VARCHAR(20) NULL,
    DiaChi NVARCHAR(255) NULL,
    NhomMau VARCHAR(5) NULL,
    TienSuDiUng NVARCHAR(255) NULL,
    BenhNen NVARCHAR(255) NULL
);

CREATE TABLE NguoiThan (
    MaNguoiThan INT IDENTITY(1,1) PRIMARY KEY,
    MaBenhNhan VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BenhNhan(MaBenhNhan) ON DELETE CASCADE,
    HoTen NVARCHAR(100) NOT NULL,
    QuanHe NVARCHAR(30) NOT NULL,
    NgaySinh DATE NULL,
    GioiTinh NVARCHAR(10) NULL,
    SoDienThoai VARCHAR(15) NULL
);

-- =========================================================================
-- 3. NHÓM CHUYÊN KHOA, NHÂN SỰ & BÁC SĨ
-- =========================================================================
CREATE TABLE ChuyenKhoa (
    MaChuyenKhoa VARCHAR(20) PRIMARY KEY,
    TenChuyenKhoa NVARCHAR(100) NOT NULL UNIQUE,
    MoTa NVARCHAR(255) NULL,
    GiaKhamCoBan DECIMAL(18,2) NOT NULL DEFAULT 150000,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG'
);

CREATE TABLE NhanVien (
    MaNhanVien VARCHAR(20) PRIMARY KEY,
    MaTaiKhoan INT NOT NULL UNIQUE FOREIGN KEY REFERENCES TaiKhoan(MaTaiKhoan),
    HoTen NVARCHAR(100) NOT NULL,
    NgaySinh DATE NULL,
    GioiTinh NVARCHAR(10) NULL,
    SoDienThoai VARCHAR(15) NOT NULL,
    ChucVu NVARCHAR(50) NOT NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG'
);

CREATE TABLE BacSi (
    MaBacSi VARCHAR(20) PRIMARY KEY,
    MaNhanVien VARCHAR(20) NOT NULL UNIQUE FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    MaChuyenKhoa VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES ChuyenKhoa(MaChuyenKhoa),
    HocVi NVARCHAR(50) NULL,
    SoNamKinhNghiem INT NOT NULL DEFAULT 1,
    PhongKham NVARCHAR(50) NULL,
    GioiThieu NVARCHAR(500) NULL,
    DiemDanhGiaTB DECIMAL(3,2) NOT NULL DEFAULT 5.0
);

-- =========================================================================
-- 4. NHÓM CẤU HÌNH SLOT, LỊCH LÀM VIỆC, LỊCH HẸN & HÀNG ĐỢI
-- =========================================================================
CREATE TABLE CauHinhSlot (
    MaCauHinh INT IDENTITY(1,1) PRIMARY KEY,
    ThoiLuongSlotPhut INT NOT NULL DEFAULT 30,
    SoBenhNhanToiDaMoiSlot INT NOT NULL DEFAULT 2,
    GioBatDauSang TIME NOT NULL DEFAULT '07:30:00',
    GioKetThucSang TIME NOT NULL DEFAULT '11:30:00',
    GioBatDauChieu TIME NOT NULL DEFAULT '13:30:00',
    GioKetThucChieu TIME NOT NULL DEFAULT '17:00:00',
    ThoiGianHuyTruocGio INT NOT NULL DEFAULT 2,
    TyLeTienCoc INT NOT NULL DEFAULT 30
);

CREATE TABLE LichLamViec (
    MaLichLamViec INT IDENTITY(1,1) PRIMARY KEY,
    MaBacSi VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BacSi(MaBacSi),
    NgayLamViec DATE NOT NULL,
    CaLamViec NVARCHAR(20) NOT NULL, -- SANG / CHIEU / CA_NGAY
    GioBatDau TIME NOT NULL,
    GioKetThuc TIME NOT NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'DANG_HOAT_DONG'
);

CREATE TABLE LichHen (
    MaLichHen VARCHAR(20) PRIMARY KEY,
    MaBenhNhan VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BenhNhan(MaBenhNhan),
    MaNguoiThan INT NULL FOREIGN KEY REFERENCES NguoiThan(MaNguoiThan),
    MaBacSi VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BacSi(MaBacSi),
    NgayKham DATE NOT NULL,
    GioKham TIME NOT NULL,
    LoaiDatLich VARCHAR(20) NOT NULL DEFAULT 'ONLINE' CHECK (LoaiDatLich IN ('ONLINE', 'WALK_IN')),
    TrieuChung NVARCHAR(500) NULL,
    MaQR VARCHAR(100) NULL UNIQUE,
    TienCoc DECIMAL(18,2) NOT NULL DEFAULT 0,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET'
        CHECK (TrangThai IN ('CHO_DUYET', 'DA_XAC_NHAN', 'DA_CHECK_IN', 'DANG_KHAM', 'HOAN_TAT', 'DA_HUY')),
    LyDoHuy NVARCHAR(255) NULL,
    NgayTao DATETIME NOT NULL DEFAULT GETDATE()
);

CREATE TABLE HangDoiKham (
    MaHangDoi INT IDENTITY(1,1) PRIMARY KEY,
    MaLichHen VARCHAR(20) NOT NULL UNIQUE FOREIGN KEY REFERENCES LichHen(MaLichHen),
    MaBacSi VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BacSi(MaBacSi),
    SoThuTu INT NOT NULL,
    NgayKham DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    ThoiGianCheckIn DATETIME NOT NULL DEFAULT GETDATE(),
    UuTien BIT NOT NULL DEFAULT 0,
    TrangThai VARCHAR(25) NOT NULL DEFAULT 'DANG_CHO'
        CHECK (TrangThai IN ('DANG_CHO', 'DANG_KHAM', 'CHO_KET_QUA_CLS', 'HOAN_TAT', 'BO_QUA'))
);

-- =========================================================================
-- 5. NHÓM KHÁM BỆNH & CẬN LÂM SÀNG (CLS)
-- =========================================================================
CREATE TABLE PhieuKham (
    MaPhieuKham VARCHAR(20) PRIMARY KEY,
    MaLichHen VARCHAR(20) NOT NULL UNIQUE FOREIGN KEY REFERENCES LichHen(MaLichHen),
    MaBenhNhan VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BenhNhan(MaBenhNhan),
    MaBacSi VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BacSi(MaBacSi),
    NgayKham DATETIME NOT NULL DEFAULT GETDATE(),
    Mach INT NULL,
    NhietDo DECIMAL(4,1) NULL,
    HuyetAp VARCHAR(20) NULL,
    CanNang DECIMAL(5,2) NULL,
    ChieuCao DECIMAL(5,2) NULL,
    TrieuChungLamSang NVARCHAR(500) NULL,
    ChanDoan NVARCHAR(500) NULL,
    LoiDanBacSi NVARCHAR(500) NULL,
    NgayTaiKham DATE NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'DANG_KHAM'
        CHECK (TrangThai IN ('DANG_KHAM', 'CHO_CLS', 'HOAN_TAT'))
);

CREATE TABLE DichVuCLS (
    MaDichVu VARCHAR(20) PRIMARY KEY,
    TenDichVu NVARCHAR(150) NOT NULL,
    LoaiDichVu NVARCHAR(50) NOT NULL,
    DonGia DECIMAL(18,2) NOT NULL,
    PhongThucHien NVARCHAR(50) NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG'
);

CREATE TABLE ChiDinhCLS (
    MaChiDinh INT IDENTITY(1,1) PRIMARY KEY,
    MaPhieuKham VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES PhieuKham(MaPhieuKham),
    MaDichVu VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES DichVuCLS(MaDichVu),
    YeuCauChiTiet NVARCHAR(255) NULL,
    KetQua NVARCHAR(500) NULL,
    KetLuan NVARCHAR(255) NULL,
    TrangThai VARCHAR(25) NOT NULL DEFAULT 'CHO_THUC_HIEN'
        CHECK (TrangThai IN ('CHO_THUC_HIEN', 'DA_CO_KET_QUA')),
    ThoiGianChiDinh DATETIME NOT NULL DEFAULT GETDATE(),
    ThoiGianCoKetQua DATETIME NULL
);

-- =========================================================================
-- 6. NHÓM KHO THUỐC THEO LÔ (FEFO) & ĐƠN THUỐC
-- =========================================================================
CREATE TABLE Thuoc (
    MaThuoc VARCHAR(20) PRIMARY KEY,
    TenThuoc NVARCHAR(150) NOT NULL,
    HoatChat NVARCHAR(150) NULL,
    DonViTinh NVARCHAR(30) NOT NULL,
    CachDungMacDinh NVARCHAR(255) NULL,
    DonGiaBan DECIMAL(18,2) NOT NULL,
    TonToiThieu INT NOT NULL DEFAULT 20,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'DANG_KINH_DOANH'
);

CREATE TABLE LoThuoc (
    MaLo VARCHAR(20) PRIMARY KEY,
    MaThuoc VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES Thuoc(MaThuoc),
    SoLo VARCHAR(50) NOT NULL,
    NgayNhap DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    HanSuDung DATE NOT NULL,
    SoLuongNhap INT NOT NULL,
    SoLuongTon INT NOT NULL,
    GiaNhap DECIMAL(18,2) NOT NULL
);

CREATE TABLE DonThuoc (
    MaDonThuoc VARCHAR(20) PRIMARY KEY,
    MaPhieuKham VARCHAR(20) NOT NULL UNIQUE FOREIGN KEY REFERENCES PhieuKham(MaPhieuKham),
    NgayKe DATETIME NOT NULL DEFAULT GETDATE(),
    LoiDanDonThuoc NVARCHAR(255) NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'CHUA_CAP_THUOC'
);

CREATE TABLE ChiTietDonThuoc (
    MaChiTiet INT IDENTITY(1,1) PRIMARY KEY,
    MaDonThuoc VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES DonThuoc(MaDonThuoc) ON DELETE CASCADE,
    MaThuoc VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES Thuoc(MaThuoc),
    MaLo VARCHAR(20) NULL FOREIGN KEY REFERENCES LoThuoc(MaLo),
    SoLuong INT NOT NULL,
    LieuDung NVARCHAR(200) NOT NULL,
    DonGia DECIMAL(18,2) NOT NULL
);

-- =========================================================================
-- 7. NHÓM THU NGÂN, ĐÁNH GIÁ & THÔNG BÁO
-- =========================================================================
CREATE TABLE HoaDon (
    MaHoaDon VARCHAR(20) PRIMARY KEY,
    MaPhieuKham VARCHAR(20) NOT NULL UNIQUE FOREIGN KEY REFERENCES PhieuKham(MaPhieuKham),
    MaNhanVienThuNgan VARCHAR(20) NULL FOREIGN KEY REFERENCES NhanVien(MaNhanVien),
    TienKham DECIMAL(18,2) NOT NULL DEFAULT 0,
    TienCLS DECIMAL(18,2) NOT NULL DEFAULT 0,
    TienThuoc DECIMAL(18,2) NOT NULL DEFAULT 0,
    TienCocDaTru DECIMAL(18,2) NOT NULL DEFAULT 0,
    TongThanhToan DECIMAL(18,2) NOT NULL DEFAULT 0,
    PhuongThucTT NVARCHAR(30) NULL, -- TIEN_MAT / CHUYEN_KHOAN_QR
    TrangThai VARCHAR(25) NOT NULL DEFAULT 'CHUA_THANH_TOAN'
        CHECK (TrangThai IN ('CHUA_THANH_TOAN', 'DA_THANH_TOAN')),
    NgayThanhToan DATETIME NULL
);

CREATE TABLE DanhGia (
    MaDanhGia INT IDENTITY(1,1) PRIMARY KEY,
    MaPhieuKham VARCHAR(20) NOT NULL UNIQUE FOREIGN KEY REFERENCES PhieuKham(MaPhieuKham),
    MaBenhNhan VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BenhNhan(MaBenhNhan),
    MaBacSi VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES BacSi(MaBacSi),
    SoSao INT NOT NULL CHECK (SoSao BETWEEN 1 AND 5),
    NoiDung NVARCHAR(500) NULL,
    TrangThaiDuyet VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET'
        CHECK (TrangThaiDuyet IN ('CHO_DUYET', 'DA_DUYET', 'DA_AN')),
    NgayDanhGia DATETIME NOT NULL DEFAULT GETDATE()
);

CREATE TABLE ThongBao (
    MaThongBao INT IDENTITY(1,1) PRIMARY KEY,
    MaTaiKhoan INT NOT NULL FOREIGN KEY REFERENCES TaiKhoan(MaTaiKhoan),
    TieuDe NVARCHAR(150) NOT NULL,
    NoiDung NVARCHAR(500) NOT NULL,
    DaDoc BIT NOT NULL DEFAULT 0,
    NgayTao DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- =========================================================================
-- 8. DỮ LIỆU MẪU ĐỂ CẢ 5 THÀNH VIÊN TEST NGAY
-- =========================================================================
INSERT INTO TaiKhoan (Email, MatKhau, VaiTro, TrangThai) VALUES
('admin@cliniccare.vn',      '123456', 'ADMIN',     'HOAT_DONG'), -- ID 1
('letan@cliniccare.vn',      '123456', 'LE_TAN',    'HOAT_DONG'), -- ID 2
('bacsi.hung@cliniccare.vn', '123456', 'BAC_SI',    'HOAT_DONG'), -- ID 3
('bacsi.lan@cliniccare.vn',  '123456', 'BAC_SI',    'HOAT_DONG'), -- ID 4
('benhnhan.quan@gmail.com',  '123456', 'BENH_NHAN', 'HOAT_DONG'), -- ID 5
('benhnhan.mai@gmail.com',   '123456', 'BENH_NHAN', 'HOAT_DONG'); -- ID 6

INSERT INTO ChuyenKhoa VALUES
('CK01', N'Nội tổng quát', N'Khám và điều trị các bệnh lý nội khoa tổng quát', 150000, 'HOAT_DONG'),
('CK02', N'Tim mạch',      N'Khám, siêu âm và điều trị bệnh lý tim mạch, huyết áp', 200000, 'HOAT_DONG'),
('CK03', N'Tai Mũi Họng',  N'Nội soi và điều trị các bệnh lý Tai - Mũi - Họng', 180000, 'HOAT_DONG'),
('CK04', N'Da liễu',       N'Khám và điều trị các bệnh lý về da', 170000, 'HOAT_DONG');

INSERT INTO NhanVien VALUES
('NV001', 1, N'Mạnh Văn Ngô',       '2006-05-16', N'Nam', '0901000001', N'Quản trị viên', 'HOAT_DONG'),
('NV002', 2, N'Hoàng Phương Thảo',  '2005-08-20', N'Nữ',  '0901000002', N'Lễ tân - Thu ngân', 'HOAT_DONG'),
('NV003', 3, N'Nguyễn Quốc Hùng',   '1985-03-12', N'Nam', '0901000003', N'Bác sĩ điều trị', 'HOAT_DONG'),
('NV004', 4, N'Trần Thị Ngọc Lan',  '1988-11-05', N'Nữ',  '0901000004', N'Bác sĩ điều trị', 'HOAT_DONG');

INSERT INTO BacSi VALUES
('BS001', 'NV003', 'CK01', N'BS.CKI',  12, N'Phòng 101 - Tầng 1', N'Chuyên gia điều trị bệnh lý tiêu hóa, hô hấp và nội tổng quát.', 4.9),
('BS002', 'NV004', 'CK02', N'ThS.BS',   9, N'Phòng 102 - Tầng 1', N'Tốt nghiệp Đại học Y Hà Nội, chuyên sâu tăng huyết áp và mạch vành.', 4.8);

INSERT INTO BenhNhan VALUES
('BN001', 5, N'Trần Minh Quân', '1998-04-15', N'Nam', '0912345678', '001098001234', N'Thanh Xuân, Hà Nội', 'O+', N'Không', N'Không'),
('BN002', 6, N'Lê Ngọc Mai',    '2001-09-22', N'Nữ',  '0987654321', '001301005678', N'Hà Đông, Hà Nội',    'A+', N'Dị ứng hải sản', N'Viêm mũi dị ứng');

INSERT INTO NguoiThan (MaBenhNhan, HoTen, QuanHe, NgaySinh, GioiTinh, SoDienThoai) VALUES
('BN001', N'Trần Bảo An', N'Con trai', '2021-06-10', N'Nam', '0912345678');

INSERT INTO CauHinhSlot (ThoiLuongSlotPhut, SoBenhNhanToiDaMoiSlot, GioBatDauSang, GioKetThucSang, GioBatDauChieu, GioKetThucChieu, ThoiGianHuyTruocGio, TyLeTienCoc)
VALUES (30, 2, '07:30:00', '11:30:00', '13:30:00', '17:00:00', 2, 30);

INSERT INTO LichLamViec (MaBacSi, NgayLamViec, CaLamViec, GioBatDau, GioKetThuc) VALUES
('BS001', CAST(GETDATE() AS DATE), N'CA_NGAY', '07:30:00', '17:00:00'),
('BS002', CAST(GETDATE() AS DATE), N'CA_NGAY', '07:30:00', '17:00:00');

INSERT INTO LichHen (MaLichHen, MaBenhNhan, MaNguoiThan, MaBacSi, NgayKham, GioKham, LoaiDatLich, TrieuChung, MaQR, TienCoc, TrangThai) VALUES
('LH001', 'BN001', NULL, 'BS001', CAST(GETDATE() AS DATE), '09:00:00', 'ONLINE', N'Đau họng, ho khan 3 ngày', 'QR-LH001-2026', 45000, 'DA_XAC_NHAN'),
('LH002', 'BN002', NULL, 'BS002', CAST(GETDATE() AS DATE), '08:30:00', 'ONLINE', N'Tức ngực nhẹ, hồi hộp',   'QR-LH002-2026', 60000, 'DA_CHECK_IN'),
('LH003', 'BN001', NULL, 'BS001', DATEADD(DAY, -2, CAST(GETDATE() AS DATE)), '10:00:00', 'ONLINE', N'Sốt nhẹ, mệt mỏi', 'QR-LH003-2026', 45000, 'HOAN_TAT');

INSERT INTO HangDoiKham (MaLichHen, MaBacSi, SoThuTu, NgayKham, UuTien, TrangThai) VALUES
('LH002', 'BS002', 1, CAST(GETDATE() AS DATE), 0, 'DANG_CHO');

INSERT INTO DichVuCLS VALUES
('DV01', N'Tổng phân tích tế bào máu ngoại vi', N'Xét nghiệm', 120000, N'Phòng XN 201', 'HOAT_DONG'),
('DV02', N'Siêu âm ổ bụng tổng quát',           N'Chẩn đoán hình ảnh', 180000, N'Phòng SA 202', 'HOAT_DONG'),
('DV03', N'Điện tâm đồ (ECG)',                  N'Thăm dò chức năng', 100000, N'Phòng TM 102', 'HOAT_DONG');

INSERT INTO Thuoc VALUES
('TH001', N'Paracetamol 500mg',  N'Paracetamol',  N'Viên', N'Uống 1 viên/lần khi sốt > 38.5 độ, cách nhau 4-6h', 2000, 50, 'DANG_KINH_DOANH'),
('TH002', N'Amoxicillin 500mg',  N'Amoxicillin',  N'Viên', N'Uống 1 viên x 2 lần/ngày sau ăn', 3500, 40, 'DANG_KINH_DOANH'),
('TH003', N'Oresol 245',         N'Glucose + Muối khoáng', N'Gói', N'Pha 1 gói với 200ml nước sôi để nguội', 4000, 30, 'DANG_KINH_DOANH');

INSERT INTO LoThuoc VALUES
('LO001', 'TH001', 'LOT-PARA-01', '2026-06-01', '2027-02-15', 200, 180, 1200),
('LO002', 'TH001', 'LOT-PARA-02', '2026-10-01', '2028-06-20', 300, 300, 1250),
('LO003', 'TH002', 'LOT-AMOX-01', '2026-08-15', '2027-05-10', 150, 140, 2200);

INSERT INTO PhieuKham (MaPhieuKham, MaLichHen, MaBenhNhan, MaBacSi, NgayKham, Mach, NhietDo, HuyetAp, CanNang, ChieuCao, TrieuChungLamSang, ChanDoan, LoiDanBacSi, TrangThai) VALUES
('PK001', 'LH003', 'BN001', 'BS001', DATEADD(DAY, -2, GETDATE()), 82, 37.8, '120/80', 65.0, 172.0, N'Viêm họng đỏ, sốt nhẹ', N'Viêm họng cấp (J02)', N'Uống nhiều nước ấm, kiêng đồ lạnh', 'HOAN_TAT');

INSERT INTO ChiDinhCLS (MaPhieuKham, MaDichVu, YeuCauChiTiet, KetQua, KetLuan, TrangThai, ThoiGianCoKetQua) VALUES
('PK001', 'DV01', N'Kiểm tra bạch cầu', N'WBC: 11.2 G/L, RBC: 4.9 T/L', N'Bạch cầu tăng nhẹ do viêm cấp', 'DA_CO_KET_QUA', DATEADD(DAY, -2, GETDATE()));

INSERT INTO DonThuoc VALUES
('DT001', 'PK001', DATEADD(DAY, -2, GETDATE()), N'Uống thuốc đúng giờ, tái khám nếu sốt kéo dài', 'DA_CAP_THUOC');

INSERT INTO ChiTietDonThuoc (MaDonThuoc, MaThuoc, MaLo, SoLuong, LieuDung, DonGia) VALUES
('DT001', 'TH001', 'LO001', 10, N'Sáng 1 viên, Tối 1 viên sau ăn', 2000),
('DT001', 'TH002', 'LO003', 10, N'Sáng 1 viên, Chiều 1 viên sau ăn', 3500);

INSERT INTO HoaDon VALUES
('HD001', 'PK001', 'NV002', 150000, 120000, 55000, 45000, 280000, NULL, 'CHUA_THANH_TOAN', NULL);

INSERT INTO DanhGia (MaPhieuKham, MaBenhNhan, MaBacSi, SoSao, NoiDung, TrangThaiDuyet) VALUES
('PK001', 'BN001', 'BS001', 5, N'Bác sĩ khám rất tận tâm, giải thích kỹ tình trạng bệnh.', 'CHO_DUYET');
GO


--Chỉnh sửa bảng người thân
USE ClinicCareDB;
GO

IF COL_LENGTH('dbo.NguoiThan', 'Email') IS NULL
    ALTER TABLE dbo.NguoiThan ADD Email VARCHAR(100) NULL;

IF COL_LENGTH('dbo.NguoiThan', 'TienSuDiUng') IS NULL
    ALTER TABLE dbo.NguoiThan ADD TienSuDiUng NVARCHAR(255) NULL;
GO