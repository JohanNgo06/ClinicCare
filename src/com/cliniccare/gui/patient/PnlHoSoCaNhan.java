/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.cliniccare.gui.patient;
import com.cliniccare.entity.NguoiThan;
import com.cliniccare.gui.dialog.DlgNguoiThan;
import com.cliniccare.utils.ThemeUtils;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumnModel;
import com.cliniccare.entity.BenhNhan;
import com.cliniccare.utils.SessionManager;
import com.cliniccare.bus.BenhNhanBUS;
import com.cliniccare.bus.NguoiThanBUS;

/**
 *
 * @author Manh Ngo
 */
public class PnlHoSoCaNhan extends javax.swing.JPanel {

    /**
     * Creates new form PnlHoSoCaNhan
     */
    
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{8,10}$");
    private final BenhNhanBUS benhNhanBUS = new BenhNhanBUS();
    private final NguoiThanBUS nguoiThanBUS = new NguoiThanBUS();
    private BenhNhan benhNhanHienTai;
    private final List<NguoiThan> dsNguoiThan = new ArrayList<>();
    private DefaultTableModel modelNguoiThan;
    public PnlHoSoCaNhan() {
        initComponents();
        initCustomUI();
        napDuLieuTuDB();
    }

    private void initCustomUI() {
        setBackground(Color.decode("#F8FAFC"));

        // Header trang & ngày hiện tại tiếng Việt
        lblTieuDeTrang.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTieuDeTrang.setForeground(Color.decode("#0F172A"));
        lblNgayHienTai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNgayHienTai.setForeground(Color.decode("#64748B"));
        lblNgayHienTai.setText(dinhDangNgayHienTai(LocalDate.now()));

        // Card bo góc nền trắng viền mảnh #E2E8F0
        styleCard(pnlCardThongTin, 18, 20, 18, 20);
        styleCard(pnlCardNguoiThan, 18, 20, 18, 20);

        lblTieuDeTT.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTieuDeTT.setForeground(Color.decode("#0F172A"));
        lblTieuDeNT.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTieuDeNT.setForeground(Color.decode("#0F172A"));
        lblMoTaNT.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMoTaNT.setForeground(Color.decode("#64748B"));

        // Badge Mã BN bo tròn
        lblMaBenhNhan.setOpaque(false);
        lblMaBenhNhan.setForeground(Color.decode("#0F766E"));
        lblMaBenhNhan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMaBenhNhan.setBorder(new EmptyBorder(3, 10, 3, 10));

        JPanel badgeWrap = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.decode("#CCFBF1"));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(Color.decode("#99F6E4"));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badgeWrap.setOpaque(false);
        badgeWrap.add(lblMaBenhNhan, BorderLayout.CENTER);
        pnlTopThongTin.add(badgeWrap, BorderLayout.EAST);
        pnlTopThongTin.revalidate();

        // Đưa 6 nhãn trong pnlFormGrid lên nằm trên ô nhập (không phụ thuộc tên biến jLabel)
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = Color.decode("#334155");
        for (Component comp : pnlFormGrid.getComponents()) {
            if (comp instanceof JPanel fieldPanel) {
                fieldPanel.setOpaque(false);
                Component foundLabel = null;
                Component foundInput = null;
                for (Component child : fieldPanel.getComponents()) {
                    if (child instanceof JLabel lbl) {
                        foundLabel = lbl;
                    } else {
                        foundInput = child;
                    }
                }
                fieldPanel.removeAll();
                fieldPanel.setLayout(new BorderLayout(0, 6));
                if (foundLabel instanceof JLabel lbl) {
                    lbl.setFont(labelFont);
                    lbl.setForeground(labelColor);
                    fieldPanel.add(lbl, BorderLayout.NORTH);
                }
                if (foundInput != null) {
                    fieldPanel.add(foundInput, BorderLayout.CENTER);
                }
            }
        }

