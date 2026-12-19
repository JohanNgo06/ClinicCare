/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.entity;

import java.time.LocalDate;
/**
 *
 * @author Manh Ngo
 */
public class BenhNhan {
     private String maBenhNhan;
    private Integer maTaiKhoan;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String sdt;
    private String email; // Đọc từ bảng dbo.TaiKhoan qua LEFT JOIN
    private String cccd;
    private String diaChi;
    private String nhomMau;
    private String tienSuDiUng;
    private String benhNen;

    public BenhNhan() {
    }

    public BenhNhan(String maBenhNhan, Integer maTaiKhoan, String hoTen, LocalDate ngaySinh,
                    String gioiTinh, String sdt, String email, String cccd, String diaChi,
                    String nhomMau, String tienSuDiUng, String benhNen) {
        this.maBenhNhan = maBenhNhan;
        this.maTaiKhoan = maTaiKhoan;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.sdt = sdt;
        this.email = email;
        this.cccd = cccd;
        this.diaChi = diaChi;
        this.nhomMau = nhomMau;
        this.tienSuDiUng = tienSuDiUng;
        this.benhNen = benhNen;
    }

    public String getMaBenhNhan() { return maBenhNhan; }
    public void setMaBenhNhan(String maBenhNhan) { this.maBenhNhan = maBenhNhan; }

    public Integer getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(Integer maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getNhomMau() { return nhomMau; }
    public void setNhomMau(String nhomMau) { this.nhomMau = nhomMau; }

    public String getTienSuDiUng() { return tienSuDiUng; }
    public void setTienSuDiUng(String tienSuDiUng) { this.tienSuDiUng = tienSuDiUng; }

    public String getBenhNen() { return benhNen; }
    public void setBenhNen(String benhNen) { this.benhNen = benhNen; }
}
