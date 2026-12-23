/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.bus;

import com.cliniccare.dao.ChuyenKhoaDAO;
import com.cliniccare.dao.NhanSuDAO;
import com.cliniccare.dao.TaiKhoanDAO;
import com.cliniccare.entity.ChuyenKhoa;
import com.cliniccare.entity.NhanVien;
import com.cliniccare.utils.TrangThaiConstants;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author Manh Ngo
 */
public class NhanSuBUS {
    private final NhanSuDAO nhanSuDAO = new NhanSuDAO();
    private final ChuyenKhoaDAO chuyenKhoaDAO = new ChuyenKhoaDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public List<NhanVien> layDanhSach() {
        return nhanSuDAO.findAllNhanSu();
    }

    public List<ChuyenKhoa> layDanhSachChuyenKhoa() {
        return chuyenKhoaDAO.findAllActive();
    }

    public boolean kiemTraEmailTonTai(String email) throws SQLException {
        if (email == null || email.isBlank()) {
            return false;
        }
        return taiKhoanDAO.kiemTraEmailTonTai(email.trim());
    }

    public boolean themNhanSu(NhanVien nv, String email, String matKhau) throws SQLException {
        if (nv == null || nv.getHoTen() == null || nv.getHoTen().isBlank()
                || email == null || email.isBlank()
                || matKhau == null || matKhau.isBlank()) {
            return false;
        }
        if (nv.isBacSi() && (nv.getMaChuyenKhoa() == null || nv.getMaChuyenKhoa().isBlank())) {
            return false;
        }
        return nhanSuDAO.themNhanSu(nv, email.trim(), matKhau);
    }

     public boolean capNhatNhanSu(NhanVien nv, boolean resetMatKhau) throws SQLException {
        if (nv == null || nv.getMaNhanVien() == null || nv.getHoTen() == null || nv.getHoTen().isBlank()) {
            return false;
        }
        if (nv.isBacSi() && (nv.getMaChuyenKhoa() == null || nv.getMaChuyenKhoa().isBlank())) {
            return false;
        }
        return nhanSuDAO.capNhatNhanSu(nv, resetMatKhau);
    }
    public boolean doiTrangThaiKhoa(int maTaiKhoan, boolean khoaTaiKhoan) throws SQLException {
        if (maTaiKhoan <= 0) {
            return false;
        }
        String trangThaiMoi = khoaTaiKhoan ? NhanSuDAO.TRANG_THAI_KHOA : TrangThaiConstants.TK_HOAT_DONG;
        return nhanSuDAO.doiTrangThaiTaiKhoan(maTaiKhoan, trangThaiMoi);
    }
}
