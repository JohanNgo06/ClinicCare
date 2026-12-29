/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.cliniccare.gui.admin;
import com.cliniccare.bus.KhoThuocBUS;
import com.cliniccare.bus.KhoThuocBUS.Loc;
import com.cliniccare.gui.dialog.DlgThemThuoc;
import com.cliniccare.gui.dialog.DlgNhapLoThuoc;
import java.util.concurrent.Callable;
import com.cliniccare.utils.ThemeUtils;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
public class PnlKhoThuoc extends javax.swing.JPanel {

    private static final String GOI_Y =
        "Tìm theo mã thuốc, tên thuốc, hoạt chất hoặc số lô...";

    private final KhoThuocBUS bus = new KhoThuocBUS();

    private KhoThuocBUS.Kho kho;

    private boolean dangBan;

    private final NumberFormat tien =
        NumberFormat.getNumberInstance(
                Locale.forLanguageTag("vi-VN")
        );

    
    public PnlKhoThuoc() {

    initComponents();

    // Đồng bộ giao diện theo quy định nhóm
    ThemeUtils.styleCard(pnlTongDanhMuc);
    ThemeUtils.styleCard(pnlSapHetTon);
    ThemeUtils.styleCard(pnlSapHetHan);
    ThemeUtils.styleCard(pnlDanhSach);

    ThemeUtils.styleOutlineButton(btnThemThuoc);
    ThemeUtils.stylePrimaryButton(btnNhapLo);

    ThemeUtils.styleSearchField(txtTimKiem, GOI_Y);
    
    // Thiết lập sự kiện
    ganSuKien();
    // Tải dữ liệu từ SQL Server
    taiDuLieu();
}

