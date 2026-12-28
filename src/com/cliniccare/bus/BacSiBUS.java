package com.cliniccare.bus;

import com.cliniccare.dao.BacSiDAO;
import com.cliniccare.entity.BacSi;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public final class BacSiBUS {
    private final BacSiDAO dao = new BacSiDAO();

    public List<BacSi> layDanhSach() throws SQLException {
        return dao.layDanhSach();
    }

    public List<BacSi> loc(List<BacSi> danhSach, String ten, String khoa, BigDecimal giaTu,
            BigDecimal giaDen, BigDecimal diemToiThieu) {
        String tuKhoa = boDau(ten);
        return danhSach.stream()
                .filter(bs -> boDau(bs.tenHienThi()).contains(tuKhoa))
                .filter(bs -> khoa == null || khoa.equals(bs.tenChuyenKhoa()))
                .filter(bs -> giaTu == null || bs.giaKham().compareTo(giaTu) >= 0)
                .filter(bs -> giaDen == null || bs.giaKham().compareTo(giaDen) < 0)
                .filter(bs -> diemToiThieu == null || (bs.diemDanhGia() != null
                        && bs.diemDanhGia().compareTo(diemToiThieu) >= 0))
                .toList();
    }

    private static String boDau(String value) {
        return Normalizer.normalize(value.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }
}
