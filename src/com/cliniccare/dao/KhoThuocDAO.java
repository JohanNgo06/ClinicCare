package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.LoThuoc;
import com.cliniccare.entity.Thuoc;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhoThuocDAO {
    public record Dong(Thuoc thuoc, LoThuoc lo) {}

    public List<Dong> layTatCa() throws SQLException {
        String sql = """
            SELECT t.MaThuoc, t.TenThuoc, t.HoatChat, t.DonViTinh,
                   t.CachDungMacDinh, t.DonGiaBan, t.TonToiThieu, t.TrangThai,
                   l.MaLo, l.SoLo, l.NgayNhap, l.HanSuDung,
                   l.SoLuongNhap, l.SoLuongTon, l.GiaNhap
            FROM dbo.Thuoc t
            LEFT JOIN dbo.LoThuoc l ON l.MaThuoc = t.MaThuoc
            ORDER BY t.MaThuoc, l.HanSuDung, l.MaLo
            """;
        List<Dong> ds = new ArrayList<>();
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Thuoc t = new Thuoc(rs.getString("MaThuoc"), rs.getString("TenThuoc"),
                    rs.getString("HoatChat"), rs.getString("DonViTinh"),
                    rs.getString("CachDungMacDinh"), rs.getBigDecimal("DonGiaBan"),
                    rs.getInt("TonToiThieu"), rs.getString("TrangThai"));
                String maLo = rs.getString("MaLo");
                LoThuoc l = maLo == null ? null : new LoThuoc(maLo, t.maThuoc(),
                    rs.getString("SoLo"), rs.getDate("NgayNhap").toLocalDate(),
                    rs.getDate("HanSuDung").toLocalDate(), rs.getInt("SoLuongNhap"),
                    rs.getInt("SoLuongTon"), rs.getBigDecimal("GiaNhap"));
                ds.add(new Dong(t, l));
            }
        }
        return ds;
    }

    public void themThuoc(Thuoc t) throws SQLException {
        String sql = """
            INSERT INTO dbo.Thuoc
            (MaThuoc, TenThuoc, HoatChat, DonViTinh, CachDungMacDinh, DonGiaBan, TonToiThieu)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, t.maThuoc());
            ps.setNString(2, t.tenThuoc());
            ps.setNString(3, t.hoatChat());
            ps.setNString(4, t.donViTinh());
            ps.setNString(5, t.cachDungMacDinh());
            ps.setBigDecimal(6, t.donGiaBan());
            ps.setInt(7, t.tonToiThieu());
            ps.executeUpdate();
        }
    }

    public void nhapLo(LoThuoc l) throws SQLException {
        String sql = """
            INSERT INTO dbo.LoThuoc
            (MaLo, MaThuoc, SoLo, NgayNhap, HanSuDung, SoLuongNhap, SoLuongTon, GiaNhap)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, l.maLo());
            ps.setString(2, l.maThuoc());
            ps.setString(3, l.soLo());
            ps.setDate(4, Date.valueOf(l.ngayNhap()));
            ps.setDate(5, Date.valueOf(l.hanSuDung()));
            ps.setInt(6, l.soLuongNhap());
            ps.setInt(7, l.soLuongTon());
            ps.setBigDecimal(8, l.giaNhap());
            ps.executeUpdate();
        }
    }
}