    private void taiDuLieu() {
    if (dangBan) return;

    lblNgay.setText(LocalDate.now().format(KhoThuocBUS.NGAY));

    chayNen(bus::taiKho, k -> {
        kho = k;

        lblTongDanhMuc.setText(String.valueOf(k.thuoc().size()));
        lblSapHetTon.setText(String.valueOf(k.sapHetTon()));
        lblSapHetHan.setText(String.valueOf(k.sapHetHan()));

        locBang();
    }, null);
}
    private void locBang() {
    if (kho == null || cboTrangThai.getSelectedIndex() < 0) {
        return;   }
    // Lấy model của bảng đã thiết kế trong NetBeans
    DefaultTableModel model = (DefaultTableModel) tblKhoThuoc.getModel();

    // Lấy từ khóa tìm kiếm
    String q = txtTimKiem.getText().strip();

    if (GOI_Y.equalsIgnoreCase(q)) {
        q = "";
    }

    // Lấy trạng thái đang chọn
    Loc loc = Loc.values()[cboTrangThai.getSelectedIndex()];

    // Xóa dữ liệu cũ, giữ nguyên cấu trúc bảng
    model.setRowCount(0);

    // Đổ dữ liệu vào bảng
    for (var d : kho.dong()) {

        if (!d.khop(q, loc)) {
            continue; }
        var t = d.thuoc();
        var l = d.lo();

        model.addRow(new Object[]{
            t.maThuoc(),
            t.tenThuoc(),
            t.hoatChat(),
            t.donViTinh(),
            l == null ? "—" : l.soLo(),
            l == null ? "—" : l.hanSuDung().format(KhoThuocBUS.NGAY),
            d.tonKhaDung(),
            tien.format(t.donGiaBan()) + " đ",
            d.trangThai()
        });
    }
}
    private void ganSuKien() {

    // Xóa dữ liệu mặc định của JComboBox
    cboTrangThai.removeAllItems();
    // Thêm các trạng thái
    for (Loc tt : Loc.values()) {
        cboTrangThai.addItem(tt.toString());
    }
    // Lọc khi chọn trạng thái
    cboTrangThai.addActionListener(e -> {
        locBang();
    });

    // Tìm kiếm ngay khi nhập chữ
    txtTimKiem.getDocument().addDocumentListener(
        new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                locBang();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                locBang();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                locBang();
            }
        }
    );
}
   private void datBan(boolean ban) {

    dangBan = ban;

    btnThemThuoc.setEnabled(
            !ban && kho != null
    );

    btnNhapLo.setEnabled(
            !ban
            && kho != null
            && !kho.thuoc().isEmpty()
    );
}
   private <T> void chayNen(Callable<T> viec, Consumer<T> xong, Runnable suaLai) {
    datBan(true);
    new SwingWorker<T, Void>() {
        @Override
        protected T doInBackground() throws Exception {
            return viec.call();
        }
        @Override
        protected void done() {
            try {
                T ketQua = get();
                dangBan = false;
                xong.accept(ketQua);
                if (!dangBan) {
                    datBan(false);
                }
            } catch (InterruptedException ex) {
                datBan(false);
                Thread.currentThread().interrupt();
            } catch (ExecutionException ex) {
                datBan(false);
                Throwable loi = ex.getCause();
                String msg;
                boolean sua = false;
                // Lỗi nhập dữ liệu
                if (loi instanceof IllegalArgumentException) {
                    msg = loi.getMessage();
                    sua = true;
                // Lỗi trùng mã
                } else if (
                        loi instanceof java.sql.SQLException sql
                        && (sql.getErrorCode() == 2627 || sql.getErrorCode() == 2601)
                ) {
                    msg = "Mã đã tồn tại. " + "Vui lòng nhập mã khác.";
                    sua = true;
                // Lỗi kết nối hoặc truy vấn
                } else {
                    msg = suaLai == null
                            ? "Chưa tải được dữ liệu. "
                            + "Kiểm tra kết nối."

                            : "Chưa xác nhận được kết quả lưu. "
                            + "Kiểm tra lại dữ liệu.";
                    loi.printStackTrace();
                }
                JOptionPane.showMessageDialog(
                        PnlKhoThuoc.this,
                        msg,
                        "Kho thuốc",
                        JOptionPane.WARNING_MESSAGE
                );
                // Mở lại form nếu nhập sai
                if (sua && suaLai != null) {

                    SwingUtilities.invokeLater(suaLai);
                }
            }
        }
    }.execute();
}
   private void moDialogKho(boolean nhapLo) {
    if (dangBan || kho == null) {
        return;
    }
    // Lấy cửa sổ cha
    var w = SwingUtilities.getWindowAncestor(this);
    java.awt.Frame cha = w instanceof java.awt.Frame f ? f : null;
    // Mở dialog nhập lô
    if (nhapLo) {
        DlgNhapLoThuoc dlg = new DlgNhapLoThuoc(cha, true);
        // Truyền dữ liệu kho vào dialog
        dlg.setKho(kho);
        dlg.setLocationRelativeTo(this);
        xuLyDialog(dlg::mo);
    } else {
        // Mở dialog thêm thuốc
        DlgThemThuoc dlg = new DlgThemThuoc(cha, true);
        dlg.setLocationRelativeTo(this);
        xuLyDialog(dlg::mo);
    }
}
   private void xuLyDialog(java.util.function.Supplier<Callable<Void>> mo) {
    // Hiển thị dialog
    Callable<Void> lenh = mo.get();
    // Người dùng bấm Hủy hoặc X
    if (lenh == null) {
        return;
    }
    // Sử dụng hàm chạy nền đã có
    chayNen(lenh, k -> {
        // Xóa từ khóa tìm kiếm
        txtTimKiem.setText("");
        // Đưa bộ lọc về tất cả trạng thái
        cboTrangThai.setSelectedIndex(0);
        // Tải li bảng và thống kê
        taiDuLieu();
        JOptionPane.showMessageDialog(
                this,
                "Đã lưu thành công.",
                "ClinicCare",
                JOptionPane.INFORMATION_MESSAGE
        );
    }, () -> xuLyDialog(mo));
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlNen = new javax.swing.JPanel();
        pnlTieuDe = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        lblNgay = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        pnlTongDanhMuc = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblTongDanhMuc = new javax.swing.JLabel();
        pnlSapHetTon = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblSapHetTon = new javax.swing.JLabel();
        pnlSapHetHan = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblSapHetHan = new javax.swing.JLabel();
        pnlDanhMuc = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        txtDanhSachThuoc = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        btnThemThuoc = new javax.swing.JButton();
        btnNhapLo = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        txtTimKiem = new javax.swing.JTextField();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlDanhSach = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKhoThuoc = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        pnlNen.setBackground(new java.awt.Color(248, 250, 252));
        pnlNen.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pnlNen.setLayout(new java.awt.BorderLayout(0, 15));

        pnlTieuDe.setBackground(new java.awt.Color(248, 250, 252));
        pnlTieuDe.setOpaque(false);
        pnlTieuDe.setPreferredSize(new java.awt.Dimension(1040, 180));
        pnlTieuDe.setLayout(new java.awt.BorderLayout(0, 15));

        jPanel1.setBackground(new java.awt.Color(248, 250, 252));
        jPanel1.setPreferredSize(new java.awt.Dimension(927, 50));
        jPanel1.setLayout(new java.awt.BorderLayout(12, 0));

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDe.setText("Quản Lý Kho Thuốc & Lô Nhập");
        jPanel1.add(lblTieuDe, java.awt.BorderLayout.CENTER);

        lblNgay.setText("Thứ năm, 03/12/2026");
        jPanel1.add(lblNgay, java.awt.BorderLayout.EAST);

        pnlTieuDe.add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel2.setBackground(new java.awt.Color(248, 250, 252));
        jPanel2.setPreferredSize(new java.awt.Dimension(322, 100));
        jPanel2.setLayout(new java.awt.GridLayout(1, 3, 20, 0));

        pnlTongDanhMuc.setBackground(new java.awt.Color(255, 255, 255));
        pnlTongDanhMuc.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 2));
        pnlTongDanhMuc.setPreferredSize(new java.awt.Dimension(322, 90));

        jLabel1.setText("Tổng danh mục thuốc");

        lblTongDanhMuc.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTongDanhMuc.setText("120");

        javax.swing.GroupLayout pnlTongDanhMucLayout = new javax.swing.GroupLayout(pnlTongDanhMuc);
        pnlTongDanhMuc.setLayout(pnlTongDanhMucLayout);
        pnlTongDanhMucLayout.setHorizontalGroup(
            pnlTongDanhMucLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTongDanhMucLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTongDanhMucLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTongDanhMuc)
                    .addComponent(jLabel1))
                .addContainerGap(193, Short.MAX_VALUE))
        );
        pnlTongDanhMucLayout.setVerticalGroup(
            pnlTongDanhMucLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTongDanhMucLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTongDanhMuc)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jPanel2.add(pnlTongDanhMuc);

        pnlSapHetTon.setBackground(new java.awt.Color(255, 255, 255));
        pnlSapHetTon.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(217, 119, 6), 2));
        pnlSapHetTon.setPreferredSize(new java.awt.Dimension(322, 90));

        jLabel3.setText("Thuốc sắp hết tồn kho (<20)");

        lblSapHetTon.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblSapHetTon.setForeground(new java.awt.Color(217, 119, 6));
        lblSapHetTon.setText("7");

        javax.swing.GroupLayout pnlSapHetTonLayout = new javax.swing.GroupLayout(pnlSapHetTon);
        pnlSapHetTon.setLayout(pnlSapHetTonLayout);
        pnlSapHetTonLayout.setHorizontalGroup(
            pnlSapHetTonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSapHetTonLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSapHetTonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(lblSapHetTon))
                .addContainerGap(159, Short.MAX_VALUE))
        );
        pnlSapHetTonLayout.setVerticalGroup(
            pnlSapHetTonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSapHetTonLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSapHetTon)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        jPanel2.add(pnlSapHetTon);

        pnlSapHetHan.setBackground(new java.awt.Color(255, 255, 255));
        pnlSapHetHan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 38, 38), 2));
        pnlSapHetHan.setPreferredSize(new java.awt.Dimension(322, 90));

        jLabel4.setText("Lô thuốc sắp hết hạn (< 30 ngày)");

        lblSapHetHan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblSapHetHan.setForeground(new java.awt.Color(220, 38, 38));
        lblSapHetHan.setText("4");

        javax.swing.GroupLayout pnlSapHetHanLayout = new javax.swing.GroupLayout(pnlSapHetHan);
        pnlSapHetHan.setLayout(pnlSapHetHanLayout);
        pnlSapHetHanLayout.setHorizontalGroup(
            pnlSapHetHanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSapHetHanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSapHetHanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(lblSapHetHan))
                .addContainerGap(134, Short.MAX_VALUE))
        );
        pnlSapHetHanLayout.setVerticalGroup(
            pnlSapHetHanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSapHetHanLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSapHetHan)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        jPanel2.add(pnlSapHetHan);

        pnlTieuDe.add(jPanel2, java.awt.BorderLayout.SOUTH);

        pnlNen.add(pnlTieuDe, java.awt.BorderLayout.NORTH);

        pnlDanhMuc.setBackground(new java.awt.Color(255, 255, 255));
        pnlDanhMuc.setLayout(new java.awt.BorderLayout(0, 12));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jPanel3.setLayout(new java.awt.BorderLayout(0, 20));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setLayout(new java.awt.BorderLayout());

        txtDanhSachThuoc.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDanhSachThuoc.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtDanhSachThuoc.setText("Danh sách lô thuốc & tồn kho khả dụng");
        jPanel4.add(txtDanhSachThuoc, java.awt.BorderLayout.WEST);

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setLayout(new java.awt.GridLayout(1, 0, 15, 0));

        btnThemThuoc.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnThemThuoc.setText("Thêm thuốc mới");
        btnThemThuoc.setPreferredSize(new java.awt.Dimension(160, 36));
        btnThemThuoc.addActionListener(this::btnThemThuocActionPerformed);
        jPanel8.add(btnThemThuoc);

        btnNhapLo.setBackground(new java.awt.Color(15, 118, 110));
        btnNhapLo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnNhapLo.setForeground(new java.awt.Color(255, 255, 255));
        btnNhapLo.setText("Nhập lô thuốc mới");
        btnNhapLo.setPreferredSize(new java.awt.Dimension(160, 36));
        btnNhapLo.addActionListener(this::btnNhapLoActionPerformed);
        jPanel8.add(btnNhapLo);

        jPanel4.add(jPanel8, java.awt.BorderLayout.EAST);

        jPanel3.add(jPanel4, java.awt.BorderLayout.NORTH);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setMaximumSize(new java.awt.Dimension(11111, 1000));
        jPanel5.setPreferredSize(new java.awt.Dimension(1000, 38));
        jPanel5.setVerifyInputWhenFocusTarget(false);
        jPanel5.setLayout(new java.awt.BorderLayout(15, 0));

        txtTimKiem.setPreferredSize(new java.awt.Dimension(641, 36));
        jPanel5.add(txtTimKiem, java.awt.BorderLayout.CENTER);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả trạng thái", "Bình thường", "Sắp hết hạn", "Hết hàng", "Sắp hết tồn" }));
        cboTrangThai.setPreferredSize(new java.awt.Dimension(316, 36));
        jPanel5.add(cboTrangThai, java.awt.BorderLayout.LINE_END);

        jPanel3.add(jPanel5, java.awt.BorderLayout.CENTER);

        pnlDanhMuc.add(jPanel3, java.awt.BorderLayout.NORTH);

        pnlDanhSach.setBackground(new java.awt.Color(255, 255, 255));
        pnlDanhSach.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 10));
        pnlDanhSach.setLayout(new java.awt.BorderLayout(0, 12));

        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblKhoThuoc.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKhoThuoc.setForeground(new java.awt.Color(51, 65, 85));
        tblKhoThuoc.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã Thuốc", "Tên Thuốc", "Hoạt Chất", "ĐVT", "Số Lô", "Hạn Sử Dụng", "Tồn Kho", "Giá Bán", "Trạng Thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblKhoThuoc.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblKhoThuoc.setFillsViewportHeight(true);
        tblKhoThuoc.setGridColor(new java.awt.Color(226, 232, 240));
        tblKhoThuoc.setRowHeight(40);
        tblKhoThuoc.setRowMargin(1);
        tblKhoThuoc.setSelectionBackground(new java.awt.Color(204, 251, 241));
        tblKhoThuoc.setSelectionForeground(new java.awt.Color(15, 118, 110));
        tblKhoThuoc.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tblKhoThuoc);
        if (tblKhoThuoc.getColumnModel().getColumnCount() > 0) {
            tblKhoThuoc.getColumnModel().getColumn(0).setPreferredWidth(85);
            tblKhoThuoc.getColumnModel().getColumn(1).setPreferredWidth(180);
            tblKhoThuoc.getColumnModel().getColumn(2).setPreferredWidth(180);
            tblKhoThuoc.getColumnModel().getColumn(3).setPreferredWidth(50);
            tblKhoThuoc.getColumnModel().getColumn(4).setPreferredWidth(115);
            tblKhoThuoc.getColumnModel().getColumn(5).setPreferredWidth(110);
            tblKhoThuoc.getColumnModel().getColumn(6).setPreferredWidth(75);
            tblKhoThuoc.getColumnModel().getColumn(7).setPreferredWidth(95);
            tblKhoThuoc.getColumnModel().getColumn(8).setPreferredWidth(120);
        }

        pnlDanhSach.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pnlDanhMuc.add(pnlDanhSach, java.awt.BorderLayout.CENTER);

        pnlNen.add(pnlDanhMuc, java.awt.BorderLayout.CENTER);

        add(pnlNen, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemThuocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemThuocActionPerformed
        moDialogKho(false);
    }//GEN-LAST:event_btnThemThuocActionPerformed

    private void btnNhapLoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNhapLoActionPerformed
        moDialogKho(true);
    }//GEN-LAST:event_btnNhapLoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNhapLo;
    private javax.swing.JButton btnThemThuoc;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblNgay;
    private javax.swing.JLabel lblSapHetHan;
    private javax.swing.JLabel lblSapHetTon;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTongDanhMuc;
    private javax.swing.JPanel pnlDanhMuc;
    private javax.swing.JPanel pnlDanhSach;
    private javax.swing.JPanel pnlNen;
    private javax.swing.JPanel pnlSapHetHan;
    private javax.swing.JPanel pnlSapHetTon;
    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JPanel pnlTongDanhMuc;
    private javax.swing.JTable tblKhoThuoc;
    private javax.swing.JLabel txtDanhSachThuoc;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
