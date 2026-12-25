/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.entity;

import java.time.Duration;
import java.time.LocalTime;
/**
 *
 * @author Manh Ngo
 */
public class CauHinhSlot {
    private int maCauHinh;
    private int thoiLuongSlotPhut;
    private int soBenhNhanToiDaMoiSlot;
    private LocalTime gioBatDauSang;
    private LocalTime gioKetThucSang;
    private LocalTime gioBatDauChieu;
    private LocalTime gioKetThucChieu;
    private int thoiGianHuyTruocGio;
    private int tyLeTienCoc;

    public CauHinhSlot() {
    }

    public CauHinhSlot(int maCauHinh, int thoiLuongSlotPhut, int soBenhNhanToiDaMoiSlot,
                       LocalTime gioBatDauSang, LocalTime gioKetThucSang,
                       LocalTime gioBatDauChieu, LocalTime gioKetThucChieu,
                       int thoiGianHuyTruocGio, int tyLeTienCoc) {
        this.maCauHinh = maCauHinh;
        this.thoiLuongSlotPhut = thoiLuongSlotPhut;
        this.soBenhNhanToiDaMoiSlot = soBenhNhanToiDaMoiSlot;
        this.gioBatDauSang = gioBatDauSang;
        this.gioKetThucSang = gioKetThucSang;
        this.gioBatDauChieu = gioBatDauChieu;
        this.gioKetThucChieu = gioKetThucChieu;
        this.thoiGianHuyTruocGio = thoiGianHuyTruocGio;
        this.tyLeTienCoc = tyLeTienCoc;
    }

    public int getMaCauHinh() { return maCauHinh; }
    public void setMaCauHinh(int maCauHinh) { this.maCauHinh = maCauHinh; }

    public int getThoiLuongSlotPhut() { return thoiLuongSlotPhut; }
    public void setThoiLuongSlotPhut(int thoiLuongSlotPhut) { this.thoiLuongSlotPhut = thoiLuongSlotPhut; }

    public int getSoBenhNhanToiDaMoiSlot() { return soBenhNhanToiDaMoiSlot; }
    public void setSoBenhNhanToiDaMoiSlot(int soBenhNhanToiDaMoiSlot) { this.soBenhNhanToiDaMoiSlot = soBenhNhanToiDaMoiSlot; }

    public LocalTime getGioBatDauSang() { return gioBatDauSang; }
    public void setGioBatDauSang(LocalTime gioBatDauSang) { this.gioBatDauSang = gioBatDauSang; }

    public LocalTime getGioKetThucSang() { return gioKetThucSang; }
    public void setGioKetThucSang(LocalTime gioKetThucSang) { this.gioKetThucSang = gioKetThucSang; }

    public LocalTime getGioBatDauChieu() { return gioBatDauChieu; }
    public void setGioBatDauChieu(LocalTime gioBatDauChieu) { this.gioBatDauChieu = gioBatDauChieu; }

    public LocalTime getGioKetThucChieu() { return gioKetThucChieu; }
    public void setGioKetThucChieu(LocalTime gioKetThucChieu) { this.gioKetThucChieu = gioKetThucChieu; }

    public int getThoiGianHuyTruocGio() { return thoiGianHuyTruocGio; }
    public void setThoiGianHuyTruocGio(int thoiGianHuyTruocGio) { this.thoiGianHuyTruocGio = thoiGianHuyTruocGio; }

    public int getTyLeTienCoc() { return tyLeTienCoc; }
    public void setTyLeTienCoc(int tyLeTienCoc) { this.tyLeTienCoc = tyLeTienCoc; }

    public int tinhSoSlotSang() {
        return tinhSoSlot(gioBatDauSang, gioKetThucSang, thoiLuongSlotPhut);
    }

    public int tinhSoSlotChieu() {
        return tinhSoSlot(gioBatDauChieu, gioKetThucChieu, thoiLuongSlotPhut);
    }

    public int tinhTongSlotNgay() {
        return tinhSoSlotSang() + tinhSoSlotChieu();
    }

    public static int tinhSoSlot(LocalTime batDau, LocalTime ketThuc, int thoiLuongPhut) {
        if (batDau == null || ketThuc == null || thoiLuongPhut <= 0) {
            return 0;
        }
        long tongPhut = Duration.between(batDau, ketThuc).toMinutes();
        return tongPhut > 0 ? (int) (tongPhut / thoiLuongPhut) : 0;
    }
}
