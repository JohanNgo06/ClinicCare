/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.bus;

import com.cliniccare.dao.NguoiThanDAO;
import com.cliniccare.entity.NguoiThan;
import java.util.Collections;
import java.util.List;
/**
 *
 * @author Manh Ngo
 */
public class NguoiThanBUS {
private final NguoiThanDAO dao = new NguoiThanDAO();

    public List<NguoiThan> layDanhSach(String maBenhNhan) {
        if (maBenhNhan == null || maBenhNhan.isBlank()) {
            return Collections.emptyList();
        }
        return dao.findByMaBenhNhan(maBenhNhan);
    }

    public boolean them(NguoiThan nt) {
        if (nt == null || nt.getMaBenhNhan() == null || nt.getHoTen() == null || nt.getHoTen().isBlank()) {
            return false;
        }
        return dao.insert(nt);
    }

    public boolean capNhat(NguoiThan nt) {
        if (nt == null || nt.getMaNguoiThan() <= 0 || nt.getHoTen() == null || nt.getHoTen().isBlank()) {
            return false;
        }
        return dao.update(nt);
    }

    public boolean xoa(int maNguoiThan) {
        if (maNguoiThan <= 0) {
            return false;
        }
        return dao.delete(maNguoiThan);
    }
}
