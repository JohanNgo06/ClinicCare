package com.cliniccare.gui.main;

import com.cliniccare.gui.admin.PnlBaoCaoThongKe;
import com.cliniccare.gui.admin.PnlCauHinhSlot;
import com.cliniccare.gui.admin.PnlChuyenKhoaDichVu;
import com.cliniccare.gui.admin.PnlKhoThuoc;
import com.cliniccare.gui.admin.PnlKiemDuyetDanhGia;
import com.cliniccare.gui.admin.PnlNhanSuPhanQuyen;
import com.cliniccare.gui.auth.FrmDangNhap;
import com.cliniccare.gui.doctor.PnlHangDoiBacSi;
import com.cliniccare.gui.doctor.PnlKhamBenh;
import com.cliniccare.gui.doctor.PnlLichLamViecTuan;
import com.cliniccare.gui.patient.PnlBenhAnDanhGia;
import com.cliniccare.gui.patient.PnlDatLichKham;
import com.cliniccare.gui.patient.PnlHoSoCaNhan;
import com.cliniccare.gui.patient.PnlQuanLyLichHen;
import com.cliniccare.gui.patient.PnlTimBacSi;
import com.cliniccare.gui.receptionist.PnlDieuPhoiCheckIn;
import com.cliniccare.gui.receptionist.PnlHangDoiLeTan;
import com.cliniccare.gui.receptionist.PnlThuNgan;
import com.cliniccare.gui.receptionist.PnlTiepNhanWalkIn;
import com.cliniccare.utils.SessionManager;
import com.cliniccare.utils.ThemeUtils;
import com.cliniccare.utils.TrangThaiConstants;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class FrmMain extends JFrame {
    private final JPanel pnlSidebar = new JPanel();
    private final JPanel pnlMenuContainer = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pnlContent = new JPanel(cardLayout);
    private final List<JButton> menuButtons = new ArrayList<>();

    public FrmMain() {
        setTitle("ClinicCare - Hệ thống Quản lý Phòng khám Đa khoa");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initSidebar();
        initCardsByRole();

        add(pnlSidebar, BorderLayout.WEST);
        add(pnlContent, BorderLayout.CENTER);
    }

    private void initSidebar() {
        pnlSidebar.setPreferredSize(new Dimension(260, 800));
        pnlSidebar.setBackground(ThemeUtils.SIDEBAR_DARK);
        pnlSidebar.setLayout(new BorderLayout());
        pnlSidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        JPanel pnlTop = new JPanel();
        pnlTop.setOpaque(false);
        pnlTop.setLayout(new BoxLayout(pnlTop, BoxLayout.Y_AXIS));

        // 1. Logo ClinicCare kèm ô vuông xanh dấu +
        JPanel pnlLogoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlLogoRow.setOpaque(false);
        pnlLogoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLogoIcon = new JLabel("+", SwingConstants.CENTER);
        lblLogoIcon.setPreferredSize(new Dimension(34, 34));
        lblLogoIcon.setForeground(Color.WHITE);
        lblLogoIcon.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogoIcon.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; background: #0F766E");

        JLabel lblLogoText = new JLabel("ClinicCare");
        lblLogoText.setForeground(Color.WHITE);
        lblLogoText.setFont(new Font("Segoe UI", Font.BOLD, 20));

        pnlLogoRow.add(lblLogoIcon);
        pnlLogoRow.add(lblLogoText);

        // 2. Thẻ thông tin người dùng (Avatar tròn + Tên + Badge vai trò)
        String tenHienThi = SessionManager.hoTen != null ? SessionManager.hoTen : "Quản trị viên (Test)";
        JPanel pnlUserCard = new JPanel(new BorderLayout(12, 0));
        pnlUserCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUserCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        pnlUserCard.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; background: #1E293B; border: 12,14,12,14,#334155");

        JLabel lblAvatar = new JLabel(getInitials(tenHienThi), SwingConstants.CENTER);
        lblAvatar.setPreferredSize(new Dimension(42, 42));
        lblAvatar.setForeground(Color.WHITE);
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAvatar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; background: #0F766E");

        JPanel pnlUserInfo = new JPanel();
        pnlUserInfo.setOpaque(false);
        pnlUserInfo.setLayout(new BoxLayout(pnlUserInfo, BoxLayout.Y_AXIS));

        JLabel lblTen = new JLabel(tenHienThi);
        lblTen.setForeground(Color.WHITE);
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTen.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblVaiTro = new JLabel(SessionManager.getTenVaiTroHienThi());
        lblVaiTro.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblVaiTro.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblVaiTro.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; background: #CCFBF1; foreground: #0F766E; border: 3,10,3,10");

        pnlUserInfo.add(lblTen);
        pnlUserInfo.add(Box.createVerticalStrut(5));
        pnlUserInfo.add(lblVaiTro);

        pnlUserCard.add(lblAvatar, BorderLayout.WEST);
        pnlUserCard.add(pnlUserInfo, BorderLayout.CENTER);

        pnlTop.add(pnlLogoRow);
        pnlTop.add(Box.createVerticalStrut(18));
        pnlTop.add(pnlUserCard);
        pnlTop.add(Box.createVerticalStrut(22));

        // 3. Danh sách menu điều hướng
        pnlMenuContainer.setOpaque(false);
        pnlMenuContainer.setLayout(new BoxLayout(pnlMenuContainer, BoxLayout.Y_AXIS));

        // 4. Nút Đăng xuất ở cuối Sidebar
        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnDangXuat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDangXuat.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; background: #1E293B; hoverBackground: #334155; pressedBackground: #334155; "
                + "focusedBackground: #1E293B; foreground: #F87171; borderWidth: 0; focusWidth: 0; font: bold");
        btnDangXuat.addActionListener(e -> {
            SessionManager.clear();
            dispose();
            new FrmDangNhap().setVisible(true);
        });

        pnlSidebar.add(pnlTop, BorderLayout.NORTH);
        pnlSidebar.add(pnlMenuContainer, BorderLayout.CENTER);
        pnlSidebar.add(btnDangXuat, BorderLayout.SOUTH);
    }

    private void initCardsByRole() {
        pnlContent.setBackground(ThemeUtils.BG_LIGHT);
        String role = SessionManager.vaiTro != null ? SessionManager.vaiTro : TrangThaiConstants.ROLE_ADMIN;

        switch (role) {
            case TrangThaiConstants.ROLE_BENH_NHAN:
                registerScreen("TIM_BS", "Tìm kiếm bác sĩ", "search", new PnlTimBacSi());
                registerScreen("DAT_LICH", "Đặt lịch khám", "calendar", new PnlDatLichKham());
                registerScreen("LICH_HEN", "Lịch hẹn của tôi", "list", new PnlQuanLyLichHen());
                registerScreen("BENH_AN", "Bệnh án & Đánh giá", "doc", new PnlBenhAnDanhGia());
                registerScreen("HO_SO", "Hồ sơ cá nhân", "user", new PnlHoSoCaNhan());
                break;

            case TrangThaiConstants.ROLE_LE_TAN:
                registerScreen("DIEU_PHOI", "Điều phối & Check-in", "calendar", new PnlDieuPhoiCheckIn());
                registerScreen("WALK_IN", "Tiếp nhận Walk-in", "user", new PnlTiepNhanWalkIn());
                registerScreen("HANG_DOI_LT", "Hàng đợi khám", "list", new PnlHangDoiLeTan());
                registerScreen("THU_NGAN", "Thu ngân", "doc", new PnlThuNgan());
                break;

            case TrangThaiConstants.ROLE_BAC_SI:
                registerScreen("HANG_DOI_BS", "Hàng đợi khám", "list", new PnlHangDoiBacSi());
                registerScreen("KHAM_BENH", "Khám bệnh", "doc", new PnlKhamBenh());
                registerScreen("LICH_TRUC", "Lịch làm việc", "calendar", new PnlLichLamViecTuan());
                break;

            case TrangThaiConstants.ROLE_ADMIN:
            default:
                registerScreen("NHAN_SU", "Nhân sự & Phân quyền", "user", new PnlNhanSuPhanQuyen());
                registerScreen("CHUYEN_KHOA", "Chuyên khoa & Dịch vụ", "list", new PnlChuyenKhoaDichVu());
                registerScreen("KHO_THUOC", "Kho thuốc", "doc", new PnlKhoThuoc());
                registerScreen("CAU_HINH_SLOT", "Cấu hình Slot", "calendar", new PnlCauHinhSlot());
                registerScreen("DANH_GIA", "Kiểm duyệt đánh giá", "star", new PnlKiemDuyetDanhGia());
                registerScreen("THONG_KE", "Báo cáo & Thống kê", "chart", new PnlBaoCaoThongKe());
                break;
        }

        if (!menuButtons.isEmpty()) {
            setActiveButton(menuButtons.get(0));
        }
    }

    private void registerScreen(String cardKey, String menuTitle, String iconType, JPanel panel) {
        pnlContent.add(panel, cardKey);

        JButton btnMenu = new JButton(menuTitle, createMenuIcon(iconType));
        btnMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMenu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnMenu.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenu.setIconTextGap(12);
        btnMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        setInactiveStyle(btnMenu);

        btnMenu.addActionListener(e -> {
            setActiveButton(btnMenu);
            cardLayout.show(pnlContent, cardKey);
        });

        menuButtons.add(btnMenu);
        pnlMenuContainer.add(btnMenu);
        pnlMenuContainer.add(Box.createVerticalStrut(6));
    }

    private void setActiveButton(JButton activeBtn) {
        for (JButton btn : menuButtons) {
            if (btn == activeBtn) {
                // Khóa màu #0F766E cho cả background, hover, pressed và focused
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10; background: #0F766E; hoverBackground: #0F766E; "
                        + "pressedBackground: #0D9488; focusedBackground: #0F766E; "
                        + "foreground: #FFFFFF; borderWidth: 0; focusWidth: 0; "
                        + "margin: 0,14,0,14; font: bold");
            } else {
                setInactiveStyle(btn);
            }
        }
    }

    private void setInactiveStyle(JButton btn) {
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; background: #0F172A; hoverBackground: #1E293B; "
                + "pressedBackground: #1E293B; focusedBackground: #0F172A; "
                + "foreground: #CBD5E1; borderWidth: 0; focusWidth: 0; "
                + "margin: 0,14,0,14; font: plain");
    }

    private String getInitials(String fullName) {
        String clean = fullName.replaceAll("\\(.*?\\)", "").trim();
        String[] parts = clean.split("\\s+");
        if (parts.length == 0) return "CC";
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    private Icon createMenuIcon(String type) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getForeground());
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (type) {
                    case "search":
                        g2.drawOval(x + 2, y + 2, 10, 10);
                        g2.drawLine(x + 11, y + 11, x + 15, y + 15);
                        break;
                    case "calendar":
                        g2.drawRoundRect(x + 2, y + 3, 13, 12, 3, 3);
                        g2.drawLine(x + 2, y + 7, x + 15, y + 7);
                        g2.drawLine(x + 5, y + 1, x + 5, y + 4);
                        g2.drawLine(x + 12, y + 1, x + 12, y + 4);
                        break;
                    case "user":
                        g2.drawOval(x + 5, y + 2, 7, 7);
                        g2.drawArc(x + 2, y + 10, 13, 8, 0, 180);
                        break;
                    case "chart":
                        g2.drawLine(x + 3, y + 14, x + 3, y + 9);
                        g2.drawLine(x + 8, y + 14, x + 8, y + 4);
                        g2.drawLine(x + 13, y + 14, x + 13, y + 7);
                        break;
                    case "star":
                        g2.drawOval(x + 2, y + 2, 13, 13);
                        g2.drawLine(x + 6, y + 9, x + 8, y + 11);
                        g2.drawLine(x + 8, y + 11, x + 12, y + 6);
                        break;
                    default: // doc / list
                        g2.drawRoundRect(x + 3, y + 2, 11, 13, 2, 2);
                        g2.drawLine(x + 6, y + 6, x + 11, y + 6);
                        g2.drawLine(x + 6, y + 9, x + 11, y + 9);
                        g2.drawLine(x + 6, y + 12, x + 9, y + 12);
                        break;
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 18; }

            @Override
            public int getIconHeight() { return 18; }
        };
    }

    public static void main(String[] args) {
        ThemeUtils.initTheme();
        java.awt.EventQueue.invokeLater(() -> new FrmMain().setVisible(true));
    }
}