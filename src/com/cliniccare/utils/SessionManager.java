package com.cliniccare.utils;

public class SessionManager {
    public static int maTaiKhoan;
    public static String email;
    public static String vaiTro;     // BENH_NHAN, BAC_SI, LE_TAN, ADMIN
    public static String maDinhDanh; // Lưu MaBenhNhan hoặc MaNhanVien tương ứng
    public static String hoTen;

    public static void setSession(int id, String userEmail, String role, String entityId, String fullName) {
        maTaiKhoan = id;
        email = userEmail;
        vaiTro = role;
        maDinhDanh = entityId;
        hoTen = fullName;
    }

    public static void clear() {
        maTaiKhoan = 0;
        email = null;
        vaiTro = null;
        maDinhDanh = null;
        hoTen = null;
    }

    public static boolean isLoggedIn() {
        return maTaiKhoan > 0 && vaiTro != null;
    }

    public static String getTenVaiTroHienThi() {
        if (vaiTro == null) return "Quản trị viên";
        switch (vaiTro) {
            case TrangThaiConstants.ROLE_BENH_NHAN: return "Bệnh nhân";
            case TrangThaiConstants.ROLE_BAC_SI:    return "Bác sĩ";
            case TrangThaiConstants.ROLE_LE_TAN:    return "Lễ tân / Thu ngân";
            case TrangThaiConstants.ROLE_ADMIN:     return "Quản trị viên";
            default: return vaiTro;
        }
    }
}