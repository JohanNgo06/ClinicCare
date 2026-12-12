/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.bus;

import com.cliniccare.dao.TaiKhoanDAO;
import com.cliniccare.entity.TaiKhoan;
import com.cliniccare.utils.SessionManager;
import com.cliniccare.utils.TrangThaiConstants;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
/**
 *
 * @author Manh Ngo
 */
public class TaiKhoanBUS {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    private static final Map<String, String> OTP_DANG_KY = new HashMap<>();
    private static final Map<String, Long> HAN_OTP_DANG_KY = new HashMap<>();

    public String xuLyDangNhap(String email, String matKhau) {
        if (email.isBlank() || matKhau.isBlank()) {
            return "Vui lòng nhập đầy đủ Email và Mật khẩu!";
        }
        try {
            TaiKhoan tk = taiKhoanDAO.dangNhap(email.trim(), matKhau);
            if (tk == null) {
                return "Email hoặc mật khẩu không chính xác!";
            }
            if ("BI_KHOA".equalsIgnoreCase(tk.getTrangThai())) {
                return "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Quản trị viên!";
            }
            SessionManager.setSession(
                    tk.getMaTaiKhoan(),
                    tk.getEmail(),
                    tk.getVaiTro(),
                    tk.getMaDinhDanh(),
                    tk.getHoTen()
            );
            return "OK";
        } catch (SQLException e) {
            return "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage();
        }
    }

    public String guiMaOTPDangKy(String email) {
        String mail = email.trim().toLowerCase();
        if (mail.isBlank()) {
            return "ERR:Vui lòng nhập Email trước khi gửi mã OTP!";
        }
        if (!mail.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return "ERR:Định dạng Email không hợp lệ!";
        }
        try {
            if (taiKhoanDAO.kiemTraEmailTonTai(mail)) {
                return "ERR:Email này đã được đăng ký tài khoản!";
            }
            String otp = String.format("%06d", new Random().nextInt(999999));
            OTP_DANG_KY.put(mail, otp);
            HAN_OTP_DANG_KY.put(mail, System.currentTimeMillis() + 5 * 60 * 1000L);
            return "OK:" + otp;
        } catch (SQLException e) {
            return "ERR:" + e.getMessage();
        }
    }

    public String xuLyDangKy(String hoTen, String sdt, String email, String maOTP,
                             String matKhau, String xacNhanMK, String ngaySinhStr, String gioiTinh) {
        String mail = email.trim().toLowerCase();
        if (hoTen.isBlank() || sdt.isBlank() || mail.isBlank() || maOTP.isBlank()
                || matKhau.isBlank() || ngaySinhStr.isBlank()) {
            return "Vui lòng điền đầy đủ tất cả các trường thông tin!";
        }
        if (!sdt.matches("^0\\d{9}$")) {
            return "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0!";
        }
        String otpDaGui = OTP_DANG_KY.get(mail);
        Long hanOTP = HAN_OTP_DANG_KY.get(mail);
        if (otpDaGui == null || !otpDaGui.equals(maOTP.trim())) {
            return "Mã OTP 6 số không chính xác! Vui lòng bấm 'Gửi mã OTP' để nhận mã.";
        }
        if (hanOTP == null || System.currentTimeMillis() > hanOTP) {
            return "Mã OTP đã hết hạn (quá 5 phút), vui lòng gửi lại mã mới!";
        }
        if (matKhau.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự!";
        }
        if (!matKhau.equals(xacNhanMK)) {
            return "Mật khẩu xác nhận không khớp!";
        }

        Date sqlNgaySinh;
        try {
            LocalDate ld = LocalDate.parse(ngaySinhStr.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            if (ld.isAfter(LocalDate.now())) {
                return "Ngày sinh không được lớn hơn ngày hiện tại!";
            }
            sqlNgaySinh = Date.valueOf(ld);
        } catch (DateTimeParseException e) {
            return "Ngày sinh phải nhập đúng định dạng dd/MM/yyyy (VD: 20/05/1995)!";
        }

        try {
            if (taiKhoanDAO.kiemTraEmailTonTai(mail)) {
                return "Email này đã được đăng ký tài khoản!";
            }
            boolean ok = taiKhoanDAO.dangKyBenhNhan(hoTen.trim(), sdt.trim(), mail, matKhau, sqlNgaySinh, gioiTinh);
            if (ok) {
                OTP_DANG_KY.remove(mail);
                HAN_OTP_DANG_KY.remove(mail);
                return "OK";
            }
            return "Đăng ký thất bại, vui lòng thử lại!";
        } catch (SQLException e) {
            return "Lỗi hệ thống: " + e.getMessage();
        }
    }

    public String guiMaOTP(String email) {
        if (email.isBlank()) {
            return "ERR:Vui lòng nhập Email đã đăng ký!";
        }
        try {
            if (!taiKhoanDAO.kiemTraEmailTonTai(email.trim())) {
                return "ERR:Email không tồn tại trong hệ thống!";
            }
            String otp = String.format("%06d", new Random().nextInt(999999));
            if (taiKhoanDAO.luuMaOTP(email.trim(), otp)) {
                return "OK:" + otp;
            }
            return "ERR:Không thể tạo mã OTP!";
        } catch (SQLException e) {
            return "ERR:" + e.getMessage();
        }
    }

    public String xacNhanDoiMatKhau(String email, String otp, String matKhauMoi, String xacNhanMKMoi) {
        if (email.isBlank() || otp.isBlank() || matKhauMoi.isBlank() || xacNhanMKMoi.isBlank()) {
            return "Vui lòng nhập đầy đủ Email, mã OTP, Mật khẩu mới và Xác nhận mật khẩu!";
        }
        if (matKhauMoi.length() < 6) {
            return "Mật khẩu mới phải có ít nhất 6 ký tự!";
        }
        if (!matKhauMoi.equals(xacNhanMKMoi)) {
            return "Xác nhận mật khẩu mới không khớp!";
        }
        try {
            boolean ok = taiKhoanDAO.datLaiMatKhau(email.trim(), otp.trim(), matKhauMoi);
            return ok ? "OK" : "Mã OTP không đúng hoặc đã hết hạn (quá 5 phút)!";
        } catch (SQLException e) {
            return "Lỗi hệ thống: " + e.getMessage();
        }
    }
}