        // Style các ô nhập thông tin cá nhân
        cboGioiTinh.setModel(new DefaultComboBoxModel<>(new String[]{"Nam", "Nữ", "Khác"}));
        cboGioiTinh.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        ThemeUtils.styleSearchField(txtHoTen, "Nhập họ tên...");
        ThemeUtils.styleSearchField(txtNgaySinh, "dd/MM/yyyy");
        ThemeUtils.styleSearchField(txtSdt, "0909 123 456");
        ThemeUtils.styleSearchField(txtEmail, "email@domain.com");
        ThemeUtils.styleSearchField(txtDiaChi, "Nhập địa chỉ liên hệ...");

        for (JComponent c : new JComponent[]{txtHoTen, txtNgaySinh, txtSdt, txtEmail, txtDiaChi}) {
            c.putClientProperty("JTextField.showClearButton", false);
        }

        // Khóa ô Email sang chỉ đọc (email đăng nhập lấy từ bảng TaiKhoan)
        txtEmail.setEditable(false);
        txtEmail.setBackground(Color.decode("#F8FAFC"));
        txtEmail.setToolTipText("Email đăng nhập được quản lý ở tài khoản.");

        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);
        for (JComponent c : new JComponent[]{txtHoTen, txtNgaySinh, cboGioiTinh, txtSdt, txtEmail, txtDiaChi}) {
            c.setFont(inputFont);
            c.setPreferredSize(new Dimension(200, 36));
        }

        String primaryBtnStyle = "arc: 8; borderWidth: 0; focusWidth: 0; "
                + "background: #0F766E; foreground: #FFFFFF; "
                + "hoverBackground: #115E59; pressedBackground: #134E4A; "
                + "focusedBackground: #0F766E";
        Cursor hand = new Cursor(Cursor.HAND_CURSOR);
        for (JButton btn : new JButton[]{btnCapNhat, btnThemNguoiThan}) {
            btn.setFocusable(false);
            btn.setFocusPainted(false);
            btn.putClientProperty(FlatClientProperties.STYLE, primaryBtnStyle);
            btn.setCursor(hand);
        }
        btnCapNhat.setPreferredSize(new Dimension(112, 36));
        btnThemNguoiThan.setPreferredSize(new Dimension(156, 36));

        // Cấu hình bảng Người thân
        cauHinhBangNguoiThan();

        // Mở dialog/thông báo modal sau khi nút hoàn tất sự kiện click
        btnCapNhat.addActionListener(e -> SwingUtilities.invokeLater(() -> {
            xuLyCapNhatHoSo();
            btnCapNhat.getModel().setPressed(false);
            btnCapNhat.getModel().setArmed(false);
            btnCapNhat.repaint();
        }));

        btnThemNguoiThan.addActionListener(e -> {
            btnThemNguoiThan.getModel().setPressed(false);
            btnThemNguoiThan.getModel().setArmed(false);
            SwingUtilities.invokeLater(() -> {
                moDialogNguoiThan(null);
                btnThemNguoiThan.getModel().setRollover(false);
                btnThemNguoiThan.repaint();
            });
        });
    }

    private void styleCard(JPanel panel, int top, int left, int bottom, int right) {
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #FFFFFF");
        panel.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 12, new Insets(top, left, bottom, right)));
    }

    private void cauHinhBangNguoiThan() {
        String[] cols = {"Họ tên", "Quan hệ", "Ngày sinh", "SĐT", "Tiền sử dị ứng", "Thao tác"};
        modelNguoiThan = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Chỉ cột Thao tác cho phép tương tác nút
            }
        };
        tblNguoiThan.setModel(modelNguoiThan);
        tblNguoiThan.setRowHeight(48);
        tblNguoiThan.setShowHorizontalLines(true);
        tblNguoiThan.setShowVerticalLines(false);
        tblNguoiThan.setGridColor(Color.decode("#F1F5F9"));
        tblNguoiThan.setSelectionBackground(Color.decode("#F8FAFC"));
        tblNguoiThan.setSelectionForeground(Color.decode("#0F172A"));
        tblNguoiThan.setIntercellSpacing(new Dimension(0, 1));
        tblNguoiThan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblNguoiThan.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = tblNguoiThan.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setBackground(Color.decode("#F8FAFC"));
        header.setForeground(Color.decode("#475569"));
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#E2E8F0")));

        // Padding gọn cho header
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(Color.decode("#F8FAFC"));
                setForeground(Color.decode("#475569"));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(column == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        };
        TableColumnModel cm = tblNguoiThan.getColumnModel();
        for (int i = 0; i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Độ rộng cột tham khảo
        int[] widths = {170, 90, 110, 125, 220, 145};
        for (int i = 0; i < widths.length; i++) {
            cm.getColumn(i).setPreferredWidth(widths[i]);
        }
        cm.getColumn(5).setMinWidth(140);
        cm.getColumn(5).setMaxWidth(160);

        // Renderer text có padding trái phải
        DefaultTableCellRenderer paddedCell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(isSelected ? Color.decode("#F8FAFC") : Color.WHITE);
                setForeground(Color.decode("#1E293B"));
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        for (int i = 0; i <= 3; i++) {
            cm.getColumn(i).setCellRenderer(paddedCell);
        }

        // Renderer cảnh báo vàng cam cho cột Tiền sử dị ứng
                javax.swing.Icon warningIcon = new javax.swing.Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int[] xs = {x + 8, x + 14, x + 2};
                int[] ys = {y + 1, y + 13, y + 13};
                g2.setColor(Color.decode("#FEF3C7"));
                g2.fillPolygon(xs, ys, 3);
                g2.setStroke(new java.awt.BasicStroke(
                        1.3f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                g2.setColor(Color.decode("#D97706"));
                g2.drawPolygon(xs, ys, 3);
                g2.drawLine(x + 8, y + 5, x + 8, y + 8);
                g2.fillOval(x + 7, y + 10, 2, 2);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 16; }

            @Override
            public int getIconHeight() { return 15; }
        };

        // Renderer cảnh báo vàng cam cho cột Tiền sử dị ứng
        cm.getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(isSelected ? Color.decode("#F8FAFC") : Color.WHITE);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setIconTextGap(6);
                String text = value == null ? "" : value.toString().trim();
                if (text.isEmpty() || text.equalsIgnoreCase("Không có")) {
                    setIcon(null);
                    setText("Không có");
                    setForeground(Color.decode("#94A3B8"));
                } else {
                    setIcon(warningIcon);
                    setText(text);
                    setForeground(Color.decode("#1E293B"));
                }
                return this;
            }
        });

        // Renderer & Editor 2 nút Sửa / Xóa cho cột Thao tác
        ActionCellEditor actionHandler = new ActionCellEditor();
        cm.getColumn(5).setCellRenderer(actionHandler);
        cm.getColumn(5).setCellEditor(actionHandler);

        scrNguoiThan.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 8, new Insets(1, 1, 1, 1)));
        scrNguoiThan.getViewport().setBackground(Color.WHITE);
    }

    private void napDuLieuTuDB() {
        if (!SessionManager.isLoggedIn()) {
            lblMaBenhNhan.setText("Mã BN: ---");
            btnCapNhat.setEnabled(false);
            btnThemNguoiThan.setEnabled(false);
            dsNguoiThan.clear();
            capNhatBangNguoiThan();
            return;
        }

        int maTaiKhoan = SessionManager.maTaiKhoan;
        benhNhanHienTai = benhNhanBUS.layTheoMaTaiKhoan(maTaiKhoan);

        if (benhNhanHienTai == null) {
            lblMaBenhNhan.setText("Mã BN: ---");
            btnCapNhat.setEnabled(false);
            btnThemNguoiThan.setEnabled(false);
            dsNguoiThan.clear();
            capNhatBangNguoiThan();
            return;
        }

        btnCapNhat.setEnabled(true);
        btnThemNguoiThan.setEnabled(true);
        lblMaBenhNhan.setText("Mã BN: " + benhNhanHienTai.getMaBenhNhan());
        txtHoTen.setText(nullToEmpty(benhNhanHienTai.getHoTen()));
        txtNgaySinh.setText(benhNhanHienTai.getNgaySinh() != null
                ? benhNhanHienTai.getNgaySinh().format(DATE_FMT) : "");
        if (benhNhanHienTai.getGioiTinh() != null) {
            cboGioiTinh.setSelectedItem(benhNhanHienTai.getGioiTinh());
        }
        txtSdt.setText(nullToEmpty(benhNhanHienTai.getSdt()));
        txtEmail.setText(nullToEmpty(benhNhanHienTai.getEmail()));
        txtDiaChi.setText(nullToEmpty(benhNhanHienTai.getDiaChi()));

        napDanhSachNguoiThan();
    }

    private void napDanhSachNguoiThan() {
        dsNguoiThan.clear();
        if (benhNhanHienTai != null) {
            dsNguoiThan.addAll(nguoiThanBUS.layDanhSach(benhNhanHienTai.getMaBenhNhan()));
        }
        capNhatBangNguoiThan();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private void capNhatBangNguoiThan() {
        modelNguoiThan.setRowCount(0);
        for (NguoiThan nt : dsNguoiThan) {
            String ngay = nt.getNgaySinh() != null ? nt.getNgaySinh().format(DATE_FMT) : "";
            String diUng = (nt.getTienSuDiUng() == null || nt.getTienSuDiUng().isBlank())
                    ? "Không có" : nt.getTienSuDiUng();
            modelNguoiThan.addRow(new Object[]{
                nt.getHoTen(), nt.getQuanHe(), ngay, nt.getSdt(), diUng, ""
            });
        }
    }

     private void xuLyCapNhatHoSo() {
        if (benhNhanHienTai == null) {
            return;
        }

        String hoTen = txtHoTen.getText().trim();
        String ngayStr = txtNgaySinh.getText().trim();
        String sdt = txtSdt.getText().replaceAll("\\s+", "").trim();
        String diaChi = txtDiaChi.getText().trim();

        if (hoTen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ tên không được để trống.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            txtHoTen.requestFocus();
            return;
        }

        LocalDate ns;
        try {
            ns = LocalDate.parse(ngayStr, DATE_FMT);
            if (ns.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Ngày sinh không hợp lệ.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                txtNgaySinh.requestFocus();
                return;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải theo định dạng dd/MM/yyyy.", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            txtNgaySinh.requestFocus();
            return;
        }

        if (!PHONE_PATTERN.matcher(sdt).matches()) {
            JOptionPane.showMessageDialog(this, "Số điện thoại phải bắt đầu bằng 0 và có 9–11 chữ số.", "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            txtSdt.requestFocus();
            return;
        }

        BenhNhan bnCapNhat = new BenhNhan(
                benhNhanHienTai.getMaBenhNhan(),
                benhNhanHienTai.getMaTaiKhoan(),
                hoTen,
                ns,
                String.valueOf(cboGioiTinh.getSelectedItem()),
                sdt,
                benhNhanHienTai.getEmail(),
                benhNhanHienTai.getCccd(),
                diaChi,
                benhNhanHienTai.getNhomMau(),
                benhNhanHienTai.getTienSuDiUng(),
                benhNhanHienTai.getBenhNen()
        );

        if (benhNhanBUS.capNhat(bnCapNhat)) {
            benhNhanHienTai = bnCapNhat;
            JOptionPane.showMessageDialog(this, "Đã cập nhật hồ sơ cá nhân thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại. Vui lòng kiểm tra kết nối SQL Server.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moDialogNguoiThan(NguoiThan ntSua) {
        if (benhNhanHienTai == null) {
            return;
        }

        java.awt.Window win = SwingUtilities.getWindowAncestor(this);
        Frame owner = (win instanceof Frame f) ? f : null;
        DlgNguoiThan dlg = new DlgNguoiThan(owner, true, ntSua);
        dlg.setVisible(true);

        if (!dlg.isSaved()) {
            return;
        }

        NguoiThan ketQua = dlg.getNguoiThan();
        boolean ok;
        if (ntSua == null) {
            ketQua.setMaBenhNhan(benhNhanHienTai.getMaBenhNhan());
            ok = nguoiThanBUS.them(ketQua);
        } else {
            ok = nguoiThanBUS.capNhat(ketQua);
        }

        if (ok) {
            napDanhSachNguoiThan();
        } else {
            JOptionPane.showMessageDialog(this, "Không thể lưu hồ sơ người thân vào CSDL.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            napDanhSachNguoiThan();
        }
    }

    private void xuLyXoaNguoiThan(int row) {
        if (row < 0 || row >= dsNguoiThan.size()) {
            return;
        }

        NguoiThan nt = dsNguoiThan.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa hồ sơ người thân \"" + nt.getHoTen() + "\"?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (nguoiThanBUS.xoa(nt.getMaNguoiThan())) {
                napDanhSachNguoiThan();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa hồ sơ người thân thất bại (có thể đang được gắn với lịch hẹn).", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private String dinhDangNgayHienTai(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        String thu = switch (dow) {
            case MONDAY -> "Thứ Hai";
            case TUESDAY -> "Thứ Ba";
            case WEDNESDAY -> "Thứ Tư";
            case THURSDAY -> "Thứ Năm";
            case FRIDAY -> "Thứ Sáu";
            case SATURDAY -> "Thứ Bảy";
            case SUNDAY -> "Chủ Nhật";
        };
        return thu + ", " + date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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

    private class ActionCellEditor extends AbstractCellEditor
            implements javax.swing.table.TableCellRenderer, TableCellEditor {

        private final JPanel renderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 9));
        private final JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 9));
        private final JButton btnSuaEdit = taoNutBang("Sửa", "#334155", "#CBD5E1");
        private final JButton btnXoaEdit = taoNutBang("Xóa", "#DC2626", "#FCA5A5");
        private int currentRow = -1;

        ActionCellEditor() {
            renderPanel.setBorder(new EmptyBorder(0, 0, 0, 10));
            renderPanel.add(taoNutBang("Sửa", "#334155", "#CBD5E1"));
            renderPanel.add(taoNutBang("Xóa", "#DC2626", "#FCA5A5"));

            editPanel.setBorder(new EmptyBorder(0, 0, 0, 10));
            editPanel.add(btnSuaEdit);
            editPanel.add(btnXoaEdit);

            btnSuaEdit.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                if (r >= 0 && r < dsNguoiThan.size()) {
                    moDialogNguoiThan(dsNguoiThan.get(r));
                }
            });

            btnXoaEdit.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                xuLyXoaNguoiThan(r);
            });
        }

        private JButton taoNutBang(String text, String fgHex, String borderHex) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setPreferredSize(new Dimension(52, 28));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setFocusPainted(false);
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 6; background: #FFFFFF; foreground: " + fgHex + "; borderColor: " + borderHex);
            return btn;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            renderPanel.setBackground(isSelected ? Color.decode("#F8FAFC") : Color.WHITE);
            return renderPanel;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.currentRow = row;
            editPanel.setBackground(Color.decode("#F8FAFC"));
            return editPanel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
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
        lblTieuDeTrang = new javax.swing.JLabel();
        lblNgayHienTai = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();
        pnlCardThongTin = new javax.swing.JPanel();
        pnlTopThongTin = new javax.swing.JPanel();
        lblTieuDeTT = new javax.swing.JLabel();
        lblMaBenhNhan = new javax.swing.JLabel();
        pnlFormGrid = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtNgaySinh = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cboGioiTinh = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        txtSdt = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jPanel6 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        pnlFooterTT = new javax.swing.JPanel();
        btnCapNhat = new javax.swing.JButton();
        pnlCardNguoiThan = new javax.swing.JPanel();
        pnlTopNguoiThan = new javax.swing.JPanel();
        pnlBtnWrapNT = new javax.swing.JPanel();
        btnThemNguoiThan = new javax.swing.JButton();
        pnlTitleNT = new javax.swing.JPanel();
        lblTieuDeNT = new javax.swing.JLabel();
        lblMoTaNT = new javax.swing.JLabel();
        scrNguoiThan = new javax.swing.JScrollPane();
        tblNguoiThan = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTieuDeTrang.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDeTrang.setForeground(new java.awt.Color(30, 41, 59));
        lblTieuDeTrang.setText("Quản lý Hồ sơ Cá nhân & Người thân");
        pnlHeader.add(lblTieuDeTrang, java.awt.BorderLayout.WEST);

        lblNgayHienTai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNgayHienTai.setForeground(new java.awt.Color(100, 116, 139));
        lblNgayHienTai.setText("Thứ Năm, 03/12/2026");
        pnlHeader.add(lblNgayHienTai, java.awt.BorderLayout.EAST);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlContent.setOpaque(false);
        pnlContent.setLayout(new java.awt.BorderLayout(0, 16));

        pnlCardThongTin.setBackground(new java.awt.Color(255, 255, 255));
        pnlCardThongTin.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pnlCardThongTin.setOpaque(false);
        pnlCardThongTin.setLayout(new java.awt.BorderLayout(0, 14));

        pnlTopThongTin.setOpaque(false);
        pnlTopThongTin.setLayout(new java.awt.BorderLayout());

        lblTieuDeTT.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTieuDeTT.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeTT.setText("Thông tin cá nhân");
        pnlTopThongTin.add(lblTieuDeTT, java.awt.BorderLayout.CENTER);

        lblMaBenhNhan.setBackground(new java.awt.Color(204, 251, 241));
        lblMaBenhNhan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaBenhNhan.setForeground(new java.awt.Color(15, 118, 110));
        lblMaBenhNhan.setText("Mã BN");
        lblMaBenhNhan.setOpaque(true);
        pnlTopThongTin.add(lblMaBenhNhan, java.awt.BorderLayout.EAST);

        pnlCardThongTin.add(pnlTopThongTin, java.awt.BorderLayout.NORTH);

        pnlFormGrid.setOpaque(false);
        pnlFormGrid.setLayout(new java.awt.GridLayout(3, 2, 20, 12));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new java.awt.BorderLayout(0, 6));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Họ tên");
        jPanel1.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        txtHoTen.setBackground(null);
        txtHoTen.addActionListener(this::txtHoTenActionPerformed);
        jPanel1.add(txtHoTen, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new java.awt.BorderLayout(0, 6));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Ngày sinh");
        jPanel2.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        txtNgaySinh.setBackground(null);
        jPanel2.add(txtNgaySinh, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.BorderLayout(0, 6));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Giới tính");
        jPanel3.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        cboGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nu" }));
        jPanel3.add(cboGioiTinh, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setLayout(new java.awt.BorderLayout(0, 6));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("SĐT");
        jPanel4.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        txtSdt.setBackground(null);
        jPanel4.add(txtSdt, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(jPanel4);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new java.awt.BorderLayout(0, 6));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Email");
        jPanel5.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        txtEmail.setBackground(null);
        jPanel5.add(txtEmail, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setLayout(new java.awt.BorderLayout(0, 6));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Địa chỉ");
        jPanel6.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        txtDiaChi.setBackground(null);
        jPanel6.add(txtDiaChi, java.awt.BorderLayout.CENTER);

        pnlFormGrid.add(jPanel6);

        pnlCardThongTin.add(pnlFormGrid, java.awt.BorderLayout.CENTER);

        pnlFooterTT.setOpaque(false);
        pnlFooterTT.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));

        btnCapNhat.setText("Cập nhật");
        btnCapNhat.setPreferredSize(new java.awt.Dimension(110, 38));
        pnlFooterTT.add(btnCapNhat);

        pnlCardThongTin.add(pnlFooterTT, java.awt.BorderLayout.SOUTH);

        pnlContent.add(pnlCardThongTin, java.awt.BorderLayout.NORTH);

        pnlCardNguoiThan.setBackground(new java.awt.Color(255, 255, 255));
        pnlCardNguoiThan.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pnlCardNguoiThan.setLayout(new java.awt.BorderLayout(0, 14));

        pnlTopNguoiThan.setBackground(new java.awt.Color(255, 255, 255));
        pnlTopNguoiThan.setLayout(new java.awt.BorderLayout());

        pnlBtnWrapNT.setBackground(new java.awt.Color(255, 255, 255));
        pnlBtnWrapNT.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));

        btnThemNguoiThan.setText("+ Thêm người thân");
        btnThemNguoiThan.setPreferredSize(new java.awt.Dimension(155, 36));
        pnlBtnWrapNT.add(btnThemNguoiThan);

        pnlTopNguoiThan.add(pnlBtnWrapNT, java.awt.BorderLayout.EAST);

        pnlTitleNT.setBackground(new java.awt.Color(255, 255, 255));
        pnlTitleNT.setLayout(new javax.swing.BoxLayout(pnlTitleNT, javax.swing.BoxLayout.PAGE_AXIS));

        lblTieuDeNT.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTieuDeNT.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeNT.setText("Danh sách hồ sơ người thân");
        pnlTitleNT.add(lblTieuDeNT);

        lblMoTaNT.setForeground(new java.awt.Color(100, 116, 139));
        lblMoTaNT.setText("Quản lý hồ sơ bệnh án cho người thân để đặt lịch khám nhanh chóng.");
        pnlTitleNT.add(lblMoTaNT);

        pnlTopNguoiThan.add(pnlTitleNT, java.awt.BorderLayout.WEST);

        pnlCardNguoiThan.add(pnlTopNguoiThan, java.awt.BorderLayout.NORTH);

        tblNguoiThan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Họ tên", "Quan hệ", "Ngày sinh", "SĐT", "Tiền sử dị ứng", "Thao tác"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrNguoiThan.setViewportView(tblNguoiThan);
        if (tblNguoiThan.getColumnModel().getColumnCount() > 0) {
            tblNguoiThan.getColumnModel().getColumn(0).setResizable(false);
            tblNguoiThan.getColumnModel().getColumn(1).setResizable(false);
            tblNguoiThan.getColumnModel().getColumn(2).setResizable(false);
            tblNguoiThan.getColumnModel().getColumn(3).setResizable(false);
            tblNguoiThan.getColumnModel().getColumn(4).setResizable(false);
        }

        pnlCardNguoiThan.add(scrNguoiThan, java.awt.BorderLayout.CENTER);

        pnlContent.add(pnlCardNguoiThan, java.awt.BorderLayout.CENTER);

        add(pnlContent, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void txtHoTenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHoTenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHoTenActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCapNhat;
    private javax.swing.JButton btnThemNguoiThan;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JLabel lblMaBenhNhan;
    private javax.swing.JLabel lblMoTaNT;
    private javax.swing.JLabel lblNgayHienTai;
    private javax.swing.JLabel lblTieuDeNT;
    private javax.swing.JLabel lblTieuDeTT;
    private javax.swing.JLabel lblTieuDeTrang;
    private javax.swing.JPanel pnlBtnWrapNT;
    private javax.swing.JPanel pnlCardNguoiThan;
    private javax.swing.JPanel pnlCardThongTin;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlFooterTT;
    private javax.swing.JPanel pnlFormGrid;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTitleNT;
    private javax.swing.JPanel pnlTopNguoiThan;
    private javax.swing.JPanel pnlTopThongTin;
    private javax.swing.JScrollPane scrNguoiThan;
    private javax.swing.JTable tblNguoiThan;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JTextField txtSdt;
    // End of variables declaration//GEN-END:variables
}
