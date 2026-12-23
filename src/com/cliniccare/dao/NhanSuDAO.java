/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.dao;

import com.cliniccare.db.DBConnect;
import com.cliniccare.entity.NhanVien;
import com.cliniccare.utils.TrangThaiConstants;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Manh Ngo
 */
public class NhanSuDAO {
// Đối chiếu với TrangThaiConstants.java & CHECK constraint của TaiKhoan.TrangThai trong ClinicCareDB.sql
    public static final String TRANG_THAI_KHOA = "BI_KHOA";
    public static final String ROLE_BAC_SI = "BAC_SI";
    public static final String ROLE_LE_TAN = "LE_TAN";

    public List<NhanVien> findAllNhanSu() {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT nv.MaNhanVien, nv.MaTaiKhoan, nv.HoTen, nv.NgaySinh, nv.GioiTinh, "
                + "nv.SoDienThoai, nv.ChucVu, nv.TrangThai AS TrangThaiNV, "
                + "tk.Email, tk.VaiTro, tk.TrangThai AS TrangThaiTK, "
                + "bs.MaBacSi, bs.MaChuyenKhoa, ck.TenChuyenKhoa, "
                + "bs.HocVi, bs.SoNamKinhNghiem, bs.PhongKham, bs.GioiThieu, bs.DiemDanhGiaTB "
                + "FROM dbo.NhanVien nv "
                + "INNER JOIN dbo.TaiKhoan tk ON nv.MaTaiKhoan = tk.MaTaiKhoan "
                + "LEFT JOIN dbo.BacSi bs ON nv.MaNhanVien = bs.MaNhanVien "
                + "LEFT JOIN dbo.ChuyenKhoa ck ON bs.MaChuyenKhoa = ck.MaChuyenKhoa "
                + "WHERE tk.VaiTro IN (?, ?) "
                + "ORDER BY nv.MaNhanVien ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ROLE_BAC_SI);
            ps.setString(2, ROLE_LE_TAN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NhanVien nv = new NhanVien();
                    nv.setMaNhanVien(rs.getString("MaNhanVien"));
                    nv.setMaTaiKhoan(rs.getInt("MaTaiKhoan"));
                    nv.setHoTen(rs.getString("HoTen"));
                    Date ns = rs.getDate("NgaySinh");
                    nv.setNgaySinh(ns != null ? ns.toLocalDate() : null);
                    nv.setGioiTinh(rs.getString("GioiTinh"));
                    nv.setSoDienThoai(rs.getString("SoDienThoai"));
                    nv.setChucVu(rs.getString("ChucVu"));
                    nv.setTrangThai(rs.getString("TrangThaiNV"));

                    nv.setEmail(rs.getString("Email"));
                    nv.setVaiTro(rs.getString("VaiTro"));
                    nv.setTrangThaiTaiKhoan(rs.getString("TrangThaiTK"));

                    nv.setMaBacSi(rs.getString("MaBacSi"));
                    nv.setMaChuyenKhoa(rs.getString("MaChuyenKhoa"));
                    nv.setTenChuyenKhoa(rs.getString("TenChuyenKhoa"));
                    nv.setHocVi(rs.getString("HocVi"));
                    int kn = rs.getInt("SoNamKinhNghiem");
                    nv.setSoNamKinhNghiem(rs.wasNull() ? 0 : kn);
                    nv.setPhongKham(rs.getString("PhongKham"));
                    nv.setGioiThieu(rs.getString("GioiThieu"));
                    nv.setDiemDanhGiaTB(rs.getBigDecimal("DiemDanhGiaTB"));
                    list.add(nv);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public boolean doiTrangThaiTaiKhoan(int maTaiKhoan, String trangThaiMoi) throws SQLException {
        String sql = "UPDATE dbo.TaiKhoan SET TrangThai = ? WHERE MaTaiKhoan = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setInt(2, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean themNhanSu(NhanVien nv, String email, String matKhau) throws SQLException {
        String sqlInsertTK = "INSERT INTO dbo.TaiKhoan (Email, MatKhau, VaiTro, TrangThai) VALUES (?, ?, ?, ?)";
        String sqlMaxNV = "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(MaNhanVien, 3, 10) AS INT)), 0) + 1 "
                + "FROM dbo.NhanVien WHERE MaNhanVien LIKE 'NV%'";
        String sqlInsertNV = "INSERT INTO dbo.NhanVien "
                + "(MaNhanVien, MaTaiKhoan, HoTen, NgaySinh, GioiTinh, SoDienThoai, ChucVu, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlMaxBS = "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(MaBacSi, 3, 10) AS INT)), 0) + 1 "
                + "FROM dbo.BacSi WHERE MaBacSi LIKE 'BS%'";
        String sqlInsertBS = "INSERT INTO dbo.BacSi "
                + "(MaBacSi, MaNhanVien, MaChuyenKhoa, HocVi, SoNamKinhNghiem, PhongKham, GioiThieu, DiemDanhGiaTB) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            int maTaiKhoanMoi = 0;
            try (PreparedStatement psTK = conn.prepareStatement(sqlInsertTK, Statement.RETURN_GENERATED_KEYS)) {
                psTK.setString(1, email);
                psTK.setString(2, matKhau);
                psTK.setString(3, nv.getVaiTro());
                psTK.setString(4, TrangThaiConstants.TK_HOAT_DONG);
                psTK.executeUpdate();
                try (ResultSet keys = psTK.getGeneratedKeys()) {
                    if (keys.next()) {
                        maTaiKhoanMoi = keys.getInt(1);
                    }
                }
            }

