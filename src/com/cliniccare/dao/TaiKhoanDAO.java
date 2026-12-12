/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.TaiKhoan;
import com.cliniccare.utils.TrangThaiConstants;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
/**
 *
 * @author Manh Ngo
 */
public class TaiKhoanDAO {

    public TaiKhoan dangNhap(String email, String matKhau) throws SQLException {
        String sql = "SELECT tk.MaTaiKhoan, tk.Email, tk.MatKhau, tk.VaiTro, tk.TrangThai, "
                   + "COALESCE(bn.MaBenhNhan, nv.MaNhanVien) AS MaDinhDanh, "
                   + "COALESCE(bn.HoTen, nv.HoTen) AS HoTen "
                   + "FROM TaiKhoan tk "
                   + "LEFT JOIN BenhNhan bn ON tk.MaTaiKhoan = bn.MaTaiKhoan "
                   + "LEFT JOIN NhanVien nv ON tk.MaTaiKhoan = nv.MaTaiKhoan "
                   + "WHERE tk.Email = ? AND tk.MatKhau = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, matKhau);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TaiKhoan tk = new TaiKhoan();
                    tk.setMaTaiKhoan(rs.getInt("MaTaiKhoan"));
                    tk.setEmail(rs.getString("Email"));
                    tk.setMatKhau(rs.getString("MatKhau"));
                    tk.setVaiTro(rs.getString("VaiTro"));
                    tk.setTrangThai(rs.getString("TrangThai"));
                    tk.setMaDinhDanh(rs.getString("MaDinhDanh"));
                    tk.setHoTen(rs.getString("HoTen"));
                    return tk;
                }
            }
        }
        return null;
    }

    public boolean kiemTraEmailTonTai(String email) throws SQLException {
        String sql = "SELECT 1 FROM TaiKhoan WHERE Email = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean dangKyBenhNhan(String hoTen, String sdt, String email, String matKhau,
                                  Date ngaySinh, String gioiTinh) throws SQLException {
        String sqlInsertTK = "INSERT INTO TaiKhoan (Email, MatKhau, VaiTro, TrangThai) VALUES (?, ?, ?, ?)";
        String sqlMaxBN = "SELECT ISNULL(MAX(CAST(SUBSTRING(MaBenhNhan, 3, 10) AS INT)), 0) + 1 FROM BenhNhan WHERE MaBenhNhan LIKE 'BN%'";
        String sqlInsertBN = "INSERT INTO BenhNhan (MaBenhNhan, MaTaiKhoan, HoTen, NgaySinh, GioiTinh, SoDienThoai) VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            int maTaiKhoanMoi = 0;
            try (PreparedStatement psTK = conn.prepareStatement(sqlInsertTK, Statement.RETURN_GENERATED_KEYS)) {
                psTK.setString(1, email);
                psTK.setString(2, matKhau);
                psTK.setString(3, TrangThaiConstants.ROLE_BENH_NHAN);
                psTK.setString(4, TrangThaiConstants.TK_HOAT_DONG);
                psTK.executeUpdate();
                try (ResultSet rsKey = psTK.getGeneratedKeys()) {
                    if (rsKey.next()) {
                        maTaiKhoanMoi = rsKey.getInt(1);
                    }
                }
            }

            String maBenhNhanMoi = "BN001";
            try (PreparedStatement psMax = conn.prepareStatement(sqlMaxBN);
                 ResultSet rsMax = psMax.executeQuery()) {
                if (rsMax.next()) {
                    maBenhNhanMoi = String.format("BN%03d", rsMax.getInt(1));
                }
            }

            try (PreparedStatement psBN = conn.prepareStatement(sqlInsertBN)) {
                psBN.setString(1, maBenhNhanMoi);
                psBN.setInt(2, maTaiKhoanMoi);
                psBN.setNString(3, hoTen);
                psBN.setDate(4, ngaySinh);
                psBN.setNString(5, gioiTinh);
                psBN.setString(6, sdt);
                psBN.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public boolean luuMaOTP(String email, String maOTP) throws SQLException {
        String sql = "UPDATE TaiKhoan SET MaOTP = ?, HanOTP = DATEADD(MINUTE, 5, GETDATE()) WHERE Email = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maOTP);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean datLaiMatKhau(String email, String maOTP, String matKhauMoi) throws SQLException {
        String sql = "UPDATE TaiKhoan SET MatKhau = ?, MaOTP = NULL, HanOTP = NULL "
                   + "WHERE Email = ? AND MaOTP = ? AND HanOTP >= GETDATE()";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matKhauMoi);
            ps.setString(2, email);
            ps.setString(3, maOTP);
            return ps.executeUpdate() > 0;
        }
    }
}
