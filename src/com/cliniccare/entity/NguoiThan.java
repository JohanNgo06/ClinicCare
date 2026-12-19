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
public class NguoiThan {
        private int maNguoiThan;
    private String maBenhNhan;
    private String hoTen;
    private String quanHe;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String sdt;
    private String email;
    private String tienSuDiUng;

    public NguoiThan() {
    }

    public NguoiThan(int maNguoiThan, String maBenhNhan, String hoTen, String quanHe,
                     LocalDate ngaySinh, String gioiTinh, String sdt,
                     String email, String tienSuDiUng) {
        this.maNguoiThan = maNguoiThan;
        this.maBenhNhan = maBenhNhan;
        this.hoTen = hoTen;
        this.quanHe = quanHe;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.sdt = sdt;
        this.email = email;
        this.tienSuDiUng = tienSuDiUng;
    }

    public int getMaNguoiThan() { return maNguoiThan; }
    public void setMaNguoiThan(int maNguoiThan) { this.maNguoiThan = maNguoiThan; }

    public String getMaBenhNhan() { return maBenhNhan; }
    public void setMaBenhNhan(String maBenhNhan) { this.maBenhNhan = maBenhNhan; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getQuanHe() { return quanHe; }
    public void setQuanHe(String quanHe) { this.quanHe = quanHe; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTienSuDiUng() { return tienSuDiUng; }
    public void setTienSuDiUng(String tienSuDiUng) { this.tienSuDiUng = tienSuDiUng; }
}