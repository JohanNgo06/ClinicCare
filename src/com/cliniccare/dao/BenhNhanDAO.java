/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.BenhNhan;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
/**
 *
 * @author Manh Ngo
 */
public class BenhNhanDAO {
    public BenhNhan findByMaTaiKhoan(int maTaiKhoan) {
        String sql = "SELECT bn.MaBenhNhan, bn.MaTaiKhoan, bn.HoTen, bn.NgaySinh, bn.GioiTinh, "
                + "bn.SoDienThoai, tk.Email, bn.CCCD, bn.DiaChi, bn.NhomMau, "
                + "bn.TienSuDiUng, bn.BenhNen "
                + "FROM dbo.BenhNhan bn "
                + "LEFT JOIN dbo.TaiKhoan tk ON bn.MaTaiKhoan = tk.MaTaiKhoan "
                + "WHERE bn.MaTaiKhoan = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int maTkRaw = rs.getInt("MaTaiKhoan");
                    Integer maTk = rs.wasNull() ? null : maTkRaw;
                    Date ns = rs.getDate("NgaySinh");
                    return new BenhNhan(
                            rs.getString("MaBenhNhan"),
                            maTk,
                            rs.getString("HoTen"),
                            ns != null ? ns.toLocalDate() : null,
                            rs.getString("GioiTinh"),
                            rs.getString("SoDienThoai"),
                            rs.getString("Email"),
                            rs.getString("CCCD"),
                            rs.getString("DiaChi"),
                            rs.getString("NhomMau"),
                            rs.getString("TienSuDiUng"),
                            rs.getString("BenhNen")
                    );
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public boolean update(BenhNhan bn) {
        // Chỉ cập nhật 5 thông tin hành chính, giữ nguyên CCCD / NhomMau / TienSuDiUng / BenhNen / TaiKhoan.Email
        String sql = "UPDATE dbo.BenhNhan SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, "
                + "SoDienThoai = ?, DiaChi = ? WHERE MaBenhNhan = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bn.getHoTen());
            if (bn.getNgaySinh() != null) {
                ps.setDate(2, Date.valueOf(bn.getNgaySinh()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            setNullableString(ps, 3, bn.getGioiTinh(), Types.NVARCHAR);
            ps.setString(4, bn.getSdt());
            setNullableString(ps, 5, bn.getDiaChi(), Types.NVARCHAR);
            ps.setString(6, bn.getMaBenhNhan());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private void setNullableString(PreparedStatement ps, int index, String value, int sqlType) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, sqlType);
        } else {
            ps.setString(index, value);
        }
    }
}
