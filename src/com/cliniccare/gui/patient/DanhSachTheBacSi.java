package com.cliniccare.gui.patient;

import com.cliniccare.bus.BacSiBUS;
import com.cliniccare.entity.BacSi;
import java.awt.Component;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.util.function.Consumer;

final class DanhSachTheBacSi {

    private static final Logger LOG = Logger.getLogger(DanhSachTheBacSi.class.getName());

    private DanhSachTheBacSi() {
    }

    static void nap(JScrollPane scrollDanhSach, JTextField txtLocTen,
        JComboBox<String> cboKhoa, JComboBox<String> cboGia,
        JComboBox<String> cboDanhGia, JButton btnLoc,
        Consumer<BacSi> khiChonBacSi) {

        JPanel danhSach = new JPanel();
        danhSach.setLayout(new BoxLayout(danhSach, BoxLayout.Y_AXIS));
        danhSach.setBorder(new EmptyBorder(8, 8, 8, 8));
        danhSach.add(new JLabel("Đang tải danh sách bác sĩ…"));
        scrollDanhSach.setViewportView(danhSach);
        scrollDanhSach.getVerticalScrollBar().setUnitIncrement(16);

        BacSiBUS bus = new BacSiBUS();
        cboKhoa.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả chuyên khoa"
        }));
        cboGia.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả mức giá",
            "Dưới 150.000 đ",
            "150.000 đến dưới 200.000 đ",
            "Từ 200.000 đ"
        }));
        cboDanhGia.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả đánh giá", "Từ 4 sao", "Từ 4,5 sao"
        }));

        btnLoc.setEnabled(false);

        new SwingWorker<List<BacSi>, Void>() {
            @Override
            protected List<BacSi> doInBackground() throws Exception {
                return bus.layDanhSach();
            }

            @Override
            protected void done() {
                danhSach.removeAll();
                try {
                    List<BacSi> tatCa = get();

                    tatCa.stream()
                            .map(BacSi::tenChuyenKhoa)
                            .distinct()
                            .sorted()
                            .forEach(cboKhoa::addItem);

                    Runnable apDungBoLoc = () -> {
                        List<BacSi> ketQua = locBacSi(bus, tatCa, txtLocTen.getText(),
                                cboKhoa, cboGia.getSelectedIndex(), cboDanhGia.getSelectedIndex());
                        hienDanhSach(danhSach, ketQua, tatCa.isEmpty(), khiChonBacSi);
                        scrollDanhSach.getVerticalScrollBar().setValue(0);
                    };

                    apDungBoLoc.run();
                    btnLoc.addActionListener(e -> apDungBoLoc.run());
                    txtLocTen.addActionListener(e -> apDungBoLoc.run());
                    btnLoc.setEnabled(true);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    danhSach.add(new JLabel("Tải danh sách bác sĩ bị gián đoạn."));
                } catch (ExecutionException ex) {
                    LOG.log(Level.WARNING, "Không tải được danh sách bác sĩ", ex.getCause());
                    danhSach.add(new JLabel("Không tải được danh sách bác sĩ. Xem Output để kiểm tra lỗi."));
                }
                danhSach.revalidate();
                danhSach.repaint();
            }
        }.execute();
    }

    private static List<BacSi> locBacSi(BacSiBUS bus, List<BacSi> tatCa,
            String ten, JComboBox<String> cboKhoa, int mucGia, int mucDanhGia) {

        String khoa = cboKhoa.getSelectedIndex() > 0
                ? (String) cboKhoa.getSelectedItem() : null;

        BigDecimal giaTu = switch (mucGia) {
            case 2 -> BigDecimal.valueOf(150_000);
            case 3 -> BigDecimal.valueOf(200_000);
            default -> null;
        };

        BigDecimal giaDen = switch (mucGia) {
            case 1 -> BigDecimal.valueOf(150_000);
            case 2 -> BigDecimal.valueOf(200_000);
            default -> null;
        };

        BigDecimal diemToiThieu = switch (mucDanhGia) {
            case 1 -> BigDecimal.valueOf(4);
            case 2 -> BigDecimal.valueOf(4.5);
            default -> null;
        };

        return bus.loc(tatCa, ten, khoa, giaTu, giaDen, diemToiThieu);
    }

    private static void hienDanhSach(JPanel danhSach, List<BacSi> ketQua,
        boolean chuaCoBacSi, Consumer<BacSi> khiChonBacSi) {
        danhSach.removeAll();

        if (ketQua.isEmpty()) {
            String thongBao = chuaCoBacSi ? "Chưa có bác sĩ đang hoạt động."
                    : "Không tìm thấy bác sĩ phù hợp.";
            danhSach.add(new JLabel(thongBao));
        }

        for (BacSi hoSo : ketQua) {
            if (danhSach.getComponentCount() > 0) {
                danhSach.add(Box.createVerticalStrut(8));
            }
            PnlTheBacSi the = new PnlTheBacSi();
            the.setBacSi(hoSo);
            the.khiChon(() -> khiChonBacSi.accept(hoSo));
            the.setAlignmentX(Component.LEFT_ALIGNMENT);
            the.setMaximumSize(new Dimension(Integer.MAX_VALUE, the.getPreferredSize().height));
            danhSach.add(the);
        }

        danhSach.revalidate();
        danhSach.repaint();
    }
}
