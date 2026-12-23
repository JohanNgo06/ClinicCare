/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.ChuyenKhoa;
import com.cliniccare.utils.TrangThaiConstants;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Manh Ngo
 */
public class ChuyenKhoaDAO {
   public List<ChuyenKhoa> findAllActive() {
        List<ChuyenKhoa> list = new ArrayList<>();
        String sql = "SELECT MaChuyenKhoa, TenChuyenKhoa, MoTa, GiaKhamCoBan, TrangThai "
                + "FROM dbo.ChuyenKhoa WHERE TrangThai = ? ORDER BY MaChuyenKhoa ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, TrangThaiConstants.TK_HOAT_DONG);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ChuyenKhoa(
                            rs.getString("MaChuyenKhoa"),
                            rs.getString("TenChuyenKhoa"),
                            rs.getString("MoTa"),
                            rs.getBigDecimal("GiaKhamCoBan"),
                            rs.getString("TrangThai")
                    ));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    } 
}
