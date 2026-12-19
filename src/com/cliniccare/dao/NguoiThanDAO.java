/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.NguoiThan;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Manh Ngo
 */
public class NguoiThanDAO {
      public List<NguoiThan> findByMaBenhNhan(String maBenhNhan) {
        List<NguoiThan> list = new ArrayList<>();
        String sql = "SELECT MaNguoiThan, MaBenhNhan, HoTen, QuanHe, NgaySinh, "
                + "GioiTinh, SoDienThoai, Email, TienSuDiUng "
                + "FROM dbo.NguoiThan WHERE MaBenhNhan = ? ORDER BY MaNguoiThan ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maBenhNhan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date ns = rs.getDate("NgaySinh");
                    list.add(new NguoiThan(
                            rs.getInt("MaNguoiThan"),
                            rs.getString("MaBenhNhan"),
                            rs.getString("HoTen"),
                            rs.getString("QuanHe"),
                            ns != null ? ns.toLocalDate() : null,
                            rs.getString("GioiTinh"),
                            rs.getString("SoDienThoai"),
                            rs.getString("Email"),
                            rs.getString("TienSuDiUng")
                    ));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public boolean insert(NguoiThan nt) {
        String sql = "INSERT INTO dbo.NguoiThan "
                + "(MaBenhNhan, HoTen, QuanHe, NgaySinh, GioiTinh, SoDienThoai, Email, TienSuDiUng) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nt.getMaBenhNhan());
            ps.setString(2, nt.getHoTen());
            ps.setString(3, nt.getQuanHe());
            if (nt.getNgaySinh() != null) {
                ps.setDate(4, Date.valueOf(nt.getNgaySinh()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            setNullableString(ps, 5, nt.getGioiTinh(), Types.NVARCHAR);
            setNullableString(ps, 6, nt.getSdt(), Types.VARCHAR);
            setNullableString(ps, 7, nt.getEmail(), Types.VARCHAR);
            setNullableString(ps, 8, nt.getTienSuDiUng(), Types.NVARCHAR);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        nt.setMaNguoiThan(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean update(NguoiThan nt) {
        String sql = "UPDATE dbo.NguoiThan SET HoTen = ?, QuanHe = ?, NgaySinh = ?, "
                + "GioiTinh = ?, SoDienThoai = ?, Email = ?, TienSuDiUng = ? "
                + "WHERE MaNguoiThan = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nt.getHoTen());
            ps.setString(2, nt.getQuanHe());
            if (nt.getNgaySinh() != null) {
                ps.setDate(3, Date.valueOf(nt.getNgaySinh()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            setNullableString(ps, 4, nt.getGioiTinh(), Types.NVARCHAR);
            setNullableString(ps, 5, nt.getSdt(), Types.VARCHAR);
            setNullableString(ps, 6, nt.getEmail(), Types.VARCHAR);
            setNullableString(ps, 7, nt.getTienSuDiUng(), Types.NVARCHAR);
            ps.setInt(8, nt.getMaNguoiThan());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean delete(int maNguoiThan) {
        String sql = "DELETE FROM dbo.NguoiThan WHERE MaNguoiThan = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNguoiThan);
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
