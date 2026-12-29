package com.cliniccare.entity;

import java.math.BigDecimal;

public record Thuoc(String maThuoc, String tenThuoc, String hoatChat,
                    String donViTinh, String cachDungMacDinh,
                    BigDecimal donGiaBan, int tonToiThieu, String trangThai) {
    @Override public String toString() {
        return maThuoc + " – " + tenThuoc;
    }
}