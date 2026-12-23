/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.cliniccare.gui.dialog;

import java.awt.Font;
import com.cliniccare.bus.NhanSuBUS;
import com.cliniccare.dao.NhanSuDAO;
import com.cliniccare.entity.ChuyenKhoa;
import com.cliniccare.entity.NhanVien;
import com.cliniccare.utils.TrangThaiConstants;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
/**
 *
 * @author Manh Ngo
 */
public class DlgNhanSu extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DlgNhanSu.class.getName());
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{8,10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final String PW_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final NhanSuBUS nhanSuBUS = new NhanSuBUS();
    private NhanVien nhanVienSua;
    private boolean isEdit = false;
    private List<ChuyenKhoa> dsChuyenKhoa;

    private boolean daLuu = false;
    private boolean dangKhoaState = false;
    private boolean passwordVisible = false;
    private boolean dangNapDuLieu = false;
    private char defaultEchoChar = '•';
    private JButton btnEye;

    /**
     * Creates new form DlgNhanSu
     */
    public DlgNhanSu(java.awt.Frame parent, boolean modal) {
        this(parent, (NhanVien) null);
    }
    
    public DlgNhanSu(Window owner, NhanVien nhanVienSua) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.nhanVienSua = nhanVienSua;
        this.isEdit = (nhanVienSua != null);
        this.dsChuyenKhoa = nhanSuBUS.layDanhSachChuyenKhoa();
        if (this.isEdit) {
            this.dangKhoaState = nhanVienSua.isDangKhoa();
        }
        initComponents();
        initCustomUI();
        setLocationRelativeTo(owner);
    }
    
    public boolean isDaLuu() {
        return daLuu;
    }

    private void initCustomUI() {
        setTitle(isEdit ? "Cập nhật Nhân sự & Gán Chuyên khoa" : "Thêm Tài khoản Nhân sự mới");
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);

        // Phím ESC để đóng nhanh
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // Header
        pnlHeader.setBackground(Color.WHITE);
        pnlHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#E2E8F0")),
                new EmptyBorder(16, 22, 16, 22)
        ));
        lblTieuDe.setText(isEdit ? "Cập nhật Nhân sự & Gán Chuyên khoa" : "Thêm Tài khoản Nhân sự mới");
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTieuDe.setForeground(Color.decode("#0F172A"));

        if (isEdit) {
            lblMaNV.setText("Mã NV: " + nhanVienSua.getMaNhanVien());
            lblMaNV.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblMaNV.setForeground(Color.decode("#475569"));
            lblMaNV.setOpaque(true);
            lblMaNV.setBackground(Color.decode("#F1F5F9"));
            lblMaNV.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.decode("#E2E8F0"), 1),
                    new EmptyBorder(3, 8, 3, 8)
            ));
            lblMaNV.setVisible(true);
        } else {
            lblMaNV.setVisible(false);
        }

        // Body & khóa chiều cao từng hàng cho gọn (tránh BoxLayout kéo giãn ô)
        pnlBody.setBackground(Color.WHITE);
        pnlRow1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        pnlRow1.setPreferredSize(new Dimension(556, 76));
        pnlRow2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        pnlRow2.setPreferredSize(new Dimension(556, 76));
        pnlRow3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        pnlRow3.setPreferredSize(new Dimension(556, 76));

        // Style toàn bộ nhãn
        for (JLabel lbl : new JLabel[]{
            lblHoTen, lblSdt, lblEmail, lblMatKhau, lblTrangThai,
            lblVaiTro, lblChuyenKhoa, lblGiaKham, lblHocVi
        }) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(Color.decode("#334155"));
        }
        lblChuyenMonBS.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblChuyenMonBS.setForeground(Color.decode("#64748B"));

        // Style các ô nhập liệu
        styleInput(txtHoTen, "vd: BS. Trần Hoàng Minh");
        styleInput(txtSdt, "vd: 0908123456");
        styleInput(txtEmail, "vd: minh.tran@cliniccare.vn");
        styleInput(txtHocVi, "vd: BS. CKI, ThS.BS");

        txtGiaKham.setEditable(false);
        txtGiaKham.setFocusable(false);
        txtGiaKham.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtGiaKham.setForeground(Color.decode("#64748B"));
        txtGiaKham.setBackground(Color.decode("#F1F5F9"));
        txtGiaKham.setPreferredSize(new Dimension(200, 38));
        txtGiaKham.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        txtGiaKham.setToolTipText("Lấy tự động từ bảng Chuyên khoa (GiaKhamCoBan)");

        // Mật khẩu + nút Tạo ngẫu nhiên + nút mắt ẩn/hiện
        defaultEchoChar = txtMatKhau.getEchoChar();
        txtMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMatKhau.setPreferredSize(new Dimension(200, 38));
        txtMatKhau.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        btnEye = new JButton(taoIconMat(false));
        btnEye.setBorderPainted(false);
        btnEye.setContentAreaFilled(false);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEye.setToolTipText("Hiện / ẩn mật khẩu");
        btnEye.setPreferredSize(new Dimension(32, 30));
        btnEye.addActionListener(e -> setPasswordVisible(!passwordVisible));
        txtMatKhau.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, btnEye);

        btnTaoNgauNhien.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnTaoNgauNhien.setForeground(Color.decode("#0F766E"));
        btnTaoNgauNhien.setBorderPainted(false);
        btnTaoNgauNhien.setContentAreaFilled(false);
        btnTaoNgauNhien.setFocusPainted(false);
        btnTaoNgauNhien.setMargin(new Insets(0, 0, 0, 0));
        btnTaoNgauNhien.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTaoNgauNhien.addActionListener(e -> {
            txtMatKhau.setText(sinhMatKhauNgauNhien());
            setPasswordVisible(true);
        });

        // Segmented Hoạt động / Bị khóa
        pnlSegTrangThai.setPreferredSize(new Dimension(200, 38));
        for (JButton btn : new JButton[]{btnHoatDong, btnBiKhoa}) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        btnHoatDong.addActionListener(e -> {
            dangKhoaState = false;
            capNhatSegmentedTrangThai();
        });
        btnBiKhoa.addActionListener(e -> {
            dangKhoaState = true;
            capNhatSegmentedTrangThai();
        });

        // Chuyển card THEM / SUA trong pnlSlotRow2
        CardLayout cl = (CardLayout) pnlSlotRow2.getLayout();
        cl.show(pnlSlotRow2, isEdit ? "SUA" : "THEM");

        // ComboBox Vai trò & Chuyên khoa
        dangNapDuLieu = true;
        cboVaiTro.setModel(new DefaultComboBoxModel<>(new String[]{"Bác sĩ", "Lễ tân"}));
        cboVaiTro.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboVaiTro.setPreferredSize(new Dimension(200, 38));
        cboVaiTro.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        DefaultComboBoxModel<String> ckModel = new DefaultComboBoxModel<>();
        for (ChuyenKhoa ck : dsChuyenKhoa) {
            ckModel.addElement(ck.getTenChuyenKhoa());
        }
        cboChuyenKhoa.setModel(ckModel);
        cboChuyenKhoa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboChuyenKhoa.setPreferredSize(new Dimension(200, 38));
        cboChuyenKhoa.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        dangNapDuLieu = false;

        cboVaiTro.addActionListener(e -> {
            if (!dangNapDuLieu) capNhatTrangThaiTheoVaiTro();
        });
        cboChuyenKhoa.addActionListener(e -> {
            if (!dangNapDuLieu) capNhatGiaKhamTheoChuyenKhoa();
        });

        // Hộp Thông tin chuyên môn Bác sĩ
        pnlChuyenMonBS.setOpaque(false);
        pnlChuyenMonBS.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #F8FAFC");
        pnlChuyenMonBS.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 10, new Insets(12, 14, 14, 14)));
        pnlChuyenMonBS.setMaximumSize(new Dimension(Integer.MAX_VALUE, 114));
        pnlChuyenMonBS.setPreferredSize(new Dimension(556, 114));

        // Hộp Đặt lại mật khẩu
        pnlResetMK.setOpaque(false);
        pnlResetMK.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #F8FAFC");
        pnlResetMK.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(10, 0, 0, 0),
                new RoundedCardBorder(Color.decode("#E2E8F0"), 8, new Insets(10, 12, 10, 12))
        ));
        pnlResetMK.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        pnlResetMK.setPreferredSize(new Dimension(556, 56));
        chkResetMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkResetMatKhau.setForeground(Color.decode("#334155"));
        chkResetMatKhau.setFocusPainted(false);

        // Footer
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.decode("#E2E8F0")),
                new EmptyBorder(0, 22, 0, 22)
        ));
        btnHuy.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnHuy.setPreferredSize(new Dimension(80, 36));
        btnHuy.setFocusPainted(false);
        btnHuy.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHuy.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #FFFFFF; foreground: #334155; borderColor: #CBD5E1; hoverBackground: #F8FAFC");
        btnHuy.addActionListener(e -> dispose());

        btnLuu.setText(isEdit ? "Lưu thay đổi" : "Tạo tài khoản");
        btnLuu.setIcon(isEdit ? taoIconSave() : taoIconUserPlus());
        btnLuu.setIconTextGap(8);
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLuu.setPreferredSize(new Dimension(isEdit ? 144 : 150, 36));
        btnLuu.setFocusPainted(false);
        btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuu.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; borderWidth: 0; focusWidth: 0; "
                + "background: #0F766E; foreground: #FFFFFF; "
                + "hoverBackground: #115E59; pressedBackground: #134E4A");
        btnLuu.addActionListener(e -> xuLyLuu());

        // Nạp chế độ
        if (isEdit) {
            pnlResetMK.setVisible(true);
            napDuLieuSua();
        } else {
            pnlResetMK.setVisible(false);
            capNhatTrangThaiTheoVaiTro();
        }

        pack();
    }

    private void styleInput(javax.swing.JTextField tf, String placeholder) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(200, 38));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    }

    private void napDuLieuSua() {
        dangNapDuLieu = true;
        txtHoTen.setText(nullToEmpty(nhanVienSua.getHoTen()));
        txtSdt.setText(nullToEmpty(nhanVienSua.getSoDienThoai()));
        txtEmail.setText(nullToEmpty(nhanVienSua.getEmail()));
        txtEmail.setEditable(false);
        txtEmail.setFocusable(false);
        txtEmail.setBackground(Color.decode("#F1F5F9"));
        txtEmail.setForeground(Color.decode("#64748B"));
        txtEmail.setToolTipText("Email đăng nhập cố định để đồng bộ tài khoản.");

        txtHocVi.setText(nullToEmpty(nhanVienSua.getHocVi()));
        cboVaiTro.setSelectedItem(nhanVienSua.isBacSi() ? "Bác sĩ" : "Lễ tân");

        if (nhanVienSua.getMaChuyenKhoa() != null) {
            for (int i = 0; i < dsChuyenKhoa.size(); i++) {
                if (nhanVienSua.getMaChuyenKhoa().equals(dsChuyenKhoa.get(i).getMaChuyenKhoa())) {
                    cboChuyenKhoa.setSelectedIndex(i);
                    break;
                }
            }
        }
        dangNapDuLieu = false;

        capNhatSegmentedTrangThai();
        capNhatTrangThaiTheoVaiTro();
    }

    private void capNhatTrangThaiTheoVaiTro() {
        boolean isBacSi = "Bác sĩ".equals(String.valueOf(cboVaiTro.getSelectedItem()));
        cboChuyenKhoa.setEnabled(isBacSi && !dsChuyenKhoa.isEmpty());
        pnlChuyenMonBS.setVisible(isBacSi);
        capNhatGiaKhamTheoChuyenKhoa();
        pack();
    }

    private void capNhatGiaKhamTheoChuyenKhoa() {
        boolean isBacSi = "Bác sĩ".equals(String.valueOf(cboVaiTro.getSelectedItem()));
        if (!isBacSi) {
            txtGiaKham.setText("—");
            return;
        }
        int idx = cboChuyenKhoa.getSelectedIndex();
        if (idx >= 0 && idx < dsChuyenKhoa.size()) {
            BigDecimal gia = dsChuyenKhoa.get(idx).getGiaKhamCoBan();
            txtGiaKham.setText(gia != null ? dinhDangTien(gia) : "0");
        } else {
            txtGiaKham.setText("0");
        }
    }

    private void capNhatSegmentedTrangThai() {
        if (!dangKhoaState) {
            btnHoatDong.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 6; background: #0F766E; foreground: #FFFFFF; borderColor: #0F766E; hoverBackground: #115E59");
            btnBiKhoa.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 6; background: #FFFFFF; foreground: #475569; borderColor: #CBD5E1; hoverBackground: #F8FAFC");
        } else {
            btnHoatDong.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 6; background: #FFFFFF; foreground: #475569; borderColor: #CBD5E1; hoverBackground: #F8FAFC");
            btnBiKhoa.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 6; background: #DC2626; foreground: #FFFFFF; borderColor: #DC2626; hoverBackground: #B91C1C");
        }
    }

    private void setPasswordVisible(boolean visible) {
        this.passwordVisible = visible;
        txtMatKhau.setEchoChar(visible ? (char) 0 : defaultEchoChar);
        btnEye.setIcon(taoIconMat(visible));
    }

    private void xuLyLuu() {
        String hoTen = txtHoTen.getText().trim();
        if (hoTen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ và tên không được để trống.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            txtHoTen.requestFocus();
            return;
        }

        String sdt = txtSdt.getText().replaceAll("\\s+", "").trim();
        if ((!isEdit || !sdt.isEmpty()) && !PHONE_PATTERN.matcher(sdt).matches()) {
            JOptionPane.showMessageDialog(this, "Số điện thoại phải bắt đầu bằng 0 và có 9–11 chữ số.", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            txtSdt.requestFocus();
            return;
        }

        boolean isBacSi = "Bác sĩ".equals(String.valueOf(cboVaiTro.getSelectedItem()));
        String roleCode = isBacSi ? NhanSuDAO.ROLE_BAC_SI : NhanSuDAO.ROLE_LE_TAN;
        ChuyenKhoa ckChon = null;
        if (isBacSi) {
            int idx = cboChuyenKhoa.getSelectedIndex();
            if (idx < 0 || idx >= dsChuyenKhoa.size()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn chuyên khoa cho Bác sĩ.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ckChon = dsChuyenKhoa.get(idx);
        }

        if (!isEdit) {
            luuThemMoi(hoTen, sdt, isBacSi, roleCode, ckChon);
        } else {
            luuCapNhat(hoTen, sdt, isBacSi, roleCode, ckChon);
        }
    }

    private void luuThemMoi(String hoTen, String sdt, boolean isBacSi, String roleCode, ChuyenKhoa ckChon) {
        String email = txtEmail.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword());

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Email đăng nhập không hợp lệ.", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }
        if (matKhau.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu khởi tạo tối thiểu 6 ký tự.", "Mật khẩu quá ngắn", JOptionPane.WARNING_MESSAGE);
            txtMatKhau.requestFocus();
            return;
        }

        try {
            if (nhanSuBUS.kiemTraEmailTonTai(email)) {
                JOptionPane.showMessageDialog(this, "Email này đã được sử dụng trong hệ thống.", "Trùng email", JOptionPane.WARNING_MESSAGE);
                txtEmail.requestFocus();
                return;
            }

            NhanVien nvMoi = new NhanVien();
            nvMoi.setHoTen(hoTen);
            nvMoi.setSoDienThoai(sdt);
            nvMoi.setVaiTro(roleCode);
            nvMoi.setChucVu(isBacSi ? "Bác sĩ điều trị" : "Lễ tân - Thu ngân");
            nvMoi.setTrangThai(TrangThaiConstants.TK_HOAT_DONG);
            nvMoi.setTrangThaiTaiKhoan(TrangThaiConstants.TK_HOAT_DONG);

            if (isBacSi) {
                nvMoi.setMaChuyenKhoa(ckChon.getMaChuyenKhoa());
                nvMoi.setHocVi(txtHocVi.getText().trim());
                nvMoi.setSoNamKinhNghiem(0);
            }

            if (nhanSuBUS.themNhanSu(nvMoi, email, matKhau)) {
                daLuu = true;
                JOptionPane.showMessageDialog(this,
                        "Đã tạo tài khoản " + nvMoi.getMaNhanVien() + " (" + email + ") thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể tạo tài khoản nhân sự.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi SQL khi tạo tài khoản nhân sự:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void luuCapNhat(String hoTen, String sdt, boolean isBacSi, String roleCode, ChuyenKhoa ckChon) {
        boolean resetMK = chkResetMatKhau.isSelected();
        boolean doiVaiTro = !roleCode.equalsIgnoreCase(nhanVienSua.getVaiTro());

        NhanVien nvCapNhat = new NhanVien();
        nvCapNhat.setMaNhanVien(nhanVienSua.getMaNhanVien());
        nvCapNhat.setMaTaiKhoan(nhanVienSua.getMaTaiKhoan());
        nvCapNhat.setHoTen(hoTen);
        nvCapNhat.setNgaySinh(nhanVienSua.getNgaySinh());
        nvCapNhat.setGioiTinh(nhanVienSua.getGioiTinh());
        nvCapNhat.setSoDienThoai(sdt.isEmpty() ? nhanVienSua.getSoDienThoai() : sdt);
        nvCapNhat.setChucVu(doiVaiTro
                ? (isBacSi ? "Bác sĩ điều trị" : "Lễ tân - Thu ngân")
                : nhanVienSua.getChucVu());
        nvCapNhat.setVaiTro(roleCode);
        nvCapNhat.setTrangThaiTaiKhoan(dangKhoaState ? NhanSuDAO.TRANG_THAI_KHOA : TrangThaiConstants.TK_HOAT_DONG);

        if (isBacSi) {
            nvCapNhat.setMaChuyenKhoa(ckChon.getMaChuyenKhoa());
            nvCapNhat.setHocVi(txtHocVi.getText().trim());
            nvCapNhat.setSoNamKinhNghiem(nhanVienSua.getSoNamKinhNghiem());
            nvCapNhat.setPhongKham(nhanVienSua.getPhongKham());
            nvCapNhat.setGioiThieu(nhanVienSua.getGioiThieu());
        }

        try {
            if (nhanSuBUS.capNhatNhanSu(nvCapNhat, resetMK)) {
                daLuu = true;
                String msg = resetMK
                        ? "Đã cập nhật hồ sơ " + nvCapNhat.getMaNhanVien()
                          + " và đặt lại mật khẩu về 123456!\n(Lưu ý: gửi Email tự động chưa kết nối SMTP.)"
                        : "Đã cập nhật hồ sơ " + nvCapNhat.getMaNhanVien() + " thành công!";
                JOptionPane.showMessageDialog(this, msg, "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể cập nhật nhân sự.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi SQL khi cập nhật nhân sự:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String dinhDangTien(BigDecimal amount) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols();
        sym.setGroupingSeparator('.');
        return new DecimalFormat("#,###", sym).format(amount);
    }

    private String sinhMatKhauNgauNhien() {
        StringBuilder sb = new StringBuilder("Cc@");
        for (int i = 0; i < 6; i++) {
            sb.append(PW_CHARS.charAt(RANDOM.nextInt(PW_CHARS.length())));
        }
        return sb.toString();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private Icon taoIconMat(boolean visible) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.decode("#64748B"));
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(x + 1, y + 4, 14, 10, 15, 150);
                g2.drawArc(x + 1, y + 2, 14, 10, 195, 150);
                g2.drawOval(x + 6, y + 6, 4, 4);
                if (!visible) {
                    g2.drawLine(x + 3, y + 13, x + 13, y + 3);
                }
                g2.dispose();
            }
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    private Icon taoIconSave() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(x + 2, y + 2, 12, 12, 2, 2);
                g2.drawRect(x + 5, y + 2, 6, 4);
                g2.drawRect(x + 4, y + 9, 8, 5);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    private Icon taoIconUserPlus() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(x + 3, y + 2, 6, 6);
                g2.drawArc(x + 1, y + 9, 10, 8, 0, 180);
                g2.drawLine(x + 13, y + 5, x + 13, y + 11);
                g2.drawLine(x + 10, y + 8, x + 16, y + 8);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    private static class RoundedCardBorder extends AbstractBorder {
        private final Color color;
        private final int arc;
        private final Insets insets;

        RoundedCardBorder(Color color, int arc, Insets insets) {
            this.color = color;
            this.arc = arc;
            this.insets = insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return insets;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        pnlHeaderLeft = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        lblMaNV = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlRow1 = new javax.swing.JPanel();
        pnlHoTen = new javax.swing.JPanel();
        txtHoTen = new javax.swing.JTextField();
        lblHoTen = new javax.swing.JLabel();
        pnlSdt = new javax.swing.JPanel();
        lblSdt = new javax.swing.JLabel();
        txtSdt = new javax.swing.JTextField();
        pnlRow2 = new javax.swing.JPanel();
        pnlEmail = new javax.swing.JPanel();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        pnlSlotRow2 = new javax.swing.JPanel();
        pnlMatKhau = new javax.swing.JPanel();
        pnlPwTop = new javax.swing.JPanel();
        lblMatKhau = new javax.swing.JLabel();
        btnTaoNgauNhien = new javax.swing.JButton();
        txtMatKhau = new javax.swing.JPasswordField();
        pnlTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        pnlSegTrangThai = new javax.swing.JPanel();
        btnHoatDong = new javax.swing.JButton();
        btnBiKhoa = new javax.swing.JButton();
        pnlRow3 = new javax.swing.JPanel();
        pnlVaiTro = new javax.swing.JPanel();
        lblVaiTro = new javax.swing.JLabel();
        cboVaiTro = new javax.swing.JComboBox<>();
        pnlChuyenKhoa = new javax.swing.JPanel();
        lblChuyenKhoa = new javax.swing.JLabel();
        cboChuyenKhoa = new javax.swing.JComboBox<>();
        pnlChuyenMonBS = new javax.swing.JPanel();
        lblChuyenMonBS = new javax.swing.JLabel();
        pnlRowBS = new javax.swing.JPanel();
        pnlGiaKham = new javax.swing.JPanel();
        lblGiaKham = new javax.swing.JLabel();
        txtGiaKham = new javax.swing.JTextField();
        pnlHocVi = new javax.swing.JPanel();
        lblHocVi = new javax.swing.JLabel();
        txtHocVi = new javax.swing.JTextField();
        pnlResetMK = new javax.swing.JPanel();
        chkResetMatKhau = new javax.swing.JCheckBox();
        pnlFooter = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnLuu = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        setModal(true);
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 16, 22));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        pnlHeaderLeft.setOpaque(false);
        pnlHeaderLeft.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        lblTieuDe.setText("Thêm Tài khoản Nhân sự mới");
        pnlHeaderLeft.add(lblTieuDe);

        lblMaNV.setText("Mã NV: NV001");
        pnlHeaderLeft.add(lblMaNV);

        pnlHeader.add(pnlHeaderLeft, java.awt.BorderLayout.WEST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlBody.setBackground(new java.awt.Color(255, 255, 255));
        pnlBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 22, 10, 22));
        pnlBody.setLayout(new javax.swing.BoxLayout(pnlBody, javax.swing.BoxLayout.PAGE_AXIS));

        pnlRow1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlRow1.setOpaque(false);
        pnlRow1.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlHoTen.setOpaque(false);
        pnlHoTen.setLayout(new java.awt.BorderLayout(0, 6));

        txtHoTen.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlHoTen.add(txtHoTen, java.awt.BorderLayout.CENTER);

        lblHoTen.setText("Họ và tên");
        pnlHoTen.add(lblHoTen, java.awt.BorderLayout.NORTH);

        pnlRow1.add(pnlHoTen);

        pnlSdt.setOpaque(false);
        pnlSdt.setLayout(new java.awt.BorderLayout(0, 6));

        lblSdt.setText("Số điện thoại");
        pnlSdt.add(lblSdt, java.awt.BorderLayout.NORTH);

        txtSdt.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlSdt.add(txtSdt, java.awt.BorderLayout.CENTER);

        pnlRow1.add(pnlSdt);

        pnlBody.add(pnlRow1);

        pnlRow2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlRow2.setOpaque(false);
        pnlRow2.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlEmail.setOpaque(false);
        pnlEmail.setLayout(new java.awt.BorderLayout(0, 6));

        lblEmail.setText("Email đăng nhập");
        pnlEmail.add(lblEmail, java.awt.BorderLayout.NORTH);

        txtEmail.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlEmail.add(txtEmail, java.awt.BorderLayout.CENTER);

        pnlRow2.add(pnlEmail);

        pnlSlotRow2.setOpaque(false);
        pnlSlotRow2.setLayout(new java.awt.CardLayout());

        pnlMatKhau.setOpaque(false);
        pnlMatKhau.setLayout(new java.awt.BorderLayout(0, 6));

        pnlPwTop.setOpaque(false);
        pnlPwTop.setLayout(new java.awt.BorderLayout());

        lblMatKhau.setText("Mật khẩu khởi tạo");
        pnlPwTop.add(lblMatKhau, java.awt.BorderLayout.WEST);

        btnTaoNgauNhien.setText("Tạo ngẫu nhiên");
        pnlPwTop.add(btnTaoNgauNhien, java.awt.BorderLayout.EAST);

        pnlMatKhau.add(pnlPwTop, java.awt.BorderLayout.NORTH);

        txtMatKhau.setText("Clinic@2026");
        txtMatKhau.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlMatKhau.add(txtMatKhau, java.awt.BorderLayout.CENTER);

        pnlSlotRow2.add(pnlMatKhau, "THEM");

        pnlTrangThai.setOpaque(false);
        pnlTrangThai.setLayout(new java.awt.BorderLayout(0, 6));

        lblTrangThai.setText("Trạng thái tài khoản");
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);

        pnlSegTrangThai.setOpaque(false);
        pnlSegTrangThai.setLayout(new java.awt.GridLayout(1, 2, 6, 0));

        btnHoatDong.setText("Hoạt động");
        pnlSegTrangThai.add(btnHoatDong);

        btnBiKhoa.setText("Bị khóa");
        pnlSegTrangThai.add(btnBiKhoa);

        pnlTrangThai.add(pnlSegTrangThai, java.awt.BorderLayout.CENTER);

        pnlSlotRow2.add(pnlTrangThai, "SUA");

        pnlRow2.add(pnlSlotRow2);

        pnlBody.add(pnlRow2);

        pnlRow3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlRow3.setOpaque(false);
        pnlRow3.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlVaiTro.setOpaque(false);
        pnlVaiTro.setLayout(new java.awt.BorderLayout(0, 6));

        lblVaiTro.setText("Vai trò phân quyền");
        pnlVaiTro.add(lblVaiTro, java.awt.BorderLayout.NORTH);

        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bác sĩ", "Lễ tân" }));
        cboVaiTro.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlVaiTro.add(cboVaiTro, java.awt.BorderLayout.CENTER);

        pnlRow3.add(pnlVaiTro);

        pnlChuyenKhoa.setOpaque(false);
        pnlChuyenKhoa.setLayout(new java.awt.BorderLayout(0, 6));

        lblChuyenKhoa.setText("Chuyên khoa phụ trách");
        pnlChuyenKhoa.add(lblChuyenKhoa, java.awt.BorderLayout.NORTH);

        cboChuyenKhoa.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlChuyenKhoa.add(cboChuyenKhoa, java.awt.BorderLayout.CENTER);

        pnlRow3.add(pnlChuyenKhoa);

        pnlBody.add(pnlRow3);

        pnlChuyenMonBS.setBackground(new java.awt.Color(248, 250, 252));
        pnlChuyenMonBS.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 14, 14));
        pnlChuyenMonBS.setOpaque(false);
        pnlChuyenMonBS.setLayout(new java.awt.BorderLayout(0, 10));

        lblChuyenMonBS.setText("Thông tin chuyên môn Bác sĩ");
        pnlChuyenMonBS.add(lblChuyenMonBS, java.awt.BorderLayout.NORTH);

        pnlRowBS.setOpaque(false);
        pnlRowBS.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        pnlGiaKham.setOpaque(false);
        pnlGiaKham.setLayout(new java.awt.BorderLayout(0, 6));

        lblGiaKham.setText("Giá khám mặc định (VNĐ)");
        pnlGiaKham.add(lblGiaKham, java.awt.BorderLayout.NORTH);

        txtGiaKham.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlGiaKham.add(txtGiaKham, java.awt.BorderLayout.CENTER);

        pnlRowBS.add(pnlGiaKham);

        pnlHocVi.setOpaque(false);
        pnlHocVi.setLayout(new java.awt.BorderLayout(0, 6));

        lblHocVi.setText("Học hàm / Chức danh");
        pnlHocVi.add(lblHocVi, java.awt.BorderLayout.NORTH);

        txtHocVi.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlHocVi.add(txtHocVi, java.awt.BorderLayout.CENTER);

        pnlRowBS.add(pnlHocVi);

        pnlChuyenMonBS.add(pnlRowBS, java.awt.BorderLayout.CENTER);

        pnlBody.add(pnlChuyenMonBS);

        pnlResetMK.setBackground(new java.awt.Color(248, 250, 252));
        pnlResetMK.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        pnlResetMK.setOpaque(false);
        pnlResetMK.setLayout(new java.awt.BorderLayout());

        chkResetMatKhau.setText("Đặt lại mật khẩu về mặc định (123456) và gửi thông báo qua Email");
        pnlResetMK.add(chkResetMatKhau, java.awt.BorderLayout.CENTER);

        pnlBody.add(pnlResetMK);

        getContentPane().add(pnlBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 14));

        btnHuy.setText("Hủy");
        btnHuy.setPreferredSize(new java.awt.Dimension(80, 36));
        pnlFooter.add(btnHuy);

        btnLuu.setText("Tạo tài khoản");
        pnlFooter.add(btnLuu);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                DlgNhanSu dialog = new DlgNhanSu(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBiKhoa;
    private javax.swing.JButton btnHoatDong;
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnTaoNgauNhien;
    private javax.swing.JComboBox<String> cboChuyenKhoa;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JCheckBox chkResetMatKhau;
    private javax.swing.JLabel lblChuyenKhoa;
    private javax.swing.JLabel lblChuyenMonBS;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGiaKham;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblHocVi;
    private javax.swing.JLabel lblMaNV;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblSdt;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JLabel lblVaiTro;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlChuyenKhoa;
    private javax.swing.JPanel pnlChuyenMonBS;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlGiaKham;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeaderLeft;
    private javax.swing.JPanel pnlHoTen;
    private javax.swing.JPanel pnlHocVi;
    private javax.swing.JPanel pnlMatKhau;
    private javax.swing.JPanel pnlPwTop;
    private javax.swing.JPanel pnlResetMK;
    private javax.swing.JPanel pnlRow1;
    private javax.swing.JPanel pnlRow2;
    private javax.swing.JPanel pnlRow3;
    private javax.swing.JPanel pnlRowBS;
    private javax.swing.JPanel pnlSdt;
    private javax.swing.JPanel pnlSegTrangThai;
    private javax.swing.JPanel pnlSlotRow2;
    private javax.swing.JPanel pnlTrangThai;
    private javax.swing.JPanel pnlVaiTro;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGiaKham;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtHocVi;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtSdt;
    // End of variables declaration//GEN-END:variables
}
