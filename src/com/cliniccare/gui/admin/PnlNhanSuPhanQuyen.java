/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.cliniccare.gui.admin;

import com.cliniccare.gui.dialog.DlgNhanSu;
import com.cliniccare.bus.NhanSuBUS;
import com.cliniccare.entity.NhanVien;
import com.cliniccare.utils.ThemeUtils;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
/**
 *
 * @author Manh Ngo
 */
public class PnlNhanSuPhanQuyen extends javax.swing.JPanel {

    /**
     * Creates new form PnlNhanSuPhanQuyen
     */
    private final NhanSuBUS nhanSuBUS = new NhanSuBUS();
    private final List<NhanVien> dsGoc = new ArrayList<>();
    private final List<NhanVien> dsHienThi = new ArrayList<>();
    private DefaultTableModel modelNhanSu;
    public PnlNhanSuPhanQuyen() {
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
        pnlCard.setOpaque(false);
        pnlCard.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #FFFFFF");
        pnlCard.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 12, new Insets(18, 20, 18, 20)));

        lblTieuDeCard.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTieuDeCard.setForeground(Color.decode("#0F172A"));
        lblTieuDeCard.setBorder(new EmptyBorder(0, 0, 4, 0));
        lblTongSo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTongSo.setForeground(Color.decode("#64748B"));

        // Nút + Thêm nhân sự
        btnThemNhanSu.setText("+ Thêm nhân sự");
        btnThemNhanSu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnThemNhanSu.setFocusable(false);
        btnThemNhanSu.setFocusPainted(false);
        btnThemNhanSu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemNhanSu.setPreferredSize(new Dimension(156, 36));
        btnThemNhanSu.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; borderWidth: 0; focusWidth: 0; "
                + "background: #0F766E; foreground: #FFFFFF; "
                + "hoverBackground: #115E59; pressedBackground: #134E4A; "
                + "focusedBackground: #0F766E");

        // Ô tìm kiếm + Icon kính lúp (đặt icon sau styleSearchField để không bị ghi đè)
        ThemeUtils.styleSearchField(txtTimKiem, "Tìm theo mã nhân viên, họ tên hoặc email...");
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtTimKiem.setPreferredSize(new Dimension(320, 38));
        txtTimKiem.putClientProperty("JTextField.showClearButton", true);
        txtTimKiem.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, taoIconTimKiem());

        // ComboBox lọc vai trò
        cboVaiTro.setModel(new DefaultComboBoxModel<>(new String[]{"Tất cả vai trò", "Bác sĩ", "Lễ tân"}));
        cboVaiTro.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboVaiTro.setPreferredSize(new Dimension(200, 38));
        cboVaiTro.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        cauHinhBangNhanSu();

        // Tìm kiếm & lọc realtime
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { locDuLieu(); }
            @Override public void removeUpdate(DocumentEvent e) { locDuLieu(); }
            @Override public void changedUpdate(DocumentEvent e) { locDuLieu(); }
        });

        cboVaiTro.addActionListener(e -> locDuLieu());

        btnThemNhanSu.addActionListener(e -> {
            btnThemNhanSu.getModel().setPressed(false);
            btnThemNhanSu.getModel().setArmed(false);
            SwingUtilities.invokeLater(() -> moDialogNhanSu(null));
        });
    }

    private void cauHinhBangNhanSu() {
        String[] cols = {"Mã NV", "Họ tên", "Email", "Vai trò", "Chuyên khoa", "Trạng thái", "Thao tác"};
        modelNhanSu = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Chỉ cột Thao tác cho phép bấm nút
            }
        };
        tblNhanSu.setModel(modelNhanSu);
        tblNhanSu.setRowHeight(48);
        tblNhanSu.setShowHorizontalLines(true);
        tblNhanSu.setShowVerticalLines(false);
        tblNhanSu.setGridColor(Color.decode("#F1F5F9"));
        tblNhanSu.setSelectionBackground(Color.decode("#F8FAFC"));
        tblNhanSu.setSelectionForeground(Color.decode("#0F172A"));
        tblNhanSu.setIntercellSpacing(new Dimension(0, 1));
        tblNhanSu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblNhanSu.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = tblNhanSu.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setBackground(Color.decode("#F8FAFC"));
        header.setForeground(Color.decode("#475569"));
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#E2E8F0")));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(Color.decode("#F8FAFC"));
                setForeground(Color.decode("#475569"));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(column == 6 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        };

        TableColumnModel cm = tblNhanSu.getColumnModel();
        for (int i = 0; i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Độ rộng tối ưu vừa màn 1366px lẫn 1440px (tổng ~1027px)
        int[] widths = {82, 165, 195, 88, 125, 106, 266};
        for (int i = 0; i < widths.length; i++) {
            cm.getColumn(i).setPreferredWidth(widths[i]);
        }
        cm.getColumn(0).setMinWidth(76);
        cm.getColumn(6).setMinWidth(264);
        cm.getColumn(6).setMaxWidth(285);

        DefaultTableCellRenderer textCell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(isSelected ? Color.decode("#F8FAFC") : Color.WHITE);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                String text = value == null ? "" : value.toString();

                if (column == 0) {
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                    setForeground(Color.decode("#0F172A"));
                } else if (column == 2) {
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    setForeground(Color.decode("#64748B"));
                } else if (column == 4 && "—".equals(text)) {
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    setForeground(Color.decode("#94A3B8"));
                } else {
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    setForeground(Color.decode("#1E293B"));
                }
                return this;
            }
        };
        cm.getColumn(0).setCellRenderer(textCell);
        cm.getColumn(1).setCellRenderer(textCell);
        cm.getColumn(2).setCellRenderer(textCell);
        cm.getColumn(4).setCellRenderer(textCell);

        cm.getColumn(3).setCellRenderer(new BadgeCellRenderer(false));
        cm.getColumn(5).setCellRenderer(new BadgeCellRenderer(true));

        ActionCellEditor actionHandler = new ActionCellEditor();
        cm.getColumn(6).setCellRenderer(actionHandler);
        cm.getColumn(6).setCellEditor(actionHandler);

        scrNhanSu.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 8, new Insets(1, 1, 1, 1)));
        scrNhanSu.getViewport().setBackground(Color.WHITE);
    }

    public void napDuLieuTuDB() {
        dsGoc.clear();
        dsGoc.addAll(nhanSuBUS.layDanhSach());
        locDuLieu();
    }

    private void locDuLieu() {
        if (tblNhanSu.isEditing() && tblNhanSu.getCellEditor() != null) {
            tblNhanSu.getCellEditor().cancelCellEditing();
        }

        String tuKhoa = txtTimKiem.getText().trim().toLowerCase(Locale.ROOT);
        String vaiTroChon = String.valueOf(cboVaiTro.getSelectedItem());

        dsHienThi.clear();
        for (NhanVien nv : dsGoc) {
            String vaiTroText = nv.getVaiTroHienThi();
            boolean khopVaiTro = "Tất cả vai trò".equals(vaiTroChon)
                    || vaiTroText.equalsIgnoreCase(vaiTroChon);

            String maNV = nv.getMaNhanVien() == null ? "" : nv.getMaNhanVien().toLowerCase(Locale.ROOT);
            String hoTen = nv.getHoTen() == null ? "" : nv.getHoTen().toLowerCase(Locale.ROOT);
            String email = nv.getEmail() == null ? "" : nv.getEmail().toLowerCase(Locale.ROOT);
            boolean khopTuKhoa = tuKhoa.isEmpty()
                    || maNV.contains(tuKhoa)
                    || hoTen.contains(tuKhoa)
                    || email.contains(tuKhoa);

            if (khopVaiTro && khopTuKhoa) {
                dsHienThi.add(nv);
            }
        }
        capNhatBang();
    }

    private void capNhatBang() {
        modelNhanSu.setRowCount(0);
        for (NhanVien nv : dsHienThi) {
            String ck = (nv.isBacSi() && nv.getTenChuyenKhoa() != null && !nv.getTenChuyenKhoa().isBlank())
                    ? nv.getTenChuyenKhoa() : "—";
            modelNhanSu.addRow(new Object[]{
                nv.getMaNhanVien(),
                nv.getHoTen(),
                nv.getEmail(),
                nv.getVaiTroHienThi(),
                ck,
                nv.getTrangThaiHienThi(),
                ""
            });
        }
        if (dsHienThi.size() == dsGoc.size()) {
            lblTongSo.setText("Tổng cộng " + dsGoc.size() + " nhân sự đang quản lý trên hệ thống");
        } else {
            lblTongSo.setText("Hiển thị " + dsHienThi.size() + " / " + dsGoc.size() + " nhân sự phù hợp");
        }
    }

    private void moDialogNhanSu(NhanVien nsSua) {
        java.awt.Window owner = SwingUtilities.getWindowAncestor(this);
        DlgNhanSu dlg = new DlgNhanSu(owner, nsSua);
        dlg.setVisible(true);
        if (dlg.isDaLuu()) {
            napDuLieuTuDB();
        }
    }

    private void xuLyDoiTrangThaiKhoa(int row) {
        if (row < 0 || row >= dsHienThi.size()) {
            return;
        }
        NhanVien nv = dsHienThi.get(row);
        boolean dangKhoa = nv.isDangKhoa();
        String hanhDong = dangKhoa ? "mở khóa" : "khóa";
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn " + hanhDong + " tài khoản \"" + nv.getHoTen() + "\" (" + nv.getEmail() + ")?",
                dangKhoa ? "Xác nhận mở khóa" : "Xác nhận khóa tài khoản",
                JOptionPane.YES_NO_OPTION,
                dangKhoa ? JOptionPane.QUESTION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (nhanSuBUS.doiTrangThaiKhoa(nv.getMaTaiKhoan(), !dangKhoa)) {
                napDuLieuTuDB();
                JOptionPane.showMessageDialog(this,
                        "Đã " + hanhDong + " tài khoản " + nv.getEmail() + " thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Không thể cập nhật trạng thái tài khoản.",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi SQL khi " + hanhDong + " tài khoản:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Icon taoIconTimKiem() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.decode("#94A3B8"));
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(x + 2, y + 2, 9, 9);
                g2.drawLine(x + 10, y + 10, x + 13, y + 13);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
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

    private static class BadgeCellRenderer extends JPanel implements TableCellRenderer {
        private final boolean isStatus;
        private final Font pillFont = new Font("Segoe UI", Font.BOLD, 11);
        private String text = "";
        private Color pillBg = Color.decode("#F1F5F9");
        private Color pillBorder = Color.decode("#E2E8F0");
        private Color pillFg = Color.decode("#334155");

        BadgeCellRenderer(boolean isStatus) {
            this.isStatus = isStatus;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? Color.decode("#F8FAFC") : Color.WHITE);
            text = value == null ? "" : value.toString();

            if (isStatus) {
                if ("Bị khóa".equalsIgnoreCase(text)) {
                    pillBg = Color.decode("#FEE2E2");
                    pillBorder = Color.decode("#FCA5A5");
                    pillFg = Color.decode("#DC2626");
                } else {
                    pillBg = Color.decode("#CCFBF1");
                    pillBorder = Color.decode("#99F6E4");
                    pillFg = Color.decode("#0F766E");
                }
            } else {
                pillBg = Color.decode("#F1F5F9");
                pillBorder = Color.decode("#E2E8F0");
                pillFg = Color.decode("#334155");
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (text.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(pillFont);
            FontMetrics fm = g2.getFontMetrics();
            int pillH = 24;
            int pillW = fm.stringWidth(text) + 20;
            int x = 12;
            int y = (getHeight() - pillH) / 2;

            g2.setColor(pillBg);
            g2.fillRoundRect(x, y, pillW, pillH, 10, 10);
            g2.setColor(pillBorder);
            g2.drawRoundRect(x, y, pillW - 1, pillH - 1, 10, 10);

            g2.setColor(pillFg);
            int textX = x + (pillW - fm.stringWidth(text)) / 2;
            int textY = y + (pillH - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, textX, textY);
            g2.dispose();
        }
    }

    private class ActionCellEditor extends AbstractCellEditor
            implements TableCellRenderer, TableCellEditor {

        private final JPanel renderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 10));
        private final JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 10));
        private final JButton btnSuaRender = taoNutSua();
        private final JButton btnKhoaRender = taoNutKhoa(false);
        private final JButton btnSuaEdit = taoNutSua();
        private final JButton btnKhoaEdit = taoNutKhoa(false);
        private boolean renderLocked = false;
        private boolean editLocked = false;
        private int currentRow = -1;

        ActionCellEditor() {
            renderPanel.setBorder(new EmptyBorder(0, 0, 0, 8));
            renderPanel.add(btnSuaRender);
            renderPanel.add(btnKhoaRender);

            editPanel.setBorder(new EmptyBorder(0, 0, 0, 8));
            editPanel.add(btnSuaEdit);
            editPanel.add(btnKhoaEdit);

            btnSuaEdit.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                if (r >= 0 && r < dsHienThi.size()) {
                    SwingUtilities.invokeLater(() -> moDialogNhanSu(dsHienThi.get(r)));
                }
            });

            btnKhoaEdit.addActionListener(e -> {
                int r = currentRow;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> xuLyDoiTrangThaiKhoa(r));
            });
        }

        private JButton taoNutSua() {
            JButton btn = new JButton("Sửa / Gán chuyên khoa");
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setPreferredSize(new Dimension(168, 28));
            btn.setMargin(new Insets(0, 8, 0, 8));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setFocusPainted(false);
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 6; background: #FFFFFF; foreground: #334155; borderColor: #CBD5E1");
            return btn;
        }

        private JButton taoNutKhoa(boolean biKhoa) {
            JButton btn = new JButton();
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setPreferredSize(new Dimension(74, 28));
            btn.setMargin(new Insets(0, 6, 0, 6));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setFocusPainted(false);
            apDungStyleNutKhoa(btn, biKhoa);
            return btn;
        }

        private void apDungStyleNutKhoa(JButton btn, boolean biKhoa) {
            if (biKhoa) {
                btn.setText("Mở khóa");
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 6; background: #FFFFFF; foreground: #0F766E; borderColor: #5EEAD4");
            } else {
                btn.setText("Khóa");
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 6; background: #FFFFFF; foreground: #DC2626; borderColor: #FCA5A5");
            }
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            renderPanel.setBackground(isSelected ? Color.decode("#F8FAFC") : Color.WHITE);
            boolean biKhoa = row >= 0 && row < dsHienThi.size() && dsHienThi.get(row).isDangKhoa();
            if (biKhoa != renderLocked) {
                apDungStyleNutKhoa(btnKhoaRender, biKhoa);
                renderLocked = biKhoa;
            }
            return renderPanel;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.currentRow = row;
            editPanel.setBackground(Color.decode("#F8FAFC"));
            boolean biKhoa = row >= 0 && row < dsHienThi.size() && dsHienThi.get(row).isDangKhoa();
            if (biKhoa != editLocked) {
                apDungStyleNutKhoa(btnKhoaEdit, biKhoa);
                editLocked = biKhoa;
            }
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
        lblNgayHienTai = new javax.swing.JLabel();
        lblTieuDeTrang = new javax.swing.JLabel();
        pnlCard = new javax.swing.JPanel();
        pnlTopCard = new javax.swing.JPanel();
        pnlCardTop = new javax.swing.JPanel();
        pnlBtnWrap = new javax.swing.JPanel();
        btnThemNhanSu = new javax.swing.JButton();
        pnlTitleWrap = new javax.swing.JPanel();
        lblTieuDeCard = new javax.swing.JLabel();
        lblTongSo = new javax.swing.JLabel();
        pnlToolbar = new javax.swing.JPanel();
        txtTimKiem = new javax.swing.JTextField();
        cboVaiTro = new javax.swing.JComboBox<>();
        scrNhanSu = new javax.swing.JScrollPane();
        tblNhanSu = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setLayout(new java.awt.BorderLayout(0, 16));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblNgayHienTai.setForeground(new java.awt.Color(100, 116, 139));
        lblNgayHienTai.setText("Thứ Ba, 22/12/2026");
        pnlHeader.add(lblNgayHienTai, java.awt.BorderLayout.EAST);

        lblTieuDeTrang.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieuDeTrang.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeTrang.setText("Nhân sự & Phân quyền");
        pnlHeader.add(lblTieuDeTrang, java.awt.BorderLayout.WEST);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 18, 20));
        pnlCard.setLayout(new java.awt.BorderLayout(0, 14));

        pnlTopCard.setOpaque(false);
        pnlTopCard.setLayout(new java.awt.BorderLayout(0, 14));

        pnlCardTop.setOpaque(false);
        pnlCardTop.setLayout(new java.awt.BorderLayout(16, 0));

        pnlBtnWrap.setOpaque(false);
        pnlBtnWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));

        btnThemNhanSu.setText("+ Thêm nhân sự");
        btnThemNhanSu.setPreferredSize(new java.awt.Dimension(156, 36));
        pnlBtnWrap.add(btnThemNhanSu);

        pnlCardTop.add(pnlBtnWrap, java.awt.BorderLayout.EAST);

        pnlTitleWrap.setOpaque(false);
        pnlTitleWrap.setLayout(new javax.swing.BoxLayout(pnlTitleWrap, javax.swing.BoxLayout.PAGE_AXIS));

        lblTieuDeCard.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTieuDeCard.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeCard.setText("Quản lý Tài khoản Bác sĩ & Lễ tân");
        pnlTitleWrap.add(lblTieuDeCard);

        lblTongSo.setForeground(new java.awt.Color(100, 116, 139));
        lblTongSo.setText("Tổng cộng 0 nhân sự đang quản lý trên hệ thống");
        pnlTitleWrap.add(lblTongSo);

        pnlCardTop.add(pnlTitleWrap, java.awt.BorderLayout.WEST);

        pnlTopCard.add(pnlCardTop, java.awt.BorderLayout.NORTH);

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.BorderLayout(12, 0));

        txtTimKiem.setPreferredSize(new java.awt.Dimension(320, 38));
        pnlToolbar.add(txtTimKiem, java.awt.BorderLayout.CENTER);

        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả vai trò", "Bác sĩ", "Lễ tân" }));
        cboVaiTro.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlToolbar.add(cboVaiTro, java.awt.BorderLayout.EAST);

        pnlTopCard.add(pnlToolbar, java.awt.BorderLayout.SOUTH);

        pnlCard.add(pnlTopCard, java.awt.BorderLayout.NORTH);

        tblNhanSu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã NV", "Họ tên", "Email", "Vai trò", "Chuyên khoa", "Trạng thái", "Thao tác"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrNhanSu.setViewportView(tblNhanSu);

        pnlCard.add(scrNhanSu, java.awt.BorderLayout.CENTER);

        add(pnlCard, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnThemNhanSu;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JLabel lblNgayHienTai;
    private javax.swing.JLabel lblTieuDeCard;
    private javax.swing.JLabel lblTieuDeTrang;
    private javax.swing.JLabel lblTongSo;
    private javax.swing.JPanel pnlBtnWrap;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlCardTop;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTitleWrap;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JPanel pnlTopCard;
    private javax.swing.JScrollPane scrNhanSu;
    private javax.swing.JTable tblNhanSu;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
