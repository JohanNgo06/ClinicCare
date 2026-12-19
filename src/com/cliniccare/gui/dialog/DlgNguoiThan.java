/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.cliniccare.gui.dialog;
import com.cliniccare.entity.NguoiThan;
import com.cliniccare.utils.ThemeUtils;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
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
public class DlgNguoiThan extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DlgNguoiThan.class.getName());

    /**
     * Creates new form DlgNguoiThan
     */
    
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{8,10}$");

    private NguoiThan nguoiThan;
    private boolean saved = false;

    public DlgNguoiThan(Frame parent, boolean modal) {
        this(parent, modal, null);
    }

    
    public DlgNguoiThan(java.awt.Frame parent, boolean modal, NguoiThan nguoiThanSua) {
        super(parent, modal);
        initComponents();
        initCustomUI();
        cauHinhCheDo(nguoiThanSua);
    }
    
     private void initCustomUI() {
        setLocationRelativeTo(getOwner());
        setResizable(false);

        // Xếp lại pnlTitleRow cho tiêu đề và badge có khoảng cách gọn
        pnlTitleRow.removeAll();
        pnlTitleRow.setOpaque(false);
        pnlTitleRow.setLayout(new BoxLayout(pnlTitleRow, BoxLayout.X_AXIS));
        lblTieuDeDlg.setAlignmentY(Component.CENTER_ALIGNMENT);
        lblMaHoSo.setAlignmentY(Component.CENTER_ALIGNMENT);
        pnlTitleRow.add(lblTieuDeDlg);
        pnlTitleRow.add(Box.createHorizontalStrut(10));
        pnlTitleRow.add(lblMaHoSo);

        // Badge "Mã hồ sơ: NT-01"
        lblMaHoSo.setOpaque(true);
        lblMaHoSo.setBackground(Color.decode("#F1F5F9"));
        lblMaHoSo.setForeground(Color.decode("#475569"));
        lblMaHoSo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMaHoSo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E2E8F0")),
                new EmptyBorder(2, 8, 2, 8)
        ));

        // Đảm bảo lblDiUng và scrDiUng nằm đúng trong pnlDiUng (kể cả khi chưa kéo lại trên Design)
        pnlDiUng.removeAll();
        pnlDiUng.setOpaque(false);
        pnlDiUng.setLayout(new BorderLayout(0, 6));
        pnlDiUng.add(lblDiUng, BorderLayout.NORTH);
        pnlDiUng.add(scrDiUng, BorderLayout.CENTER);
        pnlForm.add(pnlDiUng, BorderLayout.CENTER);

        // Nạp ComboBox Quan hệ
        cboQuanHe.setModel(new DefaultComboBoxModel<>(new String[]{
            "Bố", "Mẹ", "Vợ", "Chồng", "Con", "Anh/Chị/Em", "Ông/Bà", "Khác"
        }));
        cboQuanHe.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        // Đồng bộ font & màu nhãn
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = Color.decode("#334155");
        for (JLabel lbl : new JLabel[]{lblHoTen, lblQuanHe, lblNgaySinh, lblSdt, lblEmail, lblDiUng}) {
            lbl.setFont(labelFont);
            lbl.setForeground(labelColor);
        }
        lblTieuDeDlg.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTieuDeDlg.setForeground(Color.decode("#0F172A"));
        lblMoTaDlg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMoTaDlg.setForeground(Color.decode("#64748B"));

        // Style ô nhập theo ThemeUtils (giống FrmDangNhap)
        ThemeUtils.styleSearchField(txtHoTen, "VD: Trần Bảo An");
        ThemeUtils.styleSearchField(txtNgaySinh, "dd/MM/yyyy");
        ThemeUtils.styleSearchField(txtSdt, "0909 123 456");
        ThemeUtils.styleSearchField(txtEmail, "baoan.tran@gmail.com");

        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);
        for (JComponent c : new JComponent[]{txtHoTen, cboQuanHe, txtNgaySinh, txtSdt, txtEmail}) {
            c.setFont(inputFont);
            c.setPreferredSize(new Dimension(220, 36));
        }

        // Style ô Tiền sử dị ứng / Ghi chú
        txtTienSuDiUng.setFont(inputFont);
        txtTienSuDiUng.setLineWrap(true);
        txtTienSuDiUng.setWrapStyleWord(true);
        txtTienSuDiUng.setBorder(new EmptyBorder(8, 10, 8, 10));
        scrDiUng.setPreferredSize(new Dimension(460, 92));
        scrDiUng.setBorder(new RoundedLineBorder(Color.decode("#CBD5E1"), 8, new Insets(1, 1, 1, 1)));
        scrDiUng.getViewport().setBackground(Color.WHITE);

        // Đường kẻ mảnh trên thanh nút bấm
        pnlFooter.setOpaque(false);
        pnlFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.decode("#E2E8F0")),
                new EmptyBorder(14, 0, 0, 0)
        ));
        pnlFooterRight.setOpaque(false);
        pnlFooterRight.setLayout(new BorderLayout(10, 0));

        // Style nút bấm
        ThemeUtils.styleOutlineButton(btnHuy);
        ThemeUtils.stylePrimaryButton(btnLuu);
        btnHuy.setPreferredSize(new Dimension(84, 36));
        btnLuu.setPreferredSize(new Dimension(155, 36));
        Cursor hand = new Cursor(Cursor.HAND_CURSOR);
        btnHuy.setCursor(hand);
        btnLuu.setCursor(hand);

        // Gắn sự kiện
        btnHuy.addActionListener(e -> dispose());
        btnLuu.addActionListener(e -> xuLyLuu());
        getRootPane().setDefaultButton(btnLuu);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void cauHinhCheDo(NguoiThan nguoiThanSua) {
        this.nguoiThan = nguoiThanSua;
        boolean isEdit = (nguoiThanSua != null);

        pnlFooter.removeAll();
        pnlFooterRight.removeAll();

        if (isEdit) {
            setTitle("Cập nhật thông tin người thân");
            lblTieuDeDlg.setText("Cập nhật thông tin người thân");
            int ma = nguoiThanSua.getMaNguoiThan();
            lblMaHoSo.setText("Mã hồ sơ: " + (ma > 0 ? String.format("NT-%02d", ma) : "NT-NEW"));
            lblMaHoSo.setVisible(true);
            lblMoTaDlg.setVisible(false);

            lblHoTen.setText("Họ và tên");
            lblEmail.setText("<html>Email <span style='color:#94A3B8;font-weight:normal;'>(tùy chọn)</span></html>");
            lblDiUng.setText("Tiền sử dị ứng / Ghi chú bệnh lý");
            btnLuu.setText("Lưu thay đổi");

            // Đổ dữ liệu cũ lên form
            txtHoTen.setText(nguoiThanSua.getHoTen() != null ? nguoiThanSua.getHoTen() : "");
            if (nguoiThanSua.getQuanHe() != null) {
                cboQuanHe.setSelectedItem(nguoiThanSua.getQuanHe());
            }
            if (nguoiThanSua.getNgaySinh() != null) {
                txtNgaySinh.setText(nguoiThanSua.getNgaySinh().format(DATE_FMT));
            }
            txtSdt.setText(nguoiThanSua.getSdt() != null ? nguoiThanSua.getSdt() : "");
            txtEmail.setText(nguoiThanSua.getEmail() != null ? nguoiThanSua.getEmail() : "");
            txtTienSuDiUng.setText(nguoiThanSua.getTienSuDiUng() != null ? nguoiThanSua.getTienSuDiUng() : "");

            // Chế độ Sửa: Hủy nằm trái, Lưu thay đổi nằm phải
            pnlFooter.add(btnHuy, BorderLayout.WEST);
            pnlFooterRight.add(btnLuu, BorderLayout.EAST);
            pnlFooter.add(pnlFooterRight, BorderLayout.EAST);
        } else {
            setTitle("Thêm người thân mới");
            lblTieuDeDlg.setText("Thêm người thân mới");
            lblMaHoSo.setVisible(false);
            lblMoTaDlg.setText("Lưu thông tin người thân để đặt lịch khám nhanh chóng cho gia đình.");
            lblMoTaDlg.setVisible(true);

            lblHoTen.setText("Họ tên");
            lblEmail.setText("Email");
            lblDiUng.setText("Tiền sử dị ứng / Ghi chú");
            btnLuu.setText("Thêm người thân");

            // Chế độ Thêm: cả 2 nút nằm sát phải
            pnlFooterRight.add(btnHuy, BorderLayout.WEST);
            pnlFooterRight.add(btnLuu, BorderLayout.EAST);
            pnlFooter.add(pnlFooterRight, BorderLayout.EAST);
        }

        pnlMain.revalidate();
        pnlMain.repaint();
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void xuLyLuu() {
        String hoTen = txtHoTen.getText().trim();
        String quanHe = String.valueOf(cboQuanHe.getSelectedItem());
        String ngaySinhStr = txtNgaySinh.getText().trim();
        String sdt = txtSdt.getText().replaceAll("\\s+", "").trim();
        String email = txtEmail.getText().trim();
        String diUng = txtTienSuDiUng.getText().trim();

        if (hoTen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên người thân.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            txtHoTen.requestFocus();
            return;
        }

        LocalDate ngaySinh;
        try {
            ngaySinh = LocalDate.parse(ngaySinhStr, DATE_FMT);
            if (ngaySinh.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Ngày sinh không được lớn hơn ngày hiện tại.", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                txtNgaySinh.requestFocus();
                return;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập ngày sinh đúng định dạng dd/MM/yyyy (VD: 15/03/1964).", "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            txtNgaySinh.requestFocus();
            return;
        }

        if (!sdt.isEmpty() && !PHONE_PATTERN.matcher(sdt).matches()) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không hợp lệ (bắt đầu bằng 0 và có 9–11 chữ số).", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            txtSdt.requestFocus();
            return;
        }

        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Địa chỉ email không đúng định dạng.", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }

        if (this.nguoiThan == null) {
            this.nguoiThan = new NguoiThan();
        }
        this.nguoiThan.setHoTen(hoTen);
        this.nguoiThan.setQuanHe(quanHe);
        this.nguoiThan.setNgaySinh(ngaySinh);
        this.nguoiThan.setSdt(sdt);
        this.nguoiThan.setEmail(email);
        this.nguoiThan.setTienSuDiUng(diUng);

        this.saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public NguoiThan getNguoiThan() {
        return nguoiThan;
    }

    private static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int arc;
        private final Insets insets;

        RoundedLineBorder(Color color, int arc, Insets insets) {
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

        pnlMain = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        pnlTitleRow = new javax.swing.JPanel();
        lblTieuDeDlg = new javax.swing.JLabel();
        lblMaHoSo = new javax.swing.JLabel();
        lblMoTaDlg = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        pnlFormGrid = new javax.swing.JPanel();
        pnlHoTen = new javax.swing.JPanel();
        txtHoTen = new javax.swing.JTextField();
        lblHoTen = new javax.swing.JLabel();
        pnlQuanHe = new javax.swing.JPanel();
        cboQuanHe = new javax.swing.JComboBox<>();
        lblQuanHe = new javax.swing.JLabel();
        pnlNgaySinh = new javax.swing.JPanel();
        txtNgaySinh = new javax.swing.JTextField();
        lblNgaySinh = new javax.swing.JLabel();
        pnlSdt = new javax.swing.JPanel();
        txtSdt = new javax.swing.JTextField();
        lblSdt = new javax.swing.JLabel();
        pnlEmail = new javax.swing.JPanel();
        txtEmail = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        pnlSpacer = new javax.swing.JPanel();
        lblDiUng = new javax.swing.JLabel();
        pnlDiUng = new javax.swing.JPanel();
        scrDiUng = new javax.swing.JScrollPane();
        txtTienSuDiUng = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        pnlFooterRight = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnLuu = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Hồ sơ người thân");
        setModal(true);
        setResizable(false);

        pnlMain.setBackground(new java.awt.Color(255, 255, 255));
        pnlMain.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 18, 24));
        pnlMain.setPreferredSize(new java.awt.Dimension(540, 490));
        pnlMain.setLayout(new java.awt.BorderLayout(0, 16));

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setLayout(new java.awt.BorderLayout(0, 4));

        pnlTitleRow.setBackground(new java.awt.Color(255, 255, 255));
        pnlTitleRow.setLayout(new javax.swing.BoxLayout(pnlTitleRow, javax.swing.BoxLayout.LINE_AXIS));

        lblTieuDeDlg.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDeDlg.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeDlg.setText("Thêm người thân mới");
        pnlTitleRow.add(lblTieuDeDlg);

        lblMaHoSo.setBackground(new java.awt.Color(241, 245, 249));
        lblMaHoSo.setForeground(new java.awt.Color(71, 85, 105));
        lblMaHoSo.setText("Mã hồ sơ: NT-01");
        lblMaHoSo.setOpaque(true);
        pnlTitleRow.add(lblMaHoSo);

        pnlHeader.add(pnlTitleRow, java.awt.BorderLayout.PAGE_START);

        lblMoTaDlg.setForeground(new java.awt.Color(100, 116, 139));
        lblMoTaDlg.setText("Lưu thông tin người thân để đặt lịch khám nhanh chóng cho gia đình.");
        pnlHeader.add(lblMoTaDlg, java.awt.BorderLayout.CENTER);

        pnlMain.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 12));

        pnlFormGrid.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormGrid.setLayout(new java.awt.GridLayout(3, 2, 16, 12));

        pnlHoTen.setBackground(new java.awt.Color(255, 255, 255));
        pnlHoTen.setLayout(new java.awt.BorderLayout(0, 6));
        pnlHoTen.add(txtHoTen, java.awt.BorderLayout.PAGE_END);

        lblHoTen.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHoTen.setForeground(new java.awt.Color(51, 65, 85));
        lblHoTen.setText("Họ tên");
        pnlHoTen.add(lblHoTen, java.awt.BorderLayout.PAGE_START);

        pnlFormGrid.add(pnlHoTen);

        pnlQuanHe.setBackground(new java.awt.Color(255, 255, 255));
        pnlQuanHe.setLayout(new java.awt.BorderLayout(0, 6));

        cboQuanHe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bố", "Mẹ", "Vợ", "Chồng", "Con", "Anh/Chị/Em", "Ông/Bà", "Khác" }));
        pnlQuanHe.add(cboQuanHe, java.awt.BorderLayout.PAGE_END);

        lblQuanHe.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblQuanHe.setForeground(new java.awt.Color(51, 65, 85));
        lblQuanHe.setText("Quan hệ");
        pnlQuanHe.add(lblQuanHe, java.awt.BorderLayout.PAGE_START);

        pnlFormGrid.add(pnlQuanHe);

        pnlNgaySinh.setBackground(new java.awt.Color(255, 255, 255));
        pnlNgaySinh.setLayout(new java.awt.BorderLayout(0, 6));
        pnlNgaySinh.add(txtNgaySinh, java.awt.BorderLayout.CENTER);

        lblNgaySinh.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNgaySinh.setForeground(new java.awt.Color(51, 65, 85));
        lblNgaySinh.setText("Ngày sinh");
        pnlNgaySinh.add(lblNgaySinh, java.awt.BorderLayout.PAGE_START);

        pnlFormGrid.add(pnlNgaySinh);

        pnlSdt.setBackground(new java.awt.Color(255, 255, 255));
        pnlSdt.setLayout(new java.awt.BorderLayout(0, 6));
        pnlSdt.add(txtSdt, java.awt.BorderLayout.CENTER);

        lblSdt.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSdt.setForeground(new java.awt.Color(51, 65, 85));
        lblSdt.setText("Số điện thoại");
        pnlSdt.add(lblSdt, java.awt.BorderLayout.PAGE_START);

        pnlFormGrid.add(pnlSdt);

        pnlEmail.setBackground(new java.awt.Color(255, 255, 255));
        pnlEmail.setLayout(new java.awt.BorderLayout(0, 6));
        pnlEmail.add(txtEmail, java.awt.BorderLayout.CENTER);

        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(51, 65, 85));
        lblEmail.setText("Email");
        pnlEmail.add(lblEmail, java.awt.BorderLayout.PAGE_START);

        pnlFormGrid.add(pnlEmail);

        pnlSpacer.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormGrid.add(pnlSpacer);

        pnlForm.add(pnlFormGrid, java.awt.BorderLayout.PAGE_START);

        lblDiUng.setForeground(new java.awt.Color(51, 65, 85));
        lblDiUng.setText("Tiền sử dị ứng / Ghi chú");
        pnlForm.add(lblDiUng, java.awt.BorderLayout.PAGE_END);

        pnlDiUng.setBackground(new java.awt.Color(255, 255, 255));
        pnlDiUng.setLayout(new java.awt.BorderLayout(0, 6));
        pnlForm.add(pnlDiUng, java.awt.BorderLayout.CENTER);

        scrDiUng.setPreferredSize(new java.awt.Dimension(400, 88));

        txtTienSuDiUng.setColumns(20);
        txtTienSuDiUng.setLineWrap(true);
        txtTienSuDiUng.setRows(3);
        txtTienSuDiUng.setWrapStyleWord(true);
        scrDiUng.setViewportView(txtTienSuDiUng);

        pnlForm.add(scrDiUng, java.awt.BorderLayout.PAGE_END);

        pnlMain.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        pnlFooter.setLayout(new java.awt.BorderLayout());

        pnlFooterRight.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooterRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnHuy.setText("Hủy");
        btnHuy.setPreferredSize(new java.awt.Dimension(84, 36));
        pnlFooterRight.add(btnHuy);

        btnLuu.setText("Thêm người thân");
        btnLuu.setPreferredSize(new java.awt.Dimension(155, 36));
        pnlFooterRight.add(btnLuu);

        pnlFooter.add(pnlFooterRight, java.awt.BorderLayout.LINE_END);

        pnlMain.add(pnlFooter, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlMain, java.awt.BorderLayout.CENTER);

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
                DlgNguoiThan dialog = new DlgNguoiThan(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboQuanHe;
    private javax.swing.JLabel lblDiUng;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblMaHoSo;
    private javax.swing.JLabel lblMoTaDlg;
    private javax.swing.JLabel lblNgaySinh;
    private javax.swing.JLabel lblQuanHe;
    private javax.swing.JLabel lblSdt;
    private javax.swing.JLabel lblTieuDeDlg;
    private javax.swing.JPanel pnlDiUng;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlFooterRight;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlFormGrid;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHoTen;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPanel pnlNgaySinh;
    private javax.swing.JPanel pnlQuanHe;
    private javax.swing.JPanel pnlSdt;
    private javax.swing.JPanel pnlSpacer;
    private javax.swing.JPanel pnlTitleRow;
    private javax.swing.JScrollPane scrDiUng;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JTextField txtSdt;
    private javax.swing.JTextArea txtTienSuDiUng;
    // End of variables declaration//GEN-END:variables
}
