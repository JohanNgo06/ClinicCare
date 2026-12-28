package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.BacSi;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class BacSiDAO {
    public List<BacSi> layDanhSach() throws SQLException {
        String sql = """
            SELECT bs.MaBacSi, nv.HoTen, bs.HocVi, ck.MaChuyenKhoa, ck.TenChuyenKhoa,
                   bs.SoNamKinhNghiem, ck.GiaKhamCoBan, dg.Diem, COALESCE(dg.SoDanhGia, 0) AS SoDanhGia
            FROM dbo.BacSi bs
            JOIN dbo.NhanVien nv ON nv.MaNhanVien = bs.MaNhanVien
            JOIN dbo.ChuyenKhoa ck ON ck.MaChuyenKhoa = bs.MaChuyenKhoa
            LEFT JOIN dbo.TaiKhoan tk ON tk.MaTaiKhoan = nv.MaTaiKhoan
            LEFT JOIN (
                SELECT MaBacSi, AVG(CAST(SoSao AS DECIMAL(5,2))) AS Diem, COUNT(*) AS SoDanhGia
                FROM dbo.DanhGia WHERE TrangThaiDuyet = 'DA_DUYET' GROUP BY MaBacSi
            ) dg ON dg.MaBacSi = bs.MaBacSi
            WHERE ck.TrangThai = 'HOAT_DONG' AND nv.TrangThai = 'HOAT_DONG'
              AND (nv.MaTaiKhoan IS NULL OR (tk.TrangThai = 'HOAT_DONG' AND tk.VaiTro = 'BAC_SI'))
            ORDER BY nv.HoTen, bs.MaBacSi
            """;
        List<BacSi> result = new ArrayList<>();
        try (var connection = DBConnect.getConnection();
                var statement = connection.prepareStatement(sql);
                var rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new BacSi(rows.getString("MaBacSi"), rows.getNString("HoTen"),
                        rows.getNString("HocVi"), rows.getString("MaChuyenKhoa"),
                        rows.getNString("TenChuyenKhoa"), rows.getInt("SoNamKinhNghiem"),
                        rows.getBigDecimal("GiaKhamCoBan"), rows.getBigDecimal("Diem"),
                        rows.getInt("SoDanhGia")));
            }
        }
        return result;
    }
}
