/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cliniccare.bus;

import com.cliniccare.dao.CauHinhSlotDAO;
import com.cliniccare.entity.CauHinhSlot;
import java.sql.SQLException;
import java.time.Duration;
/**
 *
 * @author Manh Ngo
 */
public class CauHinhSlotBUS {
    private final CauHinhSlotDAO dao = new CauHinhSlotDAO();

    public CauHinhSlot layCauHinh() throws SQLException {
        return dao.getCauHinhHienTai();
    }

    public String kiemTraHopLe(CauHinhSlot ch) {
        if (ch == null) {
            return "Dữ liệu cấu hình không hợp lệ.";
        }
        if (ch.getThoiLuongSlotPhut() < 10 || ch.getThoiLuongSlotPhut() > 120) {
            return "Thời lượng mỗi slot phải nằm trong khoảng 10–120 phút.";
        }
        if (ch.getSoBenhNhanToiDaMoiSlot() < 1 || ch.getSoBenhNhanToiDaMoiSlot() > 5) {
            return "Số bệnh nhân tối đa trên một slot phải từ 1 đến 5.";
        }
        if (ch.getGioBatDauSang() == null || ch.getGioKetThucSang() == null) {
            return "Vui lòng nhập đầy đủ giờ làm việc ca sáng (định dạng HH:mm).";
        }
        if (!ch.getGioKetThucSang().isAfter(ch.getGioBatDauSang())) {
            return "Giờ kết thúc ca sáng phải lớn hơn giờ bắt đầu ca sáng.";
        }
        if (Duration.between(ch.getGioBatDauSang(), ch.getGioKetThucSang()).toMinutes() < ch.getThoiLuongSlotPhut()) {
            return "Thời gian ca sáng phải đủ ít nhất 1 slot khám.";
        }
        if (ch.getGioBatDauChieu() == null || ch.getGioKetThucChieu() == null) {
            return "Vui lòng nhập đầy đủ giờ làm việc ca chiều (định dạng HH:mm).";
        }
        if (!ch.getGioKetThucChieu().isAfter(ch.getGioBatDauChieu())) {
            return "Giờ kết thúc ca chiều phải lớn hơn giờ bắt đầu ca chiều.";
        }
        if (Duration.between(ch.getGioBatDauChieu(), ch.getGioKetThucChieu()).toMinutes() < ch.getThoiLuongSlotPhut()) {
            return "Thời gian ca chiều phải đủ ít nhất 1 slot khám.";
        }
        if (ch.getGioBatDauChieu().isBefore(ch.getGioKetThucSang())) {
            return "Giờ bắt đầu ca chiều không được chồng lấn với ca sáng.";
        }
        if (ch.getThoiGianHuyTruocGio() < 0 || ch.getThoiGianHuyTruocGio() > 72) {
            return "Thời gian tối thiểu hủy/đổi lịch phải từ 0 đến 72 tiếng.";
        }
        if (ch.getTyLeTienCoc() < 0 || ch.getTyLeTienCoc() > 100) {
            return "Tỷ lệ tiền cọc phải nằm trong khoảng 0% đến 100%.";
        }
        return null;
    }

    public boolean luuCauHinh(CauHinhSlot ch) throws SQLException {
        return dao.luuCauHinh(ch);
    }
}
