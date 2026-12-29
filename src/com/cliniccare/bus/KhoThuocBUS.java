package com.cliniccare.bus;

import com.cliniccare.dao.KhoThuocDAO;
import com.cliniccare.entity.LoThuoc;
import com.cliniccare.entity.Thuoc;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;

public class KhoThuocBUS {
    private final KhoThuocDAO dao = new KhoThuocDAO();
    public static final DateTimeFormatter NGAY = DateTimeFormatter
        .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public enum Loc {
        TAT_CA("Tất cả trạng thái"), BINH_THUONG("Bình thường"),
        SAP_HET_TON("Sắp hết tồn"), SAP_HET_HAN("Sắp hết hạn"),
        HET_HANG("Hết hàng"), HET_HAN("Đã hết hạn");
        private final String nhan;
        Loc(String nhan) { this.nhan = nhan; }
        @Override public String toString() { return nhan; }
    }

    public record Dong(Thuoc thuoc, LoThuoc lo, int tonKhaDung, Loc trangThai,
                       boolean thieuTon) {
        public boolean khop(String tuKhoa, Loc loc) {
            if (loc != Loc.TAT_CA && loc != trangThai
                    && !(loc == Loc.SAP_HET_TON && thieuTon)) return false;
            String chuoi = String.join(" ", thuoc.maThuoc(), thuoc.tenThuoc(),
                Objects.toString(thuoc.hoatChat(), ""), lo == null ? "" : lo.soLo());
            return chuoi.toLowerCase(Locale.ROOT).contains(tuKhoa.strip().toLowerCase(Locale.ROOT));
        }
    }
    public record Kho(List<Thuoc> thuoc, List<Dong> dong, int sapHetTon, int sapHetHan) {}

    public Kho taiKho() throws SQLException {
        return tinhKho(dao.layTatCa(), LocalDate.now());
    }

    public Kho tinhKho(List<KhoThuocDAO.Dong> ds, LocalDate nay) {
        Map<String, Thuoc> thuoc = new LinkedHashMap<>();
        Map<String, Long> tong = new HashMap<>();
        for (var d : ds) {
            String ma = d.thuoc().maThuoc();
            thuoc.put(ma, d.thuoc());
            tong.merge(ma, (long) khaDung(d.lo(), nay), Long::sum);
        }
        Set<String> thieu = new HashSet<>();
        for (Thuoc t : thuoc.values()) {
            long sl = tong.get(t.maThuoc());
            if (sl > 0 && sl < t.tonToiThieu()) thieu.add(t.maThuoc());
        }
        int ganHan = 0;
        List<Dong> bang = new ArrayList<>();
        for (var d : ds) {
            LoThuoc l = d.lo();
            int ton = khaDung(l, nay);
            boolean sapHet = ton > 0 && thieu.contains(d.thuoc().maThuoc());
            Loc tt;
            if (l != null && l.hanSuDung().isBefore(nay)) tt = Loc.HET_HAN;
            else if (ton == 0) tt = Loc.HET_HANG;
            else if (l.hanSuDung().isBefore(nay.plusDays(30))) {
                tt = Loc.SAP_HET_HAN;
                ganHan++;
            } else tt = sapHet ? Loc.SAP_HET_TON : Loc.BINH_THUONG;
            bang.add(new Dong(d.thuoc(), l, ton, tt, sapHet));
        }
        return new Kho(List.copyOf(thuoc.values()), List.copyOf(bang), thieu.size(), ganHan);
    }

    private int khaDung(LoThuoc l, LocalDate nay) {
        return l == null || l.hanSuDung().isBefore(nay) ? 0 : Math.max(0, l.soLuongTon());
    }

    public void themThuoc(String ma, String ten, String chat, String dvt,
                           String cach, String gia, String muc) throws SQLException {
        Thuoc t = new Thuoc(maHopLe(ma, "Mã thuốc", 20), batBuoc(ten, "Tên thuốc", 150),
            tuyChon(chat, "Hoạt chất", 150), batBuoc(dvt, "Đơn vị tính", 30),
            tuyChon(cach, "Cách dùng", 255), tien(gia), soNguyen(muc, 0), null);
        dao.themThuoc(t); // SQL Server gán TrangThai theo DEFAULT.
    }

    public void nhapLo(Thuoc t, String ma, String so, String han, String sl,
                       String gia) throws SQLException {
        if (t == null) throw new IllegalArgumentException("Hãy chọn thuốc.");
        LocalDate nay = LocalDate.now();
        LocalDate hsd;
        try { hsd = LocalDate.parse(han.strip(), NGAY); }
        catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Hạn sử dụng phải là ngày hợp lệ, dạng dd/MM/yyyy.");
        }
        if (hsd.isBefore(nay) || hsd.getYear() > 9999)
            throw new IllegalArgumentException("Kiểm tra hạn sử dụng. Lô không được quá hạn.");
        int n = soNguyen(sl, 1);
        dao.nhapLo(new LoThuoc(maHopLe(ma, "Mã lô", 20), t.maThuoc(),
            maHopLe(so, "Số lô", 50), nay, hsd, n, n, tien(gia)));
    }

    private String batBuoc(String s, String ten, int max) {
        s = s.strip();
        if (s.isEmpty() || s.length() > max)
            throw new IllegalArgumentException(ten + " cần từ 1 đến " + max + " ký tự.");
        return s;
    }
    private String maHopLe(String s, String ten, int max) {
        s = batBuoc(s, ten, max);
        if (!s.matches("[ -~]+")) throw new IllegalArgumentException(ten + " dùng ký tự không dấu.");
        return s;
    }
    private String tuyChon(String s, String ten, int max) {
        return s.isBlank() ? null : batBuoc(s, ten, max);
    }
    private int soNguyen(String s, int min) {
        try {
            int n = Integer.parseInt(s.strip());
            if (n >= min) return n;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Nhập số nguyên từ " + min + " đến 2147483647.");
    }
    private BigDecimal tien(String s) {
        s = s.strip();
        if (!s.matches("[0-9]{1,16}([.,][0-9]{1,2})?"))
            throw new IllegalArgumentException("Nhập giá không âm, không phân cách hàng nghìn, ví dụ 150000.");
        return new BigDecimal(s.replace(',', '.'));
    }
    // Tự động tạo mã lô và nhập thuốc vào kho
public void nhapLoTuForm(
        Thuoc t,
        String soLo,
        LocalDate han,
        String sl,
        String gia
) throws SQLException {

    if (han == null) {

        throw new IllegalArgumentException(
                "Vui lòng chọn hạn sử dụng."
        );
    }

    // Tự sinh mã lô có độ dài 20 ký tự
    String maLo = "LO" + java.util.UUID.randomUUID()
            .toString()
            .replace("-", "")
            .substring(0, 18);

    // Sử dụng lại hàm nhập lô đã viết trước đó
    nhapLo(
            t,
            maLo,
            soLo,
            han.format(NGAY),
            sl,
            gia
    );
}
// Tính tổng tồn kho khả dụng của thuốc được chọn
public long tonHienTai(Kho kho, Thuoc t) {

    return kho.dong().stream()
            .filter(d -> d.thuoc().maThuoc()
                    .equals(t.maThuoc()))
            .mapToLong(Dong::tonKhaDung)
            .sum();
}
}