            String maNVMoi = sinhMaTiepTheo(conn, sqlMaxNV, "NV");
            try (PreparedStatement psNV = conn.prepareStatement(sqlInsertNV)) {
                psNV.setString(1, maNVMoi);
                psNV.setInt(2, maTaiKhoanMoi);
                psNV.setNString(3, nv.getHoTen());
                if (nv.getNgaySinh() != null) {
                    psNV.setDate(4, Date.valueOf(nv.getNgaySinh()));
                } else {
                    psNV.setNull(4, Types.DATE);
                }
                setNullableNString(psNV, 5, nv.getGioiTinh());
                setNullableString(psNV, 6, nv.getSoDienThoai(), Types.VARCHAR);
                psNV.setNString(7, nv.getChucVu());
                psNV.setString(8, TrangThaiConstants.TK_HOAT_DONG);
                psNV.executeUpdate();
            }

            if (ROLE_BAC_SI.equalsIgnoreCase(nv.getVaiTro())) {
                String maBSMoi = sinhMaTiepTheo(conn, sqlMaxBS, "BS");
                try (PreparedStatement psBS = conn.prepareStatement(sqlInsertBS)) {
                    psBS.setString(1, maBSMoi);
                    psBS.setString(2, maNVMoi);
                    psBS.setString(3, nv.getMaChuyenKhoa());
                    setNullableNString(psBS, 4, nv.getHocVi());
                    psBS.setInt(5, Math.max(0, nv.getSoNamKinhNghiem()));
                    setNullableNString(psBS, 6, nv.getPhongKham());
                    setNullableNString(psBS, 7, nv.getGioiThieu());
                    psBS.setBigDecimal(8, BigDecimal.ZERO);
                    psBS.executeUpdate();
                }
                nv.setMaBacSi(maBSMoi);
            }

