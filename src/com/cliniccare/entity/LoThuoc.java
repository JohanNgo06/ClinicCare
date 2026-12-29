package com.cliniccare.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoThuoc(String maLo, String maThuoc, String soLo,
                      LocalDate ngayNhap, LocalDate hanSuDung,
                      int soLuongNhap, int soLuongTon, BigDecimal giaNhap) {
}