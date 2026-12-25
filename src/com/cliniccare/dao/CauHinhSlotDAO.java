/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.CauHinhSlot;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
/**
 *
 * @author Manh Ngo
 */
public class CauHinhSlotDAO {
    public CauHinhSlot getCauHinhHienTai() throws SQLException {
        String sql = "SELECT TOP 1 MaCauHinh, ThoiLuongSlotPhut, SoBenhNhanToiDaMoiSlot, "
                + "GioBatDauSang, GioKetThucSang, GioBatDauChieu, GioKetThucChieu, "
                + "ThoiGianHuyTruocGio, TyLeTienCoc "
                + "FROM dbo.CauHinhSlot ORDER BY MaCauHinh ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Time bdSang = rs.getTime("GioBatDauSang");
                Time ktSang = rs.getTime("GioKetThucSang");
                Time bdChieu = rs.getTime("GioBatDauChieu");
                Time ktChieu = rs.getTime("GioKetThucChieu");

                return new CauHinhSlot(
                        rs.getInt("MaCauHinh"),
                        rs.getInt("ThoiLuongSlotPhut"),
                        rs.getInt("SoBenhNhanToiDaMoiSlot"),
                        bdSang != null ? bdSang.toLocalTime() : null,
                        ktSang != null ? ktSang.toLocalTime() : null,
                        bdChieu != null ? bdChieu.toLocalTime() : null,
                        ktChieu != null ? ktChieu.toLocalTime() : null,
                        rs.getInt("ThoiGianHuyTruocGio"),
                        rs.getInt("TyLeTienCoc")
                );
            }
        }
        return null;
    }

    public boolean luuCauHinh(CauHinhSlot ch) throws SQLException {
        if (ch.getMaCauHinh() > 0) {
            String sqlUpdate = "UPDATE dbo.CauHinhSlot SET "
                    + "ThoiLuongSlotPhut = ?, SoBenhNhanToiDaMoiSlot = ?, "
                    + "GioBatDauSang = ?, GioKetThucSang = ?, "
                    + "GioBatDauChieu = ?, GioKetThucChieu = ?, "
                    + "ThoiGianHuyTruocGio = ?, TyLeTienCoc = ? "
                    + "WHERE MaCauHinh = ?";
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, ch.getThoiLuongSlotPhut());
                ps.setInt(2, ch.getSoBenhNhanToiDaMoiSlot());
                ps.setTime(3, Time.valueOf(ch.getGioBatDauSang()));
                ps.setTime(4, Time.valueOf(ch.getGioKetThucSang()));
                ps.setTime(5, Time.valueOf(ch.getGioBatDauChieu()));
                ps.setTime(6, Time.valueOf(ch.getGioKetThucChieu()));
                ps.setInt(7, ch.getThoiGianHuyTruocGio());
                ps.setInt(8, ch.getTyLeTienCoc());
                ps.setInt(9, ch.getMaCauHinh());
                return ps.executeUpdate() > 0;
            }
        } else {
            String sqlInsert = "INSERT INTO dbo.CauHinhSlot "
                    + "(ThoiLuongSlotPhut, SoBenhNhanToiDaMoiSlot, GioBatDauSang, GioKetThucSang, "
                    + "GioBatDauChieu, GioKetThucChieu, ThoiGianHuyTruocGio, TyLeTienCoc) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, ch.getThoiLuongSlotPhut());
                ps.setInt(2, ch.getSoBenhNhanToiDaMoiSlot());
                ps.setTime(3, Time.valueOf(ch.getGioBatDauSang()));
                ps.setTime(4, Time.valueOf(ch.getGioKetThucSang()));
                ps.setTime(5, Time.valueOf(ch.getGioBatDauChieu()));
                ps.setTime(6, Time.valueOf(ch.getGioKetThucChieu()));
                ps.setInt(7, ch.getThoiGianHuyTruocGio());
                ps.setInt(8, ch.getTyLeTienCoc());
                return ps.executeUpdate() > 0;
            }
        }
    }
}
