/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.bus;

import com.cliniccare.dao.BenhNhanDAO;
import com.cliniccare.entity.BenhNhan;
/**
 *
 * @author Manh Ngo
 */
public class BenhNhanBUS {
    private final BenhNhanDAO dao = new BenhNhanDAO();

    public BenhNhan layTheoMaTaiKhoan(int maTaiKhoan) {
        if (maTaiKhoan <= 0) {
            return null;
        }
        return dao.findByMaTaiKhoan(maTaiKhoan);
    }

    public boolean capNhat(BenhNhan bn) {
        if (bn == null || bn.getMaBenhNhan() == null || bn.getHoTen() == null || bn.getHoTen().isBlank()) {
            return false;
        }
        return dao.update(bn);
    }
}
