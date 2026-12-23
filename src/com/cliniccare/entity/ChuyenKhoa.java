/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.entity;
import java.math.BigDecimal;
/**
 *
 * @author Manh Ngo
 */
public class ChuyenKhoa {
    private String maChuyenKhoa;
    private String tenChuyenKhoa;
    private String moTa;
    private BigDecimal giaKhamCoBan;
    private String trangThai;

    public ChuyenKhoa() {
    }

    public ChuyenKhoa(String maChuyenKhoa, String tenChuyenKhoa, String moTa,
                      BigDecimal giaKhamCoBan, String trangThai) {
        this.maChuyenKhoa = maChuyenKhoa;
        this.tenChuyenKhoa = tenChuyenKhoa;
        this.moTa = moTa;
        this.giaKhamCoBan = giaKhamCoBan;
        this.trangThai = trangThai;
    }

    public String getMaChuyenKhoa() { return maChuyenKhoa; }
    public void setMaChuyenKhoa(String maChuyenKhoa) { this.maChuyenKhoa = maChuyenKhoa; }

    public String getTenChuyenKhoa() { return tenChuyenKhoa; }
    public void setTenChuyenKhoa(String tenChuyenKhoa) { this.tenChuyenKhoa = tenChuyenKhoa; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public BigDecimal getGiaKhamCoBan() { return giaKhamCoBan; }
    public void setGiaKhamCoBan(BigDecimal giaKhamCoBan) { this.giaKhamCoBan = giaKhamCoBan; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return tenChuyenKhoa == null ? "" : tenChuyenKhoa;
    }
}
