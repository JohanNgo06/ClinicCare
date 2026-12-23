/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.entity;
import java.math.BigDecimal;
import java.time.LocalDate;
/**
 *
 * @author Manh Ngo
 */
public class NhanVien {
    // Cột gốc của dbo.NhanVien
    private String maNhanVien;
    private int maTaiKhoan;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String soDienThoai;
    private String chucVu;
    private String trangThai;

    // Trường lấy từ JOIN dbo.TaiKhoan
    private String email;
    private String vaiTro;
    private String trangThaiTaiKhoan;

    // Trường lấy từ LEFT JOIN dbo.BacSi & dbo.ChuyenKhoa
    private String maBacSi;
    private String maChuyenKhoa;
    private String tenChuyenKhoa;
    private String hocVi;
    private int soNamKinhNghiem;
    private String phongKham;
    private String gioiThieu;
    private BigDecimal diemDanhGiaTB;

    public NhanVien() {
    }

    public String getMaNhanVien() { return maNhanVien; }
    public void setMaNhanVien(String maNhanVien) { this.maNhanVien = maNhanVien; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public String getTrangThaiTaiKhoan() { return trangThaiTaiKhoan; }
    public void setTrangThaiTaiKhoan(String trangThaiTaiKhoan) { this.trangThaiTaiKhoan = trangThaiTaiKhoan; }

    public String getMaBacSi() { return maBacSi; }
    public void setMaBacSi(String maBacSi) { this.maBacSi = maBacSi; }

    public String getMaChuyenKhoa() { return maChuyenKhoa; }
    public void setMaChuyenKhoa(String maChuyenKhoa) { this.maChuyenKhoa = maChuyenKhoa; }

    public String getTenChuyenKhoa() { return tenChuyenKhoa; }
    public void setTenChuyenKhoa(String tenChuyenKhoa) { this.tenChuyenKhoa = tenChuyenKhoa; }

    public String getHocVi() { return hocVi; }
    public void setHocVi(String hocVi) { this.hocVi = hocVi; }

    public int getSoNamKinhNghiem() { return soNamKinhNghiem; }
    public void setSoNamKinhNghiem(int soNamKinhNghiem) { this.soNamKinhNghiem = soNamKinhNghiem; }

    public String getPhongKham() { return phongKham; }
    public void setPhongKham(String phongKham) { this.phongKham = phongKham; }

    public String getGioiThieu() { return gioiThieu; }
    public void setGioiThieu(String gioiThieu) { this.gioiThieu = gioiThieu; }

    public BigDecimal getDiemDanhGiaTB() { return diemDanhGiaTB; }
    public void setDiemDanhGiaTB(BigDecimal diemDanhGiaTB) { this.diemDanhGiaTB = diemDanhGiaTB; }

    public boolean isBacSi() {
        return "BAC_SI".equalsIgnoreCase(vaiTro);
    }

    public boolean isDangKhoa() {
        return !"HOAT_DONG".equalsIgnoreCase(trangThaiTaiKhoan);
    }

    public String getVaiTroHienThi() {
        if ("BAC_SI".equalsIgnoreCase(vaiTro)) {
            return "Bác sĩ";
        }
        if ("LE_TAN".equalsIgnoreCase(vaiTro)) {
            return "Lễ tân";
        }
        return "Quản trị viên";
    }

    public String getTrangThaiHienThi() {
        return isDangKhoa() ? "Bị khóa" : "Hoạt động";
    }
}
