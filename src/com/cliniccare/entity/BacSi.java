package com.cliniccare.entity;

import java.math.BigDecimal;

public record BacSi(String maBacSi, String hoTen, String hocVi, String maChuyenKhoa,
        String tenChuyenKhoa, int soNamKinhNghiem, BigDecimal giaKham,
        BigDecimal diemDanhGia, int soDanhGia) {

    public String tenHienThi() {
        return hocVi == null || hocVi.isBlank() ? hoTen : hocVi + " " + hoTen;
    }
}
