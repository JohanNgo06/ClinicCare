/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.cliniccare.gui.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import com.cliniccare.bus.CauHinhSlotBUS;
import com.cliniccare.entity.CauHinhSlot;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
/**
 *
 * @author Manh Ngo
 */
public class PnlCauHinhSlot extends javax.swing.JPanel {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter TIME_PARSE = DateTimeFormatter.ofPattern("H:mm");

    private static final int CARD_HEIGHT = 650;
    private final CauHinhSlotBUS cauHinhBUS = new CauHinhSlotBUS();
    private int maCauHinhHienTai = 1;
    private boolean dangNapDuLieu = false;
    /**
     * Creates new form PnlCauHinhSlot
     */
    public PnlCauHinhSlot() {
        initComponents();
        initCustomUI();
        napDuLieuTuDB();
    }
    
    private void initCustomUI() {
        dangNapDuLieu = true;
        setBackground(Color.decode("#F8FAFC"));
        setBorder(new EmptyBorder(24, 32, 24, 32));
        if (getLayout() instanceof BorderLayout rootBl) {
            rootBl.setVgap(20);
        }

        // Header trang (tăng nhẹ cho cân với thẻ lớn)
        lblTieuDeTrang.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTieuDeTrang.setForeground(Color.decode("#0F172A"));
        lblNgayHienTai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblNgayHienTai.setForeground(Color.decode("#64748B"));
        lblNgayHienTai.setText(dinhDangNgayHienTai(LocalDate.now()));

        // Card trung tâm: tự giãn rộng tới tối đa 1180px (~74% màn full HD)
        pnlCard.setOpaque(false);
        pnlCard.putClientProperty(FlatClientProperties.STYLE, "arc: 14; background: #FFFFFF");
        pnlCard.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 14, new Insets(28, 36, 24, 36)));
        pnlCard.setPreferredSize(new Dimension(1120, CARD_HEIGHT));

        pnlCenterWrap.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                capNhatKichThuocCard();
            }
        });
        
        // Card Header + đường kẻ dưới
        pnlCardHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#E2E8F0")),
                new EmptyBorder(0, 0, 18, 0)
        ));
        lblTieuDeCard.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTieuDeCard.setForeground(Color.decode("#0F172A"));
        lblTieuDeCard.setBorder(new EmptyBorder(0, 0, 5, 0));
        lblMoTaCard.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMoTaCard.setForeground(Color.decode("#64748B"));

        // Pill "Đang áp dụng"
        lblTrangThai.setText("Đang áp dụng");
        lblTrangThai.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTrangThai.setForeground(Color.decode("#0F766E"));
        lblTrangThai.setOpaque(true);
        lblTrangThai.setBackground(Color.decode("#CCFBF1"));
        lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#99F6E4"), 1),
                new EmptyBorder(5, 14, 5, 14)
        ));

        // Thân form: nới khoảng cách ngang/dọc & khóa chiều cao khớp khít thẻ
        pnlFormBody.setBorder(new EmptyBorder(24, 0, 22, 0));
        for (JPanel row : new JPanel[]{pnlRow1, pnlRow2, pnlRow3}) {
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(0, 0, 18, 0));
            if (row.getLayout() instanceof GridLayout gl) {
                gl.setHgap(28);
            }
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 114));
            row.setPreferredSize(new Dimension(1048, 114));
        }
        for (JPanel box : new JPanel[]{
            pnlThoiLuong, pnlSoBN, pnlCaSang, pnlCaChieu, pnlHuyLich, pnlTienCoc
        }) {
            if (box.getLayout() instanceof BorderLayout bl) {
                bl.setVgap(6);
            }
        }

        // Nhãn trường
        for (JLabel lbl : new JLabel[]{
            lblThoiLuong, lblSoBN, lblCaSang, lblCaChieu, lblHuyLich, lblTienCoc
        }) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setForeground(Color.decode("#334155"));
        }

        // Nhãn gợi ý dưới từng ô
        for (JLabel lbl : new JLabel[]{
            lblHintThoiLuong, lblHintSoBN, lblHintCaSang, lblHintCaChieu, lblHintHuy, lblHintTienCoc
        }) {
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setForeground(Color.decode("#64748B"));
        }

        // ComboBox Thời lượng & Thời gian hủy (cao 46px)
        cboThoiLuong.setModel(new DefaultComboBoxModel<>(new String[]{
            "15 phút", "20 phút", "30 phút", "45 phút", "60 phút"
        }));
        cboThoiLuong.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboThoiLuong.setPreferredSize(new Dimension(240, 46));
        cboThoiLuong.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        cboThoiGianHuy.setModel(new DefaultComboBoxModel<>(new String[]{
            "1 tiếng trước giờ khám",
            "2 tiếng trước giờ khám",
            "3 tiếng trước giờ khám",
            "4 tiếng trước giờ khám",
            "6 tiếng trước giờ khám",
            "12 tiếng trước giờ khám",
            "24 tiếng trước giờ khám"
        }));
        cboThoiGianHuy.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboThoiGianHuy.setPreferredSize(new Dimension(240, 46));
        cboThoiGianHuy.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        // TextField chung & ô giờ HH:mm (cao 46px)
        styleTextField(txtSoBN, "1–5");
        styleTextField(txtTyLeTienCoc, "0–100");
        styleTimeField(txtGioBatDauSang, "07:30");
        styleTimeField(txtGioKetThucSang, "11:30");
        styleTimeField(txtGioBatDauChieu, "13:30");
        styleTimeField(txtGioKetThucChieu, "17:00");

        for (JLabel dash : new JLabel[]{lblDashSang, lblDashChieu}) {
            dash.setText("–");
            dash.setHorizontalAlignment(SwingConstants.CENTER);
            dash.setFont(new Font("Segoe UI", Font.BOLD, 16));
            dash.setForeground(Color.decode("#64748B"));
            dash.setPreferredSize(new Dimension(32, 46));
            dash.setMinimumSize(new Dimension(32, 46));
            dash.setMaximumSize(new Dimension(32, 46));
        }

        // Hộp tóm tắt tổng số slot
        pnlSummary.setOpaque(false);
        pnlSummary.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlSummary.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #F8FAFC");
        pnlSummary.setBorder(new RoundedCardBorder(Color.decode("#E2E8F0"), 10, new Insets(16, 22, 16, 22)));
        pnlSummary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        pnlSummary.setPreferredSize(new Dimension(1048, 80));

        lblSummaryTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSummaryTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSummaryTitle.setForeground(Color.decode("#64748B"));
        lblSummaryTitle.setBorder(new EmptyBorder(0, 0, 5, 0));

        lblSummaryValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSummaryValue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSummaryValue.setForeground(Color.decode("#0F766E"));

        // Footer
        pnlFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.decode("#E2E8F0")),
                new EmptyBorder(18, 0, 0, 0)
        ));

        btnKhoiPhuc.setText("Hoàn tác");
        btnKhoiPhuc.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnKhoiPhuc.setPreferredSize(new Dimension(120, 44));
        btnKhoiPhuc.setFocusPainted(false);
        btnKhoiPhuc.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKhoiPhuc.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #FFFFFF; foreground: #334155; "
                + "borderColor: #CBD5E1; hoverBackground: #F8FAFC; focusedBackground: #FFFFFF");
        btnKhoiPhuc.addActionListener(e -> napDuLieuTuDB());

        btnLuu.setText("Lưu quy tắc cấu hình");
        btnLuu.setIcon(taoIconSave());
        btnLuu.setIconTextGap(8);
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLuu.setPreferredSize(new Dimension(226, 44));
        btnLuu.setFocusPainted(false);
        btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuu.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; borderWidth: 0; focusWidth: 0; "
                + "background: #0F766E; foreground: #FFFFFF; "
                + "hoverBackground: #115E59; pressedBackground: #134E4A; "
                + "focusedBackground: #0F766E");
        btnLuu.addActionListener(e -> xuLyLuu());

        // Tự tính lại số slot realtime khi đổi giờ hoặc thời lượng
        DocumentListener previewListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!dangNapDuLieu) capNhatPreviewSlot(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!dangNapDuLieu) capNhatPreviewSlot(); }
            @Override public void changedUpdate(DocumentEvent e) { if (!dangNapDuLieu) capNhatPreviewSlot(); }
        };
        txtGioBatDauSang.getDocument().addDocumentListener(previewListener);
        txtGioKetThucSang.getDocument().addDocumentListener(previewListener);
        txtGioBatDauChieu.getDocument().addDocumentListener(previewListener);
        txtGioKetThucChieu.getDocument().addDocumentListener(previewListener);
        cboThoiLuong.addActionListener(e -> {
            if (!dangNapDuLieu) capNhatPreviewSlot();
        });

        dangNapDuLieu = false;
    }
    
    private void capNhatKichThuocCard() {
        int availW = pnlCenterWrap.getWidth();
        int availH = pnlCenterWrap.getHeight();
        if (availW <= 0) {
            return;
        }
        int newW = Math.max(760, Math.min(1180, (int) (availW * 0.82)));
        int newVgap = Math.max(12, Math.min(44, (availH - CARD_HEIGHT) / 4));

        boolean doi = false;
        Dimension cur = pnlCard.getPreferredSize();
        if (cur.width != newW || cur.height != CARD_HEIGHT) {
            pnlCard.setPreferredSize(new Dimension(newW, CARD_HEIGHT));
            doi = true;
        }
        if (pnlCenterWrap.getLayout() instanceof FlowLayout fl && fl.getVgap() != newVgap) {
            fl.setVgap(newVgap);
            doi = true;
        }
        if (doi) {
            pnlCenterWrap.revalidate();
        }
    }
    
    private void styleTextField(JTextField tf, String placeholder) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(240, 46));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    }

    private void styleTimeField(JTextField tf, String placeholder) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setHorizontalAlignment(SwingConstants.CENTER);
        tf.setPreferredSize(new Dimension(180, 46));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
    }

    public void napDuLieuTuDB() {
        dangNapDuLieu = true;
        try {
            CauHinhSlot ch = cauHinhBUS.layCauHinh();
            if (ch == null) {
                maCauHinhHienTai = 0;
                chonThoiLuong(30);
                txtSoBN.setText("2");
                txtGioBatDauSang.setText("07:30");
                txtGioKetThucSang.setText("11:30");
                txtGioBatDauChieu.setText("13:30");
                txtGioKetThucChieu.setText("17:00");
                chonThoiGianHuy(2);
                txtTyLeTienCoc.setText("30");
            } else {
                maCauHinhHienTai = ch.getMaCauHinh();
                chonThoiLuong(ch.getThoiLuongSlotPhut());
                txtSoBN.setText(String.valueOf(ch.getSoBenhNhanToiDaMoiSlot()));
                txtGioBatDauSang.setText(ch.getGioBatDauSang() != null ? ch.getGioBatDauSang().format(TIME_FMT) : "");
                txtGioKetThucSang.setText(ch.getGioKetThucSang() != null ? ch.getGioKetThucSang().format(TIME_FMT) : "");
                txtGioBatDauChieu.setText(ch.getGioBatDauChieu() != null ? ch.getGioBatDauChieu().format(TIME_FMT) : "");
                txtGioKetThucChieu.setText(ch.getGioKetThucChieu() != null ? ch.getGioKetThucChieu().format(TIME_FMT) : "");
                chonThoiGianHuy(ch.getThoiGianHuyTruocGio());
                txtTyLeTienCoc.setText(String.valueOf(ch.getTyLeTienCoc()));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Không thể tải cấu hình slot từ cơ sở dữ liệu:\n" + ex.getMessage(),
                    "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
        } finally {
            dangNapDuLieu = false;
        }
        capNhatPreviewSlot();
    }

    private void capNhatPreviewSlot() {
        int thoiLuong = laySoTuCombo(String.valueOf(cboThoiLuong.getSelectedItem()), 30);
        LocalTime bdSang = parseGioAnToan(txtGioBatDauSang.getText());
        LocalTime ktSang = parseGioAnToan(txtGioKetThucSang.getText());
        LocalTime bdChieu = parseGioAnToan(txtGioBatDauChieu.getText());
        LocalTime ktChieu = parseGioAnToan(txtGioKetThucChieu.getText());

        int slotSang = 0;
        if (bdSang != null && ktSang != null && ktSang.isAfter(bdSang)) {
            slotSang = CauHinhSlot.tinhSoSlot(bdSang, ktSang, thoiLuong);
            lblHintCaSang.setForeground(Color.decode("#64748B"));
            lblHintCaSang.setText("Khung " + bdSang.format(TIME_FMT) + " – " + ktSang.format(TIME_FMT)
                    + " (" + slotSang + " slot / " + thoiLuong + " phút).");
        } else {
            lblHintCaSang.setForeground(Color.decode("#DC2626"));
            lblHintCaSang.setText("Nhập giờ ca sáng đúng định dạng HH:mm (vd: 07:30).");
        }

        int slotChieu = 0;
        if (bdChieu != null && ktChieu != null && ktChieu.isAfter(bdChieu)) {
            slotChieu = CauHinhSlot.tinhSoSlot(bdChieu, ktChieu, thoiLuong);
            lblHintCaChieu.setForeground(Color.decode("#64748B"));
            lblHintCaChieu.setText("Khung " + bdChieu.format(TIME_FMT) + " – " + ktChieu.format(TIME_FMT)
                    + " (" + slotChieu + " slot / " + thoiLuong + " phút).");
        } else {
            lblHintCaChieu.setForeground(Color.decode("#DC2626"));
            lblHintCaChieu.setText("Nhập giờ ca chiều đúng định dạng HH:mm (vd: 13:30).");
        }

        int tong = slotSang + slotChieu;
        if (tong > 0) {
            lblSummaryValue.setForeground(Color.decode("#0F766E"));
            lblSummaryValue.setText(tong + " slot / bác sĩ (Ca sáng: " + slotSang + " • Ca chiều: " + slotChieu + ")");
        } else {
            lblSummaryValue.setForeground(Color.decode("#94A3B8"));
            lblSummaryValue.setText("—");
        }
    }

    private void xuLyLuu() {
        int thoiLuong = laySoTuCombo(String.valueOf(cboThoiLuong.getSelectedItem()), 0);
        int thoiGianHuy = laySoTuCombo(String.valueOf(cboThoiGianHuy.getSelectedItem()), -1);

        int soBN;
        try {
            soBN = Integer.parseInt(txtSoBN.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số bệnh nhân tối đa phải là số nguyên (1–5).",
                    "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            txtSoBN.requestFocus();
            return;
        }

        int tyLeCoc;
        try {
            tyLeCoc = Integer.parseInt(txtTyLeTienCoc.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tỷ lệ tiền cọc phải là số nguyên (0–100).",
                    "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            txtTyLeTienCoc.requestFocus();
            return;
        }

        CauHinhSlot ch = new CauHinhSlot(
                maCauHinhHienTai,
                thoiLuong,
                soBN,
                parseGioAnToan(txtGioBatDauSang.getText()),
                parseGioAnToan(txtGioKetThucSang.getText()),
                parseGioAnToan(txtGioBatDauChieu.getText()),
                parseGioAnToan(txtGioKetThucChieu.getText()),
                thoiGianHuy,
                tyLeCoc
        );

        String loi = cauHinhBUS.kiemTraHopLe(ch);
        if (loi != null) {
            JOptionPane.showMessageDialog(this, loi, "Dữ liệu chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (cauHinhBUS.luuCauHinh(ch)) {
                napDuLieuTuDB();
                JOptionPane.showMessageDialog(this,
                        "Đã lưu quy tắc cấu hình slot thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Không thể cập nhật cấu hình slot.",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi SQL khi lưu cấu hình:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chonThoiLuong(int phut) {
        String target = phut + " phút";
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cboThoiLuong.getModel();
        if (model.getIndexOf(target) == -1) {
            model.addElement(target);
        }
        cboThoiLuong.setSelectedItem(target);
    }

    private void chonThoiGianHuy(int gio) {
        String target = gio + " tiếng trước giờ khám";
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cboThoiGianHuy.getModel();
        if (model.getIndexOf(target) == -1) {
            model.addElement(target);
        }
        cboThoiGianHuy.setSelectedItem(target);
    }

    private int laySoTuCombo(String text, int fallback) {
        if (text == null) return fallback;
        String num = text.trim().split("\\s+")[0];
        try {
            return Integer.parseInt(num);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private LocalTime parseGioAnToan(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(text.trim(), TIME_PARSE);
        } catch (DateTimeParseException ex) {
            return null;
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

    private Icon taoIconSave() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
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
        lblNgayHienTai = new javax.swing.JLabel();
        lblTieuDeTrang = new javax.swing.JLabel();
        pnlCenterWrap = new javax.swing.JPanel();
        pnlCard = new javax.swing.JPanel();
        pnlCardHeader = new javax.swing.JPanel();
        pnlCardTitleWrap = new javax.swing.JPanel();
        lblTieuDeCard = new javax.swing.JLabel();
        lblMoTaCard = new javax.swing.JLabel();
        pnlBadgeWrap = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        pnlFormBody = new javax.swing.JPanel();
        pnlRow1 = new javax.swing.JPanel();
        pnlThoiLuong = new javax.swing.JPanel();
        lblThoiLuong = new javax.swing.JLabel();
        cboThoiLuong = new javax.swing.JComboBox<>();
        lblHintThoiLuong = new javax.swing.JLabel();
        pnlSoBN = new javax.swing.JPanel();
        lblSoBN = new javax.swing.JLabel();
        txtSoBN = new javax.swing.JTextField();
        lblHintSoBN = new javax.swing.JLabel();
        pnlRow2 = new javax.swing.JPanel();
        pnlCaSang = new javax.swing.JPanel();
        pnlCaSangInputs = new javax.swing.JPanel();
        txtGioBatDauSang = new javax.swing.JTextField();
        lblDashSang = new javax.swing.JLabel();
        txtGioKetThucSang = new javax.swing.JTextField();
        lblHintCaSang = new javax.swing.JLabel();
        lblCaSang = new javax.swing.JLabel();
        pnlCaChieu = new javax.swing.JPanel();
        pnlCaChieuInputs = new javax.swing.JPanel();
        txtGioBatDauChieu = new javax.swing.JTextField();
        lblDashChieu = new javax.swing.JLabel();
        txtGioKetThucChieu = new javax.swing.JTextField();
        lblHintCaChieu = new javax.swing.JLabel();
        lblCaChieu = new javax.swing.JLabel();
        pnlRow3 = new javax.swing.JPanel();
        pnlHuyLich = new javax.swing.JPanel();
        lblHuyLich = new javax.swing.JLabel();
        cboThoiGianHuy = new javax.swing.JComboBox<>();
        lblHintHuy = new javax.swing.JLabel();
        pnlTienCoc = new javax.swing.JPanel();
        lblTienCoc = new javax.swing.JLabel();
        txtTyLeTienCoc = new javax.swing.JTextField();
        lblHintTienCoc = new javax.swing.JLabel();
        pnlSummary = new javax.swing.JPanel();
        lblSummaryTitle = new javax.swing.JLabel();
        lblSummaryValue = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        btnKhoiPhuc = new javax.swing.JButton();
        btnLuu = new javax.swing.JButton();

        setBackground(new java.awt.Color(248, 250, 252));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setLayout(new java.awt.BorderLayout(0, 16));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblNgayHienTai.setForeground(new java.awt.Color(100, 116, 139));
        lblNgayHienTai.setText("Thứ Sáu, 25/12/2026");
        pnlHeader.add(lblNgayHienTai, java.awt.BorderLayout.EAST);

        lblTieuDeTrang.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieuDeTrang.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeTrang.setText("Cấu hình Slot & Quy tắc Đặt lịch");
        pnlHeader.add(lblTieuDeTrang, java.awt.BorderLayout.WEST);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenterWrap.setOpaque(false);
        pnlCenterWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        pnlCard.setOpaque(false);
        pnlCard.setPreferredSize(new java.awt.Dimension(740, 560));
        pnlCard.setLayout(new java.awt.BorderLayout());

        pnlCardHeader.setOpaque(false);
        pnlCardHeader.setLayout(new java.awt.BorderLayout(12, 0));

        pnlCardTitleWrap.setOpaque(false);
        pnlCardTitleWrap.setLayout(new javax.swing.BoxLayout(pnlCardTitleWrap, javax.swing.BoxLayout.PAGE_AXIS));

        lblTieuDeCard.setText("Thiết lập Quy tắc Đặt lịch & Sinh Slot tự động");
        pnlCardTitleWrap.add(lblTieuDeCard);

        lblMoTaCard.setText("Các tham số này được dùng làm mặc định khi bác sĩ tạo lịch làm việc hàng tuần.");
        pnlCardTitleWrap.add(lblMoTaCard);

        pnlCardHeader.add(pnlCardTitleWrap, java.awt.BorderLayout.WEST);

        pnlBadgeWrap.setOpaque(false);
        pnlBadgeWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 2));

        lblTrangThai.setText("Đang áp dụng");
        pnlBadgeWrap.add(lblTrangThai);

        pnlCardHeader.add(pnlBadgeWrap, java.awt.BorderLayout.EAST);

        pnlCard.add(pnlCardHeader, java.awt.BorderLayout.NORTH);

        pnlFormBody.setOpaque(false);
        pnlFormBody.setLayout(new javax.swing.BoxLayout(pnlFormBody, javax.swing.BoxLayout.PAGE_AXIS));

        pnlRow1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlRow1.setOpaque(false);
        pnlRow1.setLayout(new java.awt.GridLayout(1, 2, 20, 0));

        pnlThoiLuong.setOpaque(false);
        pnlThoiLuong.setLayout(new java.awt.BorderLayout(0, 5));

        lblThoiLuong.setText("Thời lượng mỗi slot khám");
        pnlThoiLuong.add(lblThoiLuong, java.awt.BorderLayout.NORTH);

        cboThoiLuong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "15 phút", "20 phút", "30 phút", "45 phút", "60 phút", " " }));
        cboThoiLuong.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlThoiLuong.add(cboThoiLuong, java.awt.BorderLayout.CENTER);

        lblHintThoiLuong.setText("Khoảng thời gian tiêu chuẩn cho mỗi lượt khám.");
        pnlThoiLuong.add(lblHintThoiLuong, java.awt.BorderLayout.PAGE_END);

        pnlRow1.add(pnlThoiLuong);

        pnlSoBN.setOpaque(false);
        pnlSoBN.setLayout(new java.awt.BorderLayout(0, 5));

        lblSoBN.setText("Số bệnh nhân tối đa trên một slot (1–5)");
        pnlSoBN.add(lblSoBN, java.awt.BorderLayout.NORTH);

        txtSoBN.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlSoBN.add(txtSoBN, java.awt.BorderLayout.CENTER);

        lblHintSoBN.setText("Giới hạn số lượng đặt lịch trực tuyến cùng khung giờ.");
        pnlSoBN.add(lblHintSoBN, java.awt.BorderLayout.PAGE_END);

        pnlRow1.add(pnlSoBN);

        pnlFormBody.add(pnlRow1);

        pnlRow2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlRow2.setOpaque(false);
        pnlRow2.setLayout(new java.awt.GridLayout(1, 2, 20, 0));

        pnlCaSang.setOpaque(false);
        pnlCaSang.setLayout(new java.awt.BorderLayout(0, 5));

        pnlCaSangInputs.setOpaque(false);
        pnlCaSangInputs.setLayout(new javax.swing.BoxLayout(pnlCaSangInputs, javax.swing.BoxLayout.LINE_AXIS));

        txtGioBatDauSang.setPreferredSize(new java.awt.Dimension(150, 38));
        pnlCaSangInputs.add(txtGioBatDauSang);

        lblDashSang.setText("-");
        pnlCaSangInputs.add(lblDashSang);

        txtGioKetThucSang.setPreferredSize(new java.awt.Dimension(150, 38));
        pnlCaSangInputs.add(txtGioKetThucSang);

        pnlCaSang.add(pnlCaSangInputs, java.awt.BorderLayout.CENTER);

        lblHintCaSang.setText("Mặc định 07:30 – 11:30 (8 slot / 30 phút).");
        pnlCaSang.add(lblHintCaSang, java.awt.BorderLayout.SOUTH);

        lblCaSang.setText("Giờ làm việc ca sáng");
        pnlCaSang.add(lblCaSang, java.awt.BorderLayout.NORTH);

        pnlRow2.add(pnlCaSang);

        pnlCaChieu.setOpaque(false);
        pnlCaChieu.setLayout(new java.awt.BorderLayout(0, 5));

        pnlCaChieuInputs.setOpaque(false);
        pnlCaChieuInputs.setLayout(new javax.swing.BoxLayout(pnlCaChieuInputs, javax.swing.BoxLayout.LINE_AXIS));

        txtGioBatDauChieu.setPreferredSize(new java.awt.Dimension(150, 38));
        pnlCaChieuInputs.add(txtGioBatDauChieu);

        lblDashChieu.setText("-");
        pnlCaChieuInputs.add(lblDashChieu);

        txtGioKetThucChieu.setPreferredSize(new java.awt.Dimension(150, 38));
        pnlCaChieuInputs.add(txtGioKetThucChieu);

        pnlCaChieu.add(pnlCaChieuInputs, java.awt.BorderLayout.CENTER);

        lblHintCaChieu.setText("Mặc định 13:30 – 17:00 (7 slot / 30 phút).");
        pnlCaChieu.add(lblHintCaChieu, java.awt.BorderLayout.SOUTH);

        lblCaChieu.setText("Giờ làm việc ca chiều");
        pnlCaChieu.add(lblCaChieu, java.awt.BorderLayout.NORTH);

        pnlRow2.add(pnlCaChieu);

        pnlFormBody.add(pnlRow2);

        pnlRow3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        pnlRow3.setOpaque(false);
        pnlRow3.setLayout(new java.awt.GridLayout(1, 2, 20, 0));

        pnlHuyLich.setOpaque(false);
        pnlHuyLich.setLayout(new java.awt.BorderLayout(0, 5));

        lblHuyLich.setText("Thời gian tối thiểu cho phép tự hủy / đổi lịch");
        pnlHuyLich.add(lblHuyLich, java.awt.BorderLayout.NORTH);

        cboThoiGianHuy.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlHuyLich.add(cboThoiGianHuy, java.awt.BorderLayout.CENTER);

        lblHintHuy.setText("Áp dụng cho bệnh nhân thao tác trên cổng đặt lịch.");
        pnlHuyLich.add(lblHintHuy, java.awt.BorderLayout.PAGE_END);

        pnlRow3.add(pnlHuyLich);

        pnlTienCoc.setOpaque(false);
        pnlTienCoc.setLayout(new java.awt.BorderLayout(0, 5));

        lblTienCoc.setText("Tỷ lệ tiền cọc đặt lịch (%)");
        pnlTienCoc.add(lblTienCoc, java.awt.BorderLayout.NORTH);

        txtTyLeTienCoc.setPreferredSize(new java.awt.Dimension(200, 38));
        pnlTienCoc.add(txtTyLeTienCoc, java.awt.BorderLayout.CENTER);

        lblHintTienCoc.setText("Áp dụng từ 0% đến 100% giá khám cơ bản.");
        pnlTienCoc.add(lblHintTienCoc, java.awt.BorderLayout.PAGE_END);

        pnlRow3.add(pnlTienCoc);

        pnlFormBody.add(pnlRow3);

        pnlSummary.setBackground(new java.awt.Color(248, 250, 252));
        pnlSummary.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
        pnlSummary.setForeground(new java.awt.Color(248, 250, 252));
        pnlSummary.setLayout(new javax.swing.BoxLayout(pnlSummary, javax.swing.BoxLayout.PAGE_AXIS));

        lblSummaryTitle.setText("Tổng số slot sinh tự động / ngày");
        pnlSummary.add(lblSummaryTitle);

        lblSummaryValue.setText("15 slot / bác sĩ (Ca sáng: 8 • Ca chiều: 7)");
        pnlSummary.add(lblSummaryValue);

        pnlFormBody.add(pnlSummary);

        pnlCard.add(pnlFormBody, java.awt.BorderLayout.CENTER);

        pnlFooter.setOpaque(false);
        pnlFooter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnKhoiPhuc.setText("Hoàn tác");
        btnKhoiPhuc.setPreferredSize(new java.awt.Dimension(102, 38));
        pnlFooter.add(btnKhoiPhuc);

        btnLuu.setText("Lưu quy tắc cấu hình");
        btnLuu.setPreferredSize(new java.awt.Dimension(196, 38));
        pnlFooter.add(btnLuu);

        pnlCard.add(pnlFooter, java.awt.BorderLayout.PAGE_END);

        pnlCenterWrap.add(pnlCard);

        add(pnlCenterWrap, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKhoiPhuc;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboThoiGianHuy;
    private javax.swing.JComboBox<String> cboThoiLuong;
    private javax.swing.JLabel lblCaChieu;
    private javax.swing.JLabel lblCaSang;
    private javax.swing.JLabel lblDashChieu;
    private javax.swing.JLabel lblDashSang;
    private javax.swing.JLabel lblHintCaChieu;
    private javax.swing.JLabel lblHintCaSang;
    private javax.swing.JLabel lblHintHuy;
    private javax.swing.JLabel lblHintSoBN;
    private javax.swing.JLabel lblHintThoiLuong;
    private javax.swing.JLabel lblHintTienCoc;
    private javax.swing.JLabel lblHuyLich;
    private javax.swing.JLabel lblMoTaCard;
    private javax.swing.JLabel lblNgayHienTai;
    private javax.swing.JLabel lblSoBN;
    private javax.swing.JLabel lblSummaryTitle;
    private javax.swing.JLabel lblSummaryValue;
    private javax.swing.JLabel lblThoiLuong;
    private javax.swing.JLabel lblTienCoc;
    private javax.swing.JLabel lblTieuDeCard;
    private javax.swing.JLabel lblTieuDeTrang;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlBadgeWrap;
    private javax.swing.JPanel pnlCaChieu;
    private javax.swing.JPanel pnlCaChieuInputs;
    private javax.swing.JPanel pnlCaSang;
    private javax.swing.JPanel pnlCaSangInputs;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlCardHeader;
    private javax.swing.JPanel pnlCardTitleWrap;
    private javax.swing.JPanel pnlCenterWrap;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlFormBody;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHuyLich;
    private javax.swing.JPanel pnlRow1;
    private javax.swing.JPanel pnlRow2;
    private javax.swing.JPanel pnlRow3;
    private javax.swing.JPanel pnlSoBN;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlThoiLuong;
    private javax.swing.JPanel pnlTienCoc;
    private javax.swing.JTextField txtGioBatDauChieu;
    private javax.swing.JTextField txtGioBatDauSang;
    private javax.swing.JTextField txtGioKetThucChieu;
    private javax.swing.JTextField txtGioKetThucSang;
    private javax.swing.JTextField txtSoBN;
    private javax.swing.JTextField txtTyLeTienCoc;
    // End of variables declaration//GEN-END:variables
}