            nv.setMaTaiKhoan(maTaiKhoanMoi);
            nv.setMaNhanVien(maNVMoi);
            conn.commit();
            return true;
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public boolean capNhatNhanSu(NhanVien nv, boolean resetMatKhau) throws SQLException {
        String sqlUpdateNV = "UPDATE dbo.NhanVien SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, "
                + "SoDienThoai = ?, ChucVu = ? WHERE MaNhanVien = ?";
        String sqlUpdateTK = resetMatKhau
                ? "UPDATE dbo.TaiKhoan SET VaiTro = ?, TrangThai = ?, MatKhau = ? WHERE MaTaiKhoan = ?"
                : "UPDATE dbo.TaiKhoan SET VaiTro = ?, TrangThai = ? WHERE MaTaiKhoan = ?";
        String sqlCheckBS = "SELECT MaBacSi FROM dbo.BacSi WHERE MaNhanVien = ?";
        String sqlUpdateBS = "UPDATE dbo.BacSi SET MaChuyenKhoa = ?, HocVi = ?, SoNamKinhNghiem = ?, "
                + "PhongKham = ?, GioiThieu = ? WHERE MaNhanVien = ?";
        String sqlMaxBS = "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(MaBacSi, 3, 10) AS INT)), 0) + 1 "
                + "FROM dbo.BacSi WHERE MaBacSi LIKE 'BS%'";
        String sqlInsertBS = "INSERT INTO dbo.BacSi "
                + "(MaBacSi, MaNhanVien, MaChuyenKhoa, HocVi, SoNamKinhNghiem, PhongKham, GioiThieu, DiemDanhGiaTB) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psNV = conn.prepareStatement(sqlUpdateNV)) {
                psNV.setNString(1, nv.getHoTen());
                if (nv.getNgaySinh() != null) {
                    psNV.setDate(2, Date.valueOf(nv.getNgaySinh()));
                } else {
                    psNV.setNull(2, Types.DATE);
                }
                setNullableNString(psNV, 3, nv.getGioiTinh());
                setNullableString(psNV, 4, nv.getSoDienThoai(), Types.VARCHAR);
                psNV.setNString(5, nv.getChucVu());
                psNV.setString(6, nv.getMaNhanVien());
                psNV.executeUpdate();
            }

            String trangThaiTK = (nv.getTrangThaiTaiKhoan() == null || nv.getTrangThaiTaiKhoan().isBlank())
                    ? TrangThaiConstants.TK_HOAT_DONG
                    : nv.getTrangThaiTaiKhoan();

            try (PreparedStatement psTK = conn.prepareStatement(sqlUpdateTK)) {
                psTK.setString(1, nv.getVaiTro());
                psTK.setString(2, trangThaiTK);
                if (resetMatKhau) {
                    psTK.setString(3, "123456");
                    psTK.setInt(4, nv.getMaTaiKhoan());
                } else {
                    psTK.setInt(3, nv.getMaTaiKhoan());
                }
                psTK.executeUpdate();
            }

            if (ROLE_BAC_SI.equalsIgnoreCase(nv.getVaiTro())) {
                boolean daCoBS = false;
                try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckBS)) {
                    psCheck.setString(1, nv.getMaNhanVien());
                    try (ResultSet rs = psCheck.executeQuery()) {
                        daCoBS = rs.next();
                    }
                }
                if (daCoBS) {
                    try (PreparedStatement psBS = conn.prepareStatement(sqlUpdateBS)) {
                        psBS.setString(1, nv.getMaChuyenKhoa());
                        setNullableNString(psBS, 2, nv.getHocVi());
                        psBS.setInt(3, Math.max(0, nv.getSoNamKinhNghiem()));
                        setNullableNString(psBS, 4, nv.getPhongKham());
                        setNullableNString(psBS, 5, nv.getGioiThieu());
                        psBS.setString(6, nv.getMaNhanVien());
                        psBS.executeUpdate();
                    }
                } else {
                    String maBSMoi = sinhMaTiepTheo(conn, sqlMaxBS, "BS");
                    try (PreparedStatement psBS = conn.prepareStatement(sqlInsertBS)) {
                        psBS.setString(1, maBSMoi);
                        psBS.setString(2, nv.getMaNhanVien());
                        psBS.setString(3, nv.getMaChuyenKhoa());
                        setNullableNString(psBS, 4, nv.getHocVi());
                        psBS.setInt(5, Math.max(0, nv.getSoNamKinhNghiem()));
                        setNullableNString(psBS, 6, nv.getPhongKham());
                        setNullableNString(psBS, 7, nv.getGioiThieu());
                        psBS.setBigDecimal(8, BigDecimal.ZERO);
                        psBS.executeUpdate();
                    }
                    nv.setMaBacSi(maBSMoi);
                }
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback();
            }
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    private String sinhMaTiepTheo(Connection conn, String sqlMax, String prefix) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sqlMax);
             ResultSet rs = ps.executeQuery()) {
            int next = rs.next() ? rs.getInt(1) : 1;
            return String.format("%s%03d", prefix, next);
        }
    }

    private void setNullableNString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.NVARCHAR);
        } else {
            ps.setNString(index, value);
